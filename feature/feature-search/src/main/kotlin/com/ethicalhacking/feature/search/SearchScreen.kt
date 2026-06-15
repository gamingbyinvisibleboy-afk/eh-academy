package com.ethicalhacking.feature.search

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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onNavigateToLesson: (courseId: String, topicId: String, lessonId: String) -> Unit,
    modifier: Modifier = Modifier,
    vm: SearchViewModel = viewModel(),
) {
    val query by vm.query.collectAsState()
    val results by vm.results.collectAsState()
    SearchScreenContent(query, results, vm::onQueryChange, onBack, onNavigateToLesson, modifier)
}

/** Stateless Search UI — tagged "SCREEN.SEARCH" for real capture. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreenContent(
    query: String,
    results: List<SearchResult>,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onNavigateToLesson: (courseId: String, topicId: String, lessonId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.stableId("SCREEN.SEARCH"),
        topBar = {
            TopAppBar(
                title = { Text("Search", fontWeight = FontWeight.Bold, color = Color(0xFF00B4D8)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color(0xFF00B4D8)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search lessons, topics, tags...", color = Color(0xFF8892B0)) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color(0xFF00B4D8)) },
                trailingIcon = {
                    if (query.isNotEmpty()) IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Clear, null, tint = Color(0xFF8892B0))
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00B4D8),
                    unfocusedBorderColor = Color(0xFF233554),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color(0xFF00B4D8),
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { }),
                singleLine = true,
            )
            if (query.length >= 2 && results.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No lessons found for \"$query\"", color = Color(0xFF8892B0))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    if (results.isNotEmpty()) {
                        item { Text("${results.size} results", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8892B0), modifier = Modifier.padding(bottom = 4.dp)) }
                    }
                    items(results, key = { it.lessonId }) { result ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .background(Color(0xFF111827), RoundedCornerShape(10.dp))
                                .border(1.dp, Color(0xFF233554), RoundedCornerShape(10.dp))
                                .clickable { onNavigateToLesson(result.courseId, result.topicId, result.lessonId) }
                                .padding(12.dp),
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(result.lessonTitle, fontWeight = FontWeight.Medium, color = Color.White, fontSize = 14.sp)
                                Text("${result.courseTitle} · ${result.topicTitle}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8892B0))
                            }
                            Text(result.lessonType.uppercase(), style = MaterialTheme.typography.labelSmall, color = Color(0xFF00B4D8))
                        }
                    }
                }
            }
        }
    }
}
