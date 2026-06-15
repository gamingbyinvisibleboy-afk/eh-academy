package com.ethicalhacking.feature.certificates

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun CertificateScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    vm: CertificateViewModel = viewModel(),
) {
    CertificateScreenContent(cert = vm.certificate, onBack = onBack, modifier = modifier)
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.CERTIFICATE".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificateScreenContent(
    cert: CertificateData,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(0xFFFFD700)

    Scaffold(
        modifier = modifier.stableId("SCREEN.CERTIFICATE"),
        topBar = {
            TopAppBar(
                title = { Text("Certificate", fontWeight = FontWeight.Bold, color = accent) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = accent) } },
                actions = {
                    IconButton(onClick = { /* TODO: share as image */ }) {
                        Icon(Icons.Default.Share, null, tint = accent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Certificate card
            Column(
                modifier = Modifier.fillMaxWidth()
                    .background(Color(0xFF111827), RoundedCornerShape(20.dp))
                    .border(2.dp, accent, RoundedCornerShape(20.dp))
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("🏆", fontSize = 64.sp)
                Spacer(Modifier.height(16.dp))
                Text("CERTIFICATE OF COMPLETION", fontWeight = FontWeight.Bold, color = accent,
                    letterSpacing = 1.sp, fontSize = 12.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Text("This certifies that", color = Color(0xFF8892B0), fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Text(cert.userName, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 26.sp)
                Spacer(Modifier.height(12.dp))
                Text("has successfully completed", color = Color(0xFF8892B0), fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Text(cert.courseTitle, fontWeight = FontWeight.Bold, color = accent, fontSize = 20.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Divider(color = Color(0xFF233554))
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${cert.totalLessons}", fontWeight = FontWeight.Bold, color = accent, fontSize = 20.sp)
                        Text("Lessons", color = Color(0xFF8892B0), fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${cert.totalHours}h", fontWeight = FontWeight.Bold, color = accent, fontSize = 20.sp)
                        Text("Study Time", color = Color(0xFF8892B0), fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("EH", fontWeight = FontWeight.Bold, color = accent, fontSize = 20.sp)
                        Text("Academy", color = Color(0xFF8892B0), fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Divider(color = Color(0xFF233554))
                Spacer(Modifier.height(12.dp))
                Text(cert.completionDate, color = Color(0xFF8892B0), fontSize = 12.sp)
            }
        }
    }
}
