package com.ethicalhacking.feature.legal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsOfServiceScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Terms of Service") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Text("Terms of Service", style = MaterialTheme.typography.headlineMedium)
            Text("Effective: 2026-06-01", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            LegalSection("Acceptable use",
                "EH Academy is for education only. You may NOT use techniques learned here to attack systems you do not own or have explicit written permission to test. Unauthorised computer access is illegal worldwide.")
            LegalSection("Account",
                "You must be 13 or older. You are responsible for maintaining the security of your account. One account per user.")
            LegalSection("Content licence",
                "All course content is © EH Academy. You may not redistribute, resell, or sublicense any content.")
            LegalSection("Purchases",
                "In-app purchases are handled by Google Play. Refund policy follows Google Play's standard policy (48 hours). Subscriptions auto-renew unless cancelled before the renewal date.")
            LegalSection("Limitation of liability",
                "EH Academy is provided 'as is'. We are not liable for any damages arising from use of this application or the knowledge gained from it.")
            LegalSection("Governing law",
                "These terms are governed by the laws of India. Disputes are subject to exclusive jurisdiction of courts in Bangalore, India.")
            LegalSection("Changes to terms",
                "We may update these terms. Continued use after notification constitutes acceptance.")
            Spacer(Modifier.height(24.dp))
        }
    }
}
