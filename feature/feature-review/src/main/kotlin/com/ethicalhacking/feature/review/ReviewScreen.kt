package com.ethicalhacking.feature.review

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun ReviewScreen(
    onBack: () -> Unit,
    onComplete: (xpEarned: Int) -> Unit,
    modifier: Modifier = Modifier,
    vm: ReviewViewModel = viewModel(),
) {
    val session by vm.session.collectAsState()
    ReviewScreenContent(session, onBack, onComplete, vm::loadDueItems, modifier)
}

/** Stateless Review UI — tagged "SCREEN.REVIEW" for real capture. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreenContent(
    session: ReviewSession?,
    onBack: () -> Unit,
    onComplete: (xpEarned: Int) -> Unit,
    onLoadDueItems: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.stableId("SCREEN.REVIEW"),
        topBar = {
            TopAppBar(
                title = { Text("Review", fontWeight = FontWeight.Bold, color = Color(0xFFBD93F9)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color(0xFFBD93F9)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        // TODO: flashcard-style UI — swipe right = got it, swipe left = again
        // Progress bar showing n/total
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            if (session == null) {
                Button(onClick = onLoadDueItems) { Text("Load Due Items") }
            } else {
                Text("Review Screen — TODO", color = Color(0xFF8892B0))
            }
        }
    }
}
