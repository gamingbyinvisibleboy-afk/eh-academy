package com.ethicalhacking.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.core.terminal.GlobalConnectionState
import com.ethicalhacking.core.ui.semantics.opensId
import com.ethicalhacking.core.ui.semantics.stableId
import com.ethicalhacking.feature.terminal.ConnectionStatusChip

/**
 * The Home screen's top bar, extracted as a standalone composable so it can be
 * rendered in isolation by the Compose layout-capture test (Roborazzi). Every
 * element carries its stable registry ID via [stableId], so the capture emits
 * the element's REAL Compose bounds keyed by that ID — the portal then shows
 * the true layout instead of an HTML approximation.
 *
 * This is the exact bar HomeScreen renders; HomeScreen now just calls it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    courseIcon: String,
    courseAccent: Color,
    connState: GlobalConnectionState,
    onSwitcherClick: () -> Unit,
    onConnectionClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        modifier = modifier.stableId("HOME.TOPBAR"),
        navigationIcon = {
            Box(
                modifier = Modifier
                    .stableId("HOME.TOPBAR.COURSE_SWITCHER")
                    .opensId("HOME.TOPBAR.COURSE_SWITCHER.SHEET")
                    .padding(start = 12.dp)
                    .size(40.dp)
                    .background(courseAccent.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                    .border(1.5.dp, courseAccent, RoundedCornerShape(10.dp))
                    .clickable { onSwitcherClick() },
                contentAlignment = Alignment.Center,
            ) {
                Text(courseIcon, fontSize = 20.sp)
            }
        },
        title = {
            Column(modifier = Modifier.stableId("HOME.TOPBAR.LOGO").padding(start = 4.dp)) {
                Text(
                    text = "> EH_ACADEMY",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00FF88),
                    letterSpacing = 1.sp,
                )
                Text(
                    text = "v2.0 · All-in-One Ethical Hacking",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF8892B0),
                )
            }
        },
        actions = {
            ConnectionStatusChip(
                state = connState,
                onClick = onConnectionClick,
                modifier = Modifier.stableId("HOME.TOPBAR.SSH_STATUS").opensId("HOME.TOPBAR.SSH_STATUS.SHEET").padding(end = 4.dp),
            )
            IconButton(onClick = onSearchClick, modifier = Modifier.stableId("HOME.TOPBAR.SEARCH").opensId("SCREEN.SEARCH")) {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF00FF88))
            }
            IconButton(onClick = onSettingsClick, modifier = Modifier.stableId("HOME.TOPBAR.SETTINGS").opensId("SCREEN.SETTINGS")) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color(0xFF8892B0))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFF0A0E1A),
            scrolledContainerColor = Color(0xFF0A0E1A),
        ),
        windowInsets = WindowInsets.statusBars,
    )
}
