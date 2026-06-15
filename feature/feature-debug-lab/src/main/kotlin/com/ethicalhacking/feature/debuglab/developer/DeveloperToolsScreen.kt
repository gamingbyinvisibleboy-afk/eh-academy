package com.ethicalhacking.feature.debuglab.developer

import com.ethicalhacking.core.ui.semantics.stableId
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.core.registry.PlatformSearchEngine
import com.ethicalhacking.core.registry.PlatformStats

/**
 * Hub screen for all developer tools.
 *
 * Every platform tool lives here. New tools require only a new card.
 * All tools are disabled in release builds via [BuildConfig.DEBUG].
 *
 * Tools:
 *   • Platform Tree   — full hierarchy browser (all registered objects)
 *   • Platform Search — cross-registry search by ID, name, tag, metadata
 *   • Inspector       — tap any composable to view its stable ID + metadata
 *   • Registry Status — live counts from all registries
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperToolsScreen(
    onBack: () -> Unit,
    onOpenTree: () -> Unit,
    onOpenSearch: () -> Unit,
) {
    val accent = Color(0xFF00BFFF)

    Scaffold(
        modifier = Modifier.stableId("SCREEN.DEVELOPER_TOOLS"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Developer Tools", color = accent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Platform Inspector · Registry · Stable IDs", color = Color(0xFF8892B0), fontSize = 11.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = accent) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Spacer(Modifier.height(8.dp))
                RegistryStatusCard()
            }

            item {
                SectionLabel("Navigation Tools")
            }

            item {
                DevToolCard(
                    icon = "🌳",
                    title = "Platform Tree",
                    description = "Browse the entire platform hierarchy. Expand/collapse courses, lessons, blocks, features, and UI components. Copy any stable ID.",
                    accentColor = Color(0xFF00BFFF),
                    onClick = onOpenTree,
                )
            }

            item {
                DevToolCard(
                    icon = "🔍",
                    title = "Platform Search",
                    description = "Search all registries at once — IDs, names, descriptions, tags, metadata. Filter by type: COURSE, LESSON, BLOCK, FEATURE, UI_COMPONENT.",
                    accentColor = Color(0xFF00FF88),
                    onClick = onOpenSearch,
                )
            }

            item {
                SectionLabel("ID Architecture")
            }

            item {
                IdConventionCard()
            }

            item {
                SectionLabel("Registry Health")
            }

            item {
                RegistryHealthCard()
            }
        }
    }
}

// ── Registry status card ──────────────────────────────────────────────────────

@Composable
private fun RegistryStatusCard() {
    val s = remember { PlatformSearchEngine.stats() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0D1B2E), RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFF00BFFF).copy(0.3f), RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("📊", fontSize = 18.sp)
            Text("Registry Hub", color = Color(0xFF00BFFF), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .background(Color(0xFF00BFFF).copy(0.12f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text("${s.total} objects", color = Color(0xFF00BFFF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        HorizontalDivider(color = Color(0xFF1E2A3A))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            RegistryStatItem("Courses", s.courses, Color(0xFF00FF88))
            RegistryStatItem("Lessons", s.lessons, Color(0xFFFFD700))
            RegistryStatItem("Blocks", s.blocks, Color(0xFF00BFFF))
            RegistryStatItem("Interactive", s.interactiveBlocks, Color(0xFFFF6B6B))
            RegistryStatItem("Features", s.features, Color(0xFFFF9F43))
            RegistryStatItem("UI", s.uiComponents, Color(0xFFBB86FC))
        }
    }
}

@Composable
private fun RegistryStatItem(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count.toString(), color = color, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(label, color = Color(0xFF4A5568), fontSize = 9.sp)
    }
}

// ── Dev tool card ─────────────────────────────────────────────────────────────

@Composable
private fun DevToolCard(
    icon: String,
    title: String,
    description: String,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF111827), RoundedCornerShape(14.dp))
            .border(1.dp, accentColor.copy(0.25f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(accentColor.copy(0.12f), RoundedCornerShape(12.dp))
                .border(1.dp, accentColor.copy(0.3f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(icon, fontSize = 24.sp)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(description, color = Color(0xFF8892B0), fontSize = 12.sp, lineHeight = 17.sp)
        }
        Text("›", color = accentColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

// ── ID convention card ────────────────────────────────────────────────────────

@Composable
private fun IdConventionCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF111827), RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFF233554), RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🔑", fontSize = 16.sp)
            Text("Stable ID Conventions", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        HorizontalDivider(color = Color(0xFF1E2A3A))
        IdExample("APP", "APP")
        IdExample("MODULE.HOME", "MODULE.{NAME}")
        IdExample("SCREEN.HOME", "SCREEN.{NAME}")
        IdExample("HOME.TOPBAR", "SCREEN.SECTION")
        IdExample("HOME.TOPBAR.SSH_STATUS", "SCREEN.SECTION.COMPONENT")
        IdExample("COURSE.TERMUX_EXPLORER", "COURSE.{COURSE_ID}")
        IdExample("LESSON.ENG_PWD", "LESSON.{LESSON_ID}")
        IdExample("LESSON.ENG_PWD.BLOCK.TX03_CMD", "LESSON.{ID}.BLOCK.{BLOCK_ID}")
        IdExample("FEATURE.LESSON_ENGINE", "FEATURE.{NAME}")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A1628), RoundedCornerShape(8.dp))
                .padding(10.dp),
        ) {
            Text(
                "IDs are permanent. After release: increment version metadata, never change the ID itself.",
                color = Color(0xFF8892B0),
                fontSize = 11.sp,
                lineHeight = 16.sp,
            )
        }
    }
}

@Composable
private fun IdExample(example: String, pattern: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            example,
            color = Color(0xFF00FF88),
            fontSize = 11.sp,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
        )
        Text(
            pattern,
            color = Color(0xFF4A5568),
            fontSize = 10.sp,
        )
    }
}

// ── Registry health card ──────────────────────────────────────────────────────

@Composable
private fun RegistryHealthCard() {
    val s = remember { PlatformSearchEngine.stats() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF111827), RoundedCornerShape(14.dp))
            .border(
                1.dp,
                if (s.isHealthy) Color(0xFF00FF88).copy(0.25f) else Color(0xFFFF4444).copy(0.4f),
                RoundedCornerShape(14.dp),
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (s.isHealthy) "✅" else "❌", fontSize = 16.sp)
            Text(
                if (s.isHealthy) "Registry Healthy" else "Registry Empty",
                color = if (s.isHealthy) Color(0xFF00FF88) else Color(0xFFFF4444),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
        }
        HealthRow("RegistryHub", "${s.total} entries contributed", s.isHealthy)
        HealthRow("LessonRegistry", "${s.lessons} lessons", s.hasLessons)
        HealthRow("BlockRegistry", "${s.blocks} blocks (${s.interactiveBlocks} interactive)", s.hasBlocks)
        HealthRow("CourseRegistry", "${s.courses} courses", s.courses > 0)
        HealthRow("FeatureRegistry", "${s.features} features registered", s.hasFeatures)
        HealthRow("UiComponentRegistry", "${s.uiComponents} UI components", s.uiComponents > 0)
    }
}

@Composable
private fun HealthRow(label: String, value: String, ok: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Color(0xFF8892B0), fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(value, color = if (ok) Color(0xFFE2E8F0) else Color(0xFFFF6B6B), fontSize = 11.sp)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        color = Color(0xFF4A5568),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
    )
}
