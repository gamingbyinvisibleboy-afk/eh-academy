package com.ethicalhacking.feature.debuglab.developer

import com.ethicalhacking.core.ui.semantics.stableId
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.core.registry.EntryType
import com.ethicalhacking.core.registry.PlatformEntry
import com.ethicalhacking.core.registry.PlatformSearchEngine
import com.ethicalhacking.core.registry.PlatformStats

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlatformSearchScreen(
    onBack: () -> Unit,
    onInspect: ((PlatformEntry) -> Unit)? = null,
) {
    val accent = Color(0xFF00BFFF)
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf<EntryType?>(null) }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    val results = remember(query, activeFilter) {
        PlatformSearchEngine.search(query, activeFilter)
    }

    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

    Scaffold(
        modifier = Modifier.stableId("SCREEN.PLATFORM_SEARCH"),
        topBar = {
            TopAppBar(
                title = {
                    Text("Platform Search", color = accent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = accent) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // Search input
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search IDs, names, tags, metadata…", color = Color(0xFF4A5568), fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color(0xFF8892B0)) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, null, tint = Color(0xFF8892B0))
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = Color(0xFF233554),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = accent,
                    focusedContainerColor = Color(0xFF111827),
                    unfocusedContainerColor = Color(0xFF111827),
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .focusRequester(focusRequester),
            )

            // Type filter chips
            FilterChipRow(activeFilter = activeFilter, onFilter = { activeFilter = if (activeFilter == it) null else it })

            // Platform stats bar (when no query)
            if (query.isBlank()) {
                PlatformStatsBar()
            }

            // Results
            if (query.isBlank()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("🔍", fontSize = 40.sp)
                        Text("Type to search across all registries", color = Color(0xFF8892B0), fontSize = 14.sp)
                        Text("IDs · Names · Tags · Metadata", color = Color(0xFF4A5568), fontSize = 12.sp)
                    }
                }
            } else if (results.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No results for \"$query\"", color = Color(0xFF8892B0), fontSize = 14.sp)
                        Text("Try a shorter query or change the filter", color = Color(0xFF4A5568), fontSize = 12.sp)
                    }
                }
            } else {
                Text(
                    "${results.size} result${if (results.size != 1) "s" else ""}",
                    color = Color(0xFF8892B0),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 48.dp),
                ) {
                    items(results, key = { it.id }) { entry ->
                        PlatformSearchResultRow(entry = entry, query = query, onInspect = onInspect)
                    }
                }
            }
        }
    }
}

// ── Type filter chip row ──────────────────────────────────────────────────────

@Composable
private fun FilterChipRow(
    activeFilter: EntryType?,
    onFilter: (EntryType) -> Unit,
) {
    val filters = listOf(
        EntryType.COURSE to Color(0xFF00FF88),
        EntryType.LESSON to Color(0xFFFFD700),
        EntryType.BLOCK to Color(0xFF00BFFF),
        EntryType.FEATURE to Color(0xFFFF9F43),
        EntryType.UI_COMPONENT to Color(0xFFBB86FC),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        filters.forEach { (type, color) ->
            val isActive = activeFilter == type
            Box(
                modifier = Modifier
                    .background(
                        if (isActive) color.copy(0.18f) else Color(0xFF111827),
                        RoundedCornerShape(20.dp),
                    )
                    .border(1.dp, if (isActive) color else Color(0xFF233554), RoundedCornerShape(20.dp))
                    .clickable { onFilter(type) }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    type.name.take(6),
                    color = if (isActive) color else Color(0xFF8892B0),
                    fontSize = 10.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}

// ── Platform stats bar ────────────────────────────────────────────────────────

@Composable
private fun PlatformStatsBar() {
    val s = remember { PlatformSearchEngine.stats() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .background(Color(0xFF111827), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF1E2A3A), RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            "Registry Status",
            color = Color(0xFF8892B0),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
        )
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            StatItem("Total", s.total.toString(), Color(0xFFE2E8F0))
            StatItem("Courses", s.courses.toString(), Color(0xFF00FF88))
            StatItem("Lessons", s.lessons.toString(), Color(0xFFFFD700))
            StatItem("Blocks", s.blocks.toString(), Color(0xFF00BFFF))
            StatItem("Features", s.features.toString(), Color(0xFFFF9F43))
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            StatItem("Interactive", s.interactiveBlocks.toString(), Color(0xFFFF6B6B))
            StatItem("UI", s.uiComponents.toString(), Color(0xFFBB86FC))
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(label, color = Color(0xFF4A5568), fontSize = 9.sp)
    }
}

// ── Search result row ─────────────────────────────────────────────────────────

@Composable
private fun PlatformSearchResultRow(
    entry: PlatformEntry,
    query: String,
    onInspect: ((PlatformEntry) -> Unit)?,
) {
    val clipboard: ClipboardManager = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val accent = Color(0xFF00BFFF)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 3.dp)
            .background(Color(0xFF111827), RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFF1E2A3A), RoundedCornerShape(10.dp))
            .clickable { onInspect?.invoke(entry) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Type indicator
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(typeColor(entry.type), androidx.compose.foundation.shape.CircleShape),
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            // ID (monospace, highlighted)
            Text(
                text = entry.id,
                color = Color(0xFF00FF88),
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
            )
            // Display name
            if (entry.displayName.isNotBlank() && entry.displayName != entry.id) {
                Text(entry.displayName, color = Color(0xFFE2E8F0), fontSize = 12.sp)
            }
            // Description
            if (entry.description.isNotBlank()) {
                Text(entry.description, color = Color(0xFF8892B0), fontSize = 11.sp, maxLines = 1)
            }
            // Type + tags
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(entry.type.name, color = typeColor(entry.type), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                if (entry.tags.isNotEmpty()) {
                    Text(
                        entry.tags.take(3).joinToString(", "),
                        color = Color(0xFF4A5568),
                        fontSize = 10.sp,
                    )
                }
            }
        }

        // Copy ID
        TextButton(
            onClick = {
                clipboard.setText(AnnotatedString(entry.id))
                copied = true
            },
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
        ) {
            Text(if (copied) "✓" else "⎘", color = if (copied) Color(0xFF00FF88) else Color(0xFF4A5568), fontSize = 14.sp)
        }
    }
}

private fun typeColor(type: EntryType): Color = when (type) {
    EntryType.COURSE            -> Color(0xFF00FF88)
    EntryType.LESSON            -> Color(0xFFFFD700)
    EntryType.BLOCK             -> Color(0xFF00BFFF)
    EntryType.FEATURE           -> Color(0xFFFF9F43)
    EntryType.UI_COMPONENT      -> Color(0xFFBB86FC)
    EntryType.SCREEN            -> Color(0xFFBB86FC)
    EntryType.SECTION           -> Color(0xFFCF6679)
    EntryType.COMPONENT         -> Color(0xFF8892B0)
    EntryType.CURRICULUM_MODULE -> Color(0xFF4ECDC4)
    EntryType.MODULE            -> Color(0xFF4ECDC4)
    EntryType.APP               -> Color(0xFFFF6B6B)
    EntryType.ACTION            -> Color(0xFFFF6B35)
    EntryType.SUB_COMPONENT     -> Color(0xFF8892B0)
}
