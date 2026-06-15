package com.ethicalhacking.core.terminal.ssh

import android.util.Log
import com.ethicalhacking.core.terminal.*
import com.jcraft.jsch.ChannelExec
import com.jcraft.jsch.ChannelShell
import com.jcraft.jsch.JSch
import com.jcraft.jsch.JSchException
import com.jcraft.jsch.Session
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.withContext

private const val TAG = "SshConnection"

class SshTerminalConnection(
    override val config: ConnectionConfig.Ssh,
) : TerminalConnection {

    private val jsch = JSch().also { applyAndroidCompat(it) }
    private var session: Session? = null

    private val _isConnected = MutableStateFlow(false)
    override val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    override suspend fun connect(): Result<Unit> = withContext(Dispatchers.IO) {
        Log.d(TAG, "connect() → ${config.host}:${config.port} user=${config.username}")
        runCatching {
            val s = jsch.getSession(config.username, config.host, config.port)

            when (val auth = config.authMethod) {
                is SshAuthMethod.Password -> {
                    Log.d(TAG, "Auth: password")
                    s.setPassword(auth.password)
                }
                is SshAuthMethod.PrivateKey -> {
                    Log.d(TAG, "Auth: private key")
                    jsch.addIdentity(
                        "key_${config.id}",
                        auth.privateKeyContent.toByteArray(),
                        null,
                        auth.passphrase.toByteArray().takeIf { it.isNotEmpty() },
                    )
                }
            }

            s.setConfig("StrictHostKeyChecking", "no")
            s.setConfig("PreferredAuthentications", "publickey,password,keyboard-interactive")
            s.setConfig("ServerAliveInterval", config.keepAliveIntervalSec.toString())
            s.setConfig("ServerAliveCountMax", "3")
            s.timeout = config.connectTimeoutMs

            Log.d(TAG, "Calling s.connect(timeout=${config.connectTimeoutMs}ms)…")
            s.connect(config.connectTimeoutMs)

            session = s
            _isConnected.value = true
            Log.d(TAG, "SSH session established ✓")
            Unit
        }.onFailure { err ->
            _isConnected.value = false
            Log.e(TAG, "connect() FAILED: ${err.javaClass.simpleName}: ${err.message}", err)
            when (err) {
                is JSchException -> Log.e(TAG, "JSchException detail: ${err.message}")
                else -> Log.e(TAG, "Unexpected error during connect", err)
            }
        }
    }

    override suspend fun disconnect() = withContext(Dispatchers.IO) {
        Log.d(TAG, "disconnect() → ${config.host}:${config.port}")
        runCatching { session?.disconnect() }
        session = null
        _isConnected.value = false
    }

    override suspend fun execute(command: String): TerminalResult = withContext(Dispatchers.IO) {
        Log.d(TAG, "execute: $command")
        val s = checkConnected()
        val channel = s.openChannel("exec") as ChannelExec
        channel.setCommand(command)
        channel.setPty(false)
        val stdout = channel.inputStream
        val stderr = channel.errStream
        val startMs = System.currentTimeMillis()
        channel.connect()
        val out = stdout.bufferedReader().readText()
        val err = stderr.bufferedReader().readText()
        while (!channel.isClosed) Thread.sleep(50)
        val code = channel.exitStatus
        channel.disconnect()
        TerminalResult(out.trimEnd(), err.trimEnd(), code, System.currentTimeMillis() - startMs)
    }

    // channelFlow is the correct primitive here: the channel closes automatically
    // when the builder block returns, so the flow always terminates.
    // callbackFlow requires an explicit close() call and must not be used here.
    override fun executeStream(command: String): Flow<TerminalOutput> = channelFlow {
        withContext(Dispatchers.IO) {
            Log.d(TAG, "executeStream: '$command'")
            val s = runCatching { checkConnected() }.getOrElse { err ->
                Log.e(TAG, "executeStream: not connected — ${err.message}")
                trySend(TerminalOutput("Not connected: ${err.message}", OutputType.ERROR))
                return@withContext
            }
            runCatching {
                val channel = s.openChannel("exec") as ChannelExec
                channel.setCommand(command)
                val stdout = channel.inputStream
                val stderr = channel.errStream
                Log.d(TAG, "executeStream: channel connecting")
                channel.connect()
                Log.d(TAG, "executeStream: channel open — reading output")

                val outThread = Thread({
                    stdout.bufferedReader().forEachLine { trySend(TerminalOutput(it, OutputType.STDOUT)) }
                }, "ssh-exec-stdout")
                val errThread = Thread({
                    stderr.bufferedReader().forEachLine { trySend(TerminalOutput(it, OutputType.STDERR)) }
                }, "ssh-exec-stderr")
                outThread.start()
                errThread.start()
                outThread.join()
                errThread.join()
                while (!channel.isClosed) Thread.sleep(50)
                channel.disconnect()
                Log.d(TAG, "executeStream: done for '$command'")
            }.onFailure { err ->
                Log.e(TAG, "executeStream: error during execution of '$command': ${err.message}", err)
                trySend(TerminalOutput("Execution error: ${err.message}", OutputType.ERROR))
            }
        }
        // Block returns → channelFlow auto-closes → collector sees end of stream
    }

    override suspend fun openShell(): Result<ShellSession> = withContext(Dispatchers.IO) {
        runCatching {
            val s = checkConnected()
            val channel = s.openChannel("shell") as ChannelShell
            channel.setPtyType("xterm-256color")
            channel.setPtySize(80, 24, 640, 384)
            SshShellSession(channel).also { it.open() }
        }.onFailure { Log.e(TAG, "openShell failed", it) }
    }

    override suspend fun ping(): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val result = execute("echo __ping__")
            result.stdout.contains("__ping__")
        }.getOrDefault(false)
    }

    private fun checkConnected(): Session =
        session?.takeIf { it.isConnected }
            ?: error("SSH session not connected to ${config.host}:${config.port}")

    companion object {
        /**
         * Configure JSch for Android compatibility.
         * Android ships a stripped BouncyCastle; some algorithms are absent.
         * Prefer CTR ciphers and modern KEX that are available on all API levels.
         */
        private fun applyAndroidCompat(jsch: JSch) {
            JSch.setConfig("kex",
                "curve25519-sha256,curve25519-sha256@libssh.org," +
                "ecdh-sha2-nistp256,ecdh-sha2-nistp384,ecdh-sha2-nistp521," +
                "diffie-hellman-group14-sha256,diffie-hellman-group14-sha1," +
                "diffie-hellman-group-exchange-sha256,diffie-hellman-group1-sha1")
            JSch.setConfig("server_host_key",
                "ssh-ed25519,ecdsa-sha2-nistp256,ecdsa-sha2-nistp384,ecdsa-sha2-nistp521," +
                "rsa-sha2-512,rsa-sha2-256,ssh-rsa,ssh-dss")
            JSch.setConfig("cipher.s2c",
                "aes256-ctr,aes192-ctr,aes128-ctr,aes256-cbc,aes192-cbc,aes128-cbc")
            JSch.setConfig("cipher.c2s",
                "aes256-ctr,aes192-ctr,aes128-ctr,aes256-cbc,aes192-cbc,aes128-cbc")
            JSch.setConfig("mac.s2c", "hmac-sha2-256,hmac-sha2-512,hmac-sha1")
            JSch.setConfig("mac.c2s", "hmac-sha2-256,hmac-sha2-512,hmac-sha1")
            JSch.setConfig("compression.s2c", "none")
            JSch.setConfig("compression.c2s", "none")
        }
    }
}

class SshConnectionFactory : TerminalConnectionFactory {
    override val supportedType = ConnectionType.SSH
    override fun create(config: ConnectionConfig): TerminalConnection {
        require(config is ConnectionConfig.Ssh) { "Expected Ssh config, got ${config.type}" }
        return SshTerminalConnection(config)
    }
}
