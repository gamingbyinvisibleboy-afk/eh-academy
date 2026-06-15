package com.ethicalhacking.feature.legal

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun AgeVerificationScreen(
    onVerified: () -> Unit,
    onRejected: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Age Verification", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))
        Text(
            "EH Academy contains technical cybersecurity content. You must be 13 or older to use this app.",
            style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(40.dp))
        Button(onClick = onVerified, modifier = Modifier.fillMaxWidth()) {
            Text("I am 13 years old or older")
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onRejected, modifier = Modifier.fillMaxWidth()) {
            Text("I am under 13")
        }
    }
}
