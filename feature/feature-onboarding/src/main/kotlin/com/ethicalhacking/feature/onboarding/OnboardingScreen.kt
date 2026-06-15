package com.ethicalhacking.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    vm: OnboardingViewModel = viewModel(),
) {
    val goal by vm.goal.collectAsState()
    OnboardingScreenContent(
        onFinished = onFinished,
        onGoalSelected = vm::setGoal,
        selectedGoal = goal,
        modifier = modifier,
    )
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.ONBOARDING"; the goal-picker page is the registered section
 * "SCREEN.ONBOARDING.GOAL_PICKER" (captured separately — the pager shows page 0).
 */
@Composable
fun OnboardingScreenContent(
    onFinished: () -> Unit,
    onGoalSelected: (DailyGoalOption) -> Unit,
    modifier: Modifier = Modifier,
    selectedGoal: DailyGoalOption = DailyGoalOption.REGULAR,
) {
    val pageCount = ONBOARDING_PAGES.size + 1  // +1 for goal picker
    val pagerState = rememberPagerState { pageCount }
    val scope = rememberCoroutineScope()
    val onLastPage = pagerState.currentPage == pageCount - 1

    Column(
        modifier = modifier.fillMaxSize().background(Color(0xFF0A0E1A)).stableId("SCREEN.ONBOARDING"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            if (page < ONBOARDING_PAGES.size) {
                OnboardingPageContent(ONBOARDING_PAGES[page])
            } else {
                GoalPickerContent(selected = selectedGoal, onGoalSelected = onGoalSelected)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(pageCount) { i ->
                Box(
                    Modifier
                        .size(if (i == pagerState.currentPage) 10.dp else 7.dp)
                        .background(
                            if (i == pagerState.currentPage) Color(0xFF00FF88) else Color(0xFF233554),
                            CircleShape,
                        ),
                )
            }
        }
        Button(
            onClick = {
                if (onLastPage) onFinished()
                else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            },
            modifier = Modifier.fillMaxWidth().padding(24.dp).height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF88)),
        ) {
            Text(
                if (onLastPage) "Start Hacking" else "Next",
                color = Color(0xFF0A0E1A), fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(page.emoji, fontSize = 72.sp)
        Spacer(Modifier.height(24.dp))
        Text(page.title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(page.body, color = Color(0xFF8892B0), textAlign = TextAlign.Center, lineHeight = 24.sp)
    }
}

/**
 * Daily-goal picker — the pager's last page. Three selectable cards
 * (Casual / Regular / Intense); the selected one is highlighted.
 * Tagged "SCREEN.ONBOARDING.GOAL_PICKER" for its own real capture.
 */
@Composable
fun GoalPickerContent(
    selected: DailyGoalOption?,
    onGoalSelected: (DailyGoalOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp)
            .stableId("SCREEN.ONBOARDING.GOAL_PICKER"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("⏱️", fontSize = 56.sp)
        Spacer(Modifier.height(20.dp))
        Text("Set your daily goal", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(8.dp))
        Text(
            "How much time do you want to invest each day?",
            color = Color(0xFF8892B0), textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        val icons = mapOf(
            DailyGoalOption.CASUAL to "🌱",
            DailyGoalOption.REGULAR to "⚡",
            DailyGoalOption.INTENSE to "🔥",
        )
        DailyGoalOption.entries.forEach { option ->
            val isSelected = option == selected
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .background(
                        if (isSelected) Color(0xFF00FF88).copy(alpha = 0.08f) else Color(0xFF111827),
                        RoundedCornerShape(12.dp),
                    )
                    .border(
                        if (isSelected) 2.dp else 1.dp,
                        if (isSelected) Color(0xFF00FF88) else Color(0xFF233554),
                        RoundedCornerShape(12.dp),
                    )
                    .clickable { onGoalSelected(option) }
                    .padding(16.dp),
            ) {
                Text(icons.getValue(option), fontSize = 24.sp, modifier = Modifier.padding(end = 12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        option.label,
                        color = if (isSelected) Color(0xFF00FF88) else Color.White,
                        fontWeight = FontWeight.Bold, fontSize = 16.sp,
                    )
                    Text(option.subtitle, color = Color(0xFF8892B0), fontSize = 12.sp)
                }
                if (isSelected) {
                    Text("✓", color = Color(0xFF00FF88), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        }
    }
}
