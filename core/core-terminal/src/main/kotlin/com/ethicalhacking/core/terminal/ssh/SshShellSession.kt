package com.ethicalhacking.core.terminal.ssh

import com.ethicalhacking.core.terminal.OutputType
import com.ethicalhacking.core.terminal.ShellSession
import com.ethicalhacking.core.terminal.TerminalOutput
import com.jcraft.jsch.ChannelShell
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import java.io.OutputStream

class SshShellSession(private val channel: ChannelShell) : ShellSession {

    private val _outputChannel = Channel<TerminalOutput>(Channel.BUFFERED)
    override val output: Flow<TerminalOutput> = _outputChannel.receiveAsFlow()

    private val _isOpen = MutableStateFlow(false)
    override val isOpen: StateFlow<Boolean> = _isOpen.asStateFlow()

    private var outputStream: OutputStream? = null

    fun open() {
        channel.connect()
        outputStream = channel.outputStream
        _isOpen.value = true

        Thread(::readLoop, "ssh-shell-reader").also { it.isDaemon = true }.start()
    }

    private fun readLoop() {
        val buf = ByteArray(4096)
        val input = channel.inputStream
        try {
            while (!channel.isClosed) {
                val n = input.read(buf)
                if (n > 0) {
                    _outputChannel.trySendBlocking(
                        TerminalOutput(String(buf, 0, n), OutputType.STDOUT)
                    )
                }
            }
        } catch (_: Exception) {}
        _isOpen.value = false
        _outputChannel.close()
    }

    override suspend fun send(input: String): Unit = withContext(Dispatchers.IO) {
        outputStream?.write((input + "\n").toByteArray())
        outputStream?.flush()
        Unit
    }

    override suspend fun sendCtrlC(): Unit = withContext(Dispatchers.IO) {
        outputStream?.write(byteArrayOf(3))
        outputStream?.flush()
        Unit
    }

    override suspend fun sendCtrlD(): Unit = withContext(Dispatchers.IO) {
        outputStream?.write(byteArrayOf(4))
        outputStream?.flush()
        Unit
    }

    override suspend fun resize(cols: Int, rows: Int) = withContext(Dispatchers.IO) {
        channel.setPtySize(cols, rows, cols * 8, rows * 16)
    }

    override suspend fun close() = withContext(Dispatchers.IO) {
        channel.disconnect()
        _isOpen.value = false
    }
}
