package com.ethicalhacking.feature.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionSettingsScreen(
    existingConfigId: String? = null,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    vm: ConnectionSettingsViewModel = hiltViewModel(),
) {
    val form by vm.form.collectAsState()
    val accent = Color(0xFF00FF88)

    LaunchedEffect(existingConfigId) {
        existingConfigId?.let { vm.loadExisting(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (existingConfigId != null) "Edit Connection" else "New Connection",
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = accent)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { vm.save(onSaved) },
                        enabled = form.isValid && !form.isSaving,
                    ) {
                        if (form.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = accent,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                Icons.Default.Check,
                                "Save",
                                tint = if (form.isValid) accent else Color(0xFF2D3748),
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FormSection("Connection Details") {
                SettingsField("Profile name", form.name, vm::setName, placeholder = "My Lab Server")
                SettingsField("Host / IP", form.host, vm::setHost, placeholder = "192.168.1.100 or localhost")
                SettingsField(
                    "Port",
                    form.port,
                    vm::setPort,
                    placeholder = "22",
                    keyboard = KeyboardType.Number,
                )
                SettingsField("Username", form.username, vm::setUsername, placeholder = "root")
            }

            FormSection("Authentication") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Use Private Key", color = Color(0xFF8892B0), fontSize = 14.sp)
                    Switch(
                        checked = form.usePrivateKey,
                        onCheckedChange = vm::setUsePrivateKey,
                        colors = SwitchDefaults.colors(checkedThumbColor = accent, checkedTrackColor = accent.copy(0.3f)),
                    )
                }

                if (form.usePrivateKey) {
                    SettingsField(
                        "Private Key (PEM)",
                        form.privateKeyContent,
                        vm::setPrivateKeyContent,
                        placeholder = "-----BEGIN RSA PRIVATE KEY-----\n...",
                        minLines = 4,
                    )
                    SettingsField(
                        "Key Passphrase (optional)",
                        form.privateKeyPassphrase,
                        vm::setPrivateKeyPassphrase,
                        isPassword = true,
                    )
                } else {
                    SettingsField(
                        "Password",
                        form.password,
                        vm::setPassword,
                        isPassword = true,
                        placeholder = "SSH password",
                    )
                }
            }

            FormSection("Advanced") {
                SettingsField(
                    "Keep-alive interval (seconds)",
                    form.keepAliveSeconds,
                    vm::setKeepAlive,
                    placeholder = "30",
                    keyboard = KeyboardType.Number,
                )
                Text(
                    "Keep-alive prevents idle session disconnects. Set 0 to disable.",
                    color = Color(0xFF4A5568),
                    fontSize = 11.sp,
                )
            }

            form.error?.let { err ->
                Text(err, color = Color(0xFFFF6B6B), fontSize = 12.sp)
            }

            // Quick presets
            Text("Quick Presets", color = Color(0xFF8892B0), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PresetChip("Termux", accent) {
                    vm.setName("Termux")
                    vm.setHost("localhost")
                    vm.setPort("8022")
                    vm.setUsername("u0_a0")
                }
                PresetChip("SSH Default", accent) {
                    vm.setPort("22")
                }
            }
        }
    }
}

@Composable
private fun FormSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF111827), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF1E2A3A), RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, color = Color(0xFF00FF88), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        content()
    }
}

@Composable
private fun SettingsField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    isPassword: Boolean = false,
    keyboard: KeyboardType = KeyboardType.Text,
    minLines: Int = 1,
) {
    val accent = Color(0xFF00FF88)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = Color(0xFF8892B0), fontSize = 12.sp)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, color = Color(0xFF2D3748)) },
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            minLines = minLines,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accent,
                unfocusedBorderColor = Color(0xFF233554),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color(0xFFCDD6F4),
                cursorColor = accent,
                focusedContainerColor = Color(0xFF0D1B2E),
                unfocusedContainerColor = Color(0xFF0D1B2E),
            ),
        )
    }
}

@Composable
private fun PresetChip(label: String, accent: Color, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        border = ButtonDefaults.outlinedButtonBorder.copy(
            brush = androidx.compose.ui.graphics.SolidColor(accent.copy(0.4f)),
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
    ) {
        Text(label, fontSize = 11.sp)
    }
}
