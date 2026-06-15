package com.ethicalhacking.feature.debuglab.developer

import com.ethicalhacking.core.ui.semantics.stableId
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.core.registry.EntryType
import com.ethicalhacking.core.registry.PlatformEntry
import com.ethicalhacking.core.registry.PlatformTreeNode
import com.ethicalhacking.core.registry.RegistryHub

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlatformTreeScreen(
    onBack: () -> Unit,
    onInspect: ((PlatformEntry) -> Unit)? = null,
) {
    val accent = Color(0xFF00BFFF)
    var searchQuery by remember { mutableStateOf("") }
    val tree = remember { RegistryHub.buildTree() }
    val totalCount = remember { RegistryHub.totalCount() }

    val filteredTree = remember(searchQuery) {
        if (searchQuery.isBlank()) tree
        else flattenTree(tree)
            .filter { it.entry.matchesQuery(searchQuery) }
            .map { PlatformTreeNode(it.entry) }
    }

    Scaffold(
        modifier = Modifier.stableId("SCREEN.PLATFORM_TREE"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Platform Tree", color = accent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("$totalCount registered objects", color = Color(0xFF8892B0), fontSize = 11.sp)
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search IDs, names, descriptions…", color = Color(0xFF4A5568), fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color(0xFF8892B0)) },
                singleLine = true,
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
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            // Stats row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatChip("Courses", RegistryHub.findByType(EntryType.COURSE).size, Color(0xFF00FF88))
                StatChip("Lessons", RegistryHub.findByType(EntryType.LESSON).size, Color(0xFFFFD700))
                StatChip("Blocks", RegistryHub.findByType(EntryType.BLOCK).size, Color(0xFF00BFFF))
                StatChip("Features", RegistryHub.findByType(EntryType.FEATURE).size, Color(0xFFFF9F43))
            }

            HorizontalDivider(color = Color(0xFF1E2A3A), modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 48.dp, top = 4.dp),
            ) {
                if (searchQuery.isBlank()) {
                    // Show full tree with expand/collapse
                    items(filteredTree, key = { it.entry.id }) { node ->
                        TreeNodeRow(node = node, depth = 0, accent = accent, onInspect = onInspect)
                    }
                } else {
                    // Flat search results
                    items(filteredTree, key = { it.entry.id }) { node ->
                        SearchResultRow(entry = node.entry, accent = accent, onInspect = onInspect)
                    }
                }
            }
        }
    }
}

// ── Tree node row (recursive, expand/collapse) ────────────────────────────────

@Composable
private fun TreeNodeRow(
    node: PlatformTreeNode,
    depth: Int,
    accent: Color,
    onInspect: ((PlatformEntry) -> Unit)?,
) {
    var expanded by remember { mutableStateOf(depth < 2) }
    val clipboard: ClipboardManager = LocalClipboardManager.current
    val indentDp = (depth * 14).dp
    val typeColor = typeColor(node.entry.type)

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (node.hasChildren) expanded = !expanded
                    else onInspect?.invoke(node.entry)
                }
                .padding(start = 16.dp + indentDp, end = 16.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Expand/collapse indicator
            Text(
                text = when {
                    !node.hasChildren -> "·"
                    expanded          -> "▼"
                    else              -> "▶"
                },
                color = if (node.hasChildren) accent else Color(0xFF4A5568),
                fontSize = 10.sp,
                modifier = Modifier.width(12.dp),
            )

            // Type chip
            Box(
                modifier = Modifier
                    .background(typeColor.copy(0.12f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
            ) {
                Text(
                    node.entry.type.name.take(5),
                    color = typeColor,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                )
            }

            // ID
            Text(
                text = node.entry.id,
                color = Color(0xFFE2E8F0),
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.weight(1f),
            )

            // Copy ID
            Text(
                "⎘",
                color = Color(0xFF4A5568),
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable { clipboard.setText(AnnotatedString(node.entry.id)) }
                    .padding(4.dp),
            )

            // Inspect (if entry exists in RegistryHub)
            if (onInspect != null) {
                Text(
                    "⬡",
                    color = Color(0xFF4A5568),
                    fontSize = 14.sp,
                    modifier = Modifier
                        .clickable { onInspect(node.entry) }
                        .padding(4.dp),
                )
            }
        }

        AnimatedVisibility(
            visible = expanded && node.hasChildren,
            enter = expandVertically(),
            exit = shrinkVertically(),
        ) {
            Column {
                node.children.forEach { child ->
                    TreeNodeRow(
                        node = child,
                        depth = depth + 1,
                        accent = accent,
                        onInspect = onInspect,
                    )
                }
            }
        }
    }
}

// ── Search result row (flat) ──────────────────────────────────────────────────

@Composable
private fun SearchResultRow(
    entry: PlatformEntry,
    accent: Color,
    onInspect: ((PlatformEntry) -> Unit)?,
) {
    val clipboard: ClipboardManager = LocalClipboardManager.current
    val typeColor = typeColor(entry.type)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 3.dp)
            .background(Color(0xFF111827), RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFF1E2A3A), RoundedCornerShape(8.dp))
            .clickable { onInspect?.invoke(entry) }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .background(typeColor.copy(0.12f), RoundedCornerShape(4.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp),
        ) {
            Text(
                entry.type.name.take(5),
                color = typeColor,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(entry.id, color = Color(0xFF00FF88), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            if (entry.displayName.isNotBlank())
                Text(entry.displayName, color = Color(0xFF8892B0), fontSize = 11.sp)
        }
        Text(
            "⎘",
            color = Color(0xFF4A5568),
            fontSize = 14.sp,
            modifier = Modifier
                .clickable { clipboard.setText(AnnotatedString(entry.id)) }
                .padding(4.dp),
        )
    }
}

// ── Stat chip ─────────────────────────────────────────────────────────────────

@Composable
private fun RowScope.StatChip(label: String, count: Int, color: Color) {
    Column(
        modifier = Modifier
            .weight(1f)
            .background(color.copy(0.08f), RoundedCornerShape(8.dp))
            .border(1.dp, color.copy(0.25f), RoundedCornerShape(8.dp))
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(count.toString(), color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(label, color = Color(0xFF8892B0), fontSize = 9.sp)
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

private fun flattenTree(nodes: List<PlatformTreeNode>): List<PlatformTreeNode> {
    val result = mutableListOf<PlatformTreeNode>()
    fun visit(node: PlatformTreeNode) {
        result += node
        node.children.forEach { visit(it) }
    }
    nodes.forEach { visit(it) }
    return result
}

private fun typeColor(type: EntryType): Color = when (type) {
    EntryType.COURSE           -> Color(0xFF00FF88)
    EntryType.LESSON           -> Color(0xFFFFD700)
    EntryType.BLOCK            -> Color(0xFF00BFFF)
    EntryType.FEATURE          -> Color(0xFFFF9F43)
    EntryType.UI_COMPONENT     -> Color(0xFFBB86FC)
    EntryType.SCREEN           -> Color(0xFFBB86FC)
    EntryType.SECTION          -> Color(0xFFCF6679)
    EntryType.COMPONENT        -> Color(0xFF8892B0)
    EntryType.CURRICULUM_MODULE -> Color(0xFF4ECDC4)
    EntryType.MODULE           -> Color(0xFF4ECDC4)
    EntryType.APP              -> Color(0xFFFF6B6B)
    EntryType.ACTION           -> Color(0xFFFF6B35)
    EntryType.SUB_COMPONENT    -> Color(0xFF8892B0)
}
