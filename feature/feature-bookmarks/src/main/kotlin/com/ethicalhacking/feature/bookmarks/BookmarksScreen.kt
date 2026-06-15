package com.ethicalhacking.feature.bookmarks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.database.entity.BookmarkEntity
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun BookmarksScreen(
    onBack: () -> Unit,
    onNavigateToLesson: (courseId: String, lessonId: String) -> Unit,
    modifier: Modifier = Modifier,
    vm: BookmarksViewModel = viewModel(),
) {
    val bookmarks by vm.bookmarks.collectAsState()
    BookmarksScreenContent(
        bookmarks = bookmarks,
        onBack = onBack,
        onNavigateToLesson = onNavigateToLesson,
        onRemoveBookmark = vm::removeBookmark,
        modifier = modifier,
    )
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.BOOKMARKS".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreenContent(
    bookmarks: List<BookmarkEntity>,
    onBack: () -> Unit,
    onNavigateToLesson: (courseId: String, lessonId: String) -> Unit,
    onRemoveBookmark: (BookmarkEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(0xFFFFD700)

    Scaffold(
        modifier = modifier.stableId("SCREEN.BOOKMARKS"),
        topBar = {
            TopAppBar(
                title = { Text("Bookmarks", fontWeight = FontWeight.Bold, color = accent) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = accent) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        if (bookmarks.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔖", fontSize = androidx.compose.ui.unit.TextUnit.Unspecified)
                    Spacer(Modifier.height(12.dp))
                    Text("No bookmarks yet.", color = Color(0xFF8892B0))
                    Text("Tap the bookmark icon on any lesson.", color = Color(0xFF8892B0), style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
            ) {
                item { Text("${bookmarks.size} bookmarked", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8892B0)) }
                items(bookmarks, key = { it.id }) { bm ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(Color(0xFF111827), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF233554), RoundedCornerShape(12.dp))
                            .clickable { onNavigateToLesson(bm.courseId, bm.lessonId) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Bookmark, null, tint = accent, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(bm.lessonTitle, fontWeight = FontWeight.Medium, color = Color.White)
                            Text(bm.courseTitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFF8892B0))
                        }
                        IconButton(onClick = { onRemoveBookmark(bm) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.BookmarkRemove, null, tint = Color(0xFF8892B0), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
