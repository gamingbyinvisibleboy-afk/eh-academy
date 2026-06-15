package com.ethicalhacking.feature.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ethicalhacking.core.terminal.HistoryEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminalHistoryScreen(
    onBack: () -> Unit,
    vm: TerminalHistoryViewModel = hiltViewModel(),
) {
    val history by vm.history.collectAsState()
    val accent = Color(0xFF00FF88)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Command History", color = accent, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = accent)
                    }
                },
                actions = {
                    IconButton(onClick = { vm.clearAll() }) {
                        Icon(Icons.Default.Delete, "Clear all", tint = Color(0xFF8892B0))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        if (history.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No command history yet.", color = Color(0xFF8892B0))
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
            ) {
                items(history.sortedByDescending { it.timestampMs }) { entry ->
                    HistoryCard(entry, accent)
                }
            }
        }
    }
}

@Composable
private fun HistoryCard(entry: HistoryEntry, accent: Color) {
    val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF111827), RoundedCornerShape(10.dp))
            .padding(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "$ ${entry.command}",
                color = Color(0xFF64FFDA),
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = fmt.format(Date(entry.timestampMs)),
                color = Color(0xFF4A5568),
                fontSize = 10.sp,
            )
        }
        if (entry.stdout.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = entry.stdout.take(120),
                color = Color(0xFFB0BAC8),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 15.sp,
            )
        }
        if (entry.lessonId != null) {
            Spacer(Modifier.height(4.dp))
            Text("Lesson: ${entry.lessonId}", fontSize = 10.sp, color = accent.copy(0.6f))
        }
    }
}
