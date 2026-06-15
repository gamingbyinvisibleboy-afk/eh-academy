package com.ethicalhacking.feature.missions

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.ui.semantics.opensId
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun MissionDetailScreen(
    missionId: String,
    onBack: () -> Unit,
    onComplete: (xpEarned: Int) -> Unit,
    modifier: Modifier = Modifier,
    vm: MissionsViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    LaunchedEffect(missionId) {
        if (state.activeMission == null) vm.startMission(SAMPLE_MISSION)
    }
    MissionDetailScreenContent(
        state = state,
        onChoice = vm::nextStep,
        onComplete = onComplete,
        onBack = onBack,
        modifier = modifier,
    )
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.MISSION_DETAIL"; the XP-reveal end state is the registered
 * variant "SCREEN.MISSION_DETAIL.STATE.COMPLETE" (captured via [captureId]).
 *
 * Narrative step cards → choice/quiz buttons → XP reveal at the end.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissionDetailScreenContent(
    state: MissionsState,
    onChoice: (choiceIndex: Int) -> Unit,
    onComplete: (xpEarned: Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    captureId: String = if (state.completed) "SCREEN.MISSION_DETAIL.STATE.COMPLETE" else "SCREEN.MISSION_DETAIL",
) {
    val mission = state.activeMission ?: SAMPLE_MISSION
    Scaffold(
        modifier = modifier.stableId(captureId),
        topBar = {
            TopAppBar(
                title = { Text(mission.title, fontWeight = FontWeight.Bold, color = Color(0xFFFF6B6B)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color(0xFFFF6B6B)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        if (state.completed) {
            MissionComplete(mission = mission, xpEarned = state.xpEarned,
                onComplete = onComplete, modifier = Modifier.padding(padding))
        } else {
            MissionStepView(mission = mission, stepIndex = state.currentStep,
                onChoice = onChoice, modifier = Modifier.padding(padding))
        }
    }
}

@Composable
private fun MissionStepView(
    mission: Mission,
    stepIndex: Int,
    onChoice: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val step = mission.steps[stepIndex]
    var selected by remember(stepIndex) { mutableStateOf(-1) }
    val isLast = stepIndex == mission.steps.size - 1
    Column(modifier.fillMaxSize().padding(16.dp)) {
        LinearProgressIndicator(
            progress = { (stepIndex + 1f) / mission.steps.size },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = Color(0xFFFF6B6B),
            trackColor = Color(0xFF1A2233),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Step ${stepIndex + 1} of ${mission.steps.size} · ${step.type.uppercase()}",
            color = Color(0xFF8892B0), fontSize = 12.sp,
        )
        Spacer(Modifier.height(16.dp))

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            // Narrative / question card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF111827), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF233554), RoundedCornerShape(12.dp))
                    .padding(16.dp),
            ) {
                Text(mission.icon, fontSize = 28.sp)
                Spacer(Modifier.height(10.dp))
                Text(step.text, color = Color.White, fontSize = 15.sp, lineHeight = 22.sp)
            }
            Spacer(Modifier.height(16.dp))

            // Choice / quiz options
            step.options.forEachIndexed { i, option ->
                val isSel = i == selected
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(
                            if (isSel) Color(0xFFFF6B6B).copy(alpha = 0.08f) else Color(0xFF111827),
                            RoundedCornerShape(12.dp),
                        )
                        .border(
                            1.dp,
                            if (isSel) Color(0xFFFF6B6B) else Color(0xFF233554),
                            RoundedCornerShape(12.dp),
                        )
                        .clickable { selected = i }
                        .padding(14.dp),
                ) {
                    Text(
                        ('A' + i).toString(),
                        color = if (isSel) Color(0xFF0A0E1A) else Color(0xFF8892B0),
                        fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center,
                        modifier = Modifier
                            .size(24.dp)
                            .background(if (isSel) Color(0xFFFF6B6B) else Color(0xFF1A2233), CircleShape)
                            .wrapContentHeight(),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        option,
                        color = if (isSel) Color(0xFFFF6B6B) else Color.White,
                        fontSize = 14.sp, lineHeight = 20.sp,
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        val hasOptions = step.options.isNotEmpty()
        val canContinue = !hasOptions || selected >= 0
        Button(
            onClick = { onChoice(selected) },
            enabled = canContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .then(if (isLast) Modifier.opensId("SCREEN.MISSION_DETAIL.STATE.COMPLETE") else Modifier),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF6B6B),
                disabledContainerColor = Color(0xFF1A2233),
            ),
        ) {
            Text(
                if (isLast) "Finish Mission" else "Continue →",
                color = if (canContinue) Color(0xFF0A0E1A) else Color(0xFF8892B0),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun MissionComplete(
    mission: Mission,
    xpEarned: Int,
    onComplete: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🎉", fontSize = 56.sp)
        Spacer(Modifier.height(12.dp))
        Text("Mission Complete", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(mission.title, color = Color(0xFF8892B0), fontSize = 13.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(28.dp))
        Column(
            modifier = Modifier
                .background(Color(0xFF111827), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF00FF88).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .padding(horizontal = 32.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("XP EARNED", color = Color(0xFF8892B0), fontSize = 10.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                "+$xpEarned",
                color = Color(0xFF00FF88), fontSize = 48.sp, fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            )
        }
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = { onComplete(xpEarned) },
            modifier = Modifier.fillMaxWidth().height(48.dp).opensId("SCREEN.MISSIONS"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF88)),
        ) {
            Text("Claim & Continue", color = Color(0xFF0A0E1A), fontWeight = FontWeight.Bold)
        }
    }
}
