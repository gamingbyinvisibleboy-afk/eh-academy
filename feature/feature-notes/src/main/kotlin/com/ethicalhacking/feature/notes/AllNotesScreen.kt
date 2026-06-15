package com.ethicalhacking.feature.notes

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.database.EHDatabase
import com.ethicalhacking.core.database.entity.NoteEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.ethicalhacking.core.ui.semantics.stableId

class AllNotesViewModel(app: Application) : AndroidViewModel(app) {
    val notes: StateFlow<List<NoteEntity>> = EHDatabase.getInstance(app).noteDao()
        .getAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun delete(note: NoteEntity) = viewModelScope.launch { EHDatabase.getInstance(getApplication()).noteDao().delete(note) }
}

@Composable
fun AllNotesScreen(onBack: () -> Unit, vm: AllNotesViewModel = viewModel()) {
    val notes by vm.notes.collectAsState()
    AllNotesScreenContent(notes = notes, onBack = onBack)
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.ALL_NOTES".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllNotesScreenContent(
    notes: List<NoteEntity>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(0xFF00FF88)
    Scaffold(
        modifier = modifier.stableId("SCREEN.ALL_NOTES"),
        topBar = {
            TopAppBar(
                title = { Text("All Notes", fontWeight = FontWeight.Bold, color = accent) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = accent) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        if (notes.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No notes yet.", color = Color(0xFF8892B0))
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 16.dp)) {
                items(notes, key = { it.id }) { note ->
                    Column(Modifier.fillMaxWidth().background(Color(0xFF111827), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF233554), RoundedCornerShape(12.dp)).padding(12.dp)) {
                        Text("${note.courseId} · ${note.lessonId}", style = MaterialTheme.typography.labelSmall, color = accent)
                        Spacer(Modifier.height(4.dp))
                        Text(note.content, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
