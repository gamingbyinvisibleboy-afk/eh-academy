package com.ethicalhacking.feature.legal

import android.content.Intent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Privacy Policy") },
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
            Text("Privacy Policy", style = MaterialTheme.typography.headlineMedium)
            Text("Last updated: 2026-06-01", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            LegalSection("Data we collect", PRIVACY_DATA_COLLECTED)
            LegalSection("How we use your data", PRIVACY_HOW_WE_USE)
            LegalSection("Data sharing", PRIVACY_SHARING)
            LegalSection("Your rights (GDPR/CCPA)", PRIVACY_RIGHTS)
            LegalSection("Data retention", PRIVACY_RETENTION)
            LegalSection("Children (COPPA)", PRIVACY_COPPA)
            LegalSection("Contact us", PRIVACY_CONTACT)
            OutlinedButton(
                onClick = {
                    val intent = CustomTabsIntent.Builder().build()
                    intent.launchUrl(context, "https://ehacademy.app/privacy".toUri())
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("View full policy in browser") }
            Spacer(Modifier.height(24.dp))
        }
    }
}


private const val PRIVACY_DATA_COLLECTED = "We collect anonymous usage data (lessons viewed, XP earned, quiz answers) and technical data (device model, Android version, crash logs) to improve the app. If you choose to create an account, we store your email and display name."
private const val PRIVACY_HOW_WE_USE     = "We use this data to personalise your learning path, calculate your rank, send optional streak reminders, and diagnose crashes. We never use your data to build advertising profiles."
private const val PRIVACY_SHARING        = "We do not sell your data. We share anonymised, aggregated analytics with our infrastructure providers (cloud hosting) under Data Processing Agreements. Purchase verification data is shared with Google Play only."
private const val PRIVACY_RIGHTS         = "EU/UK users: right to access, correct, export, or delete your data. US/CCPA users: right to know and delete. Use the GDPR screen in Settings or email privacy@ehacademy.app. We respond within 30 days."
private const val PRIVACY_RETENTION      = "Active-account data is kept while your account exists plus 90 days after deletion. Anonymous session data is retained for 12 months."
private const val PRIVACY_COPPA         = "EH Academy is intended for users 13 and older. We do not knowingly collect data from children under 13. If we learn a user is under 13 we delete their data immediately."
private const val PRIVACY_CONTACT        = "EH Academy — privacy@ehacademy.app"
