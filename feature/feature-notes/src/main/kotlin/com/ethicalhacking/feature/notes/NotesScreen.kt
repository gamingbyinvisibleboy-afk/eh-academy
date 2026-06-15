package com.ethicalhacking.feature.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.database.entity.NoteEntity
import com.ethicalhacking.core.ui.semantics.stableId
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NotesScreen(
    lessonTitle: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    vm: NotesViewModel = viewModel(),
) {
    val notes by vm.notes.collectAsState()
    val draft by vm.draftText.collectAsState()
    val editing by vm.editingNote.collectAsState()
    NotesScreenContent(
        lessonTitle = lessonTitle,
        notes = notes,
        draft = draft,
        isEditing = editing != null,
        onBack = onBack,
        onDraftChange = vm::onDraftChange,
        onSave = vm::saveNote,
        onCancelEdit = vm::startNew,
        onEdit = vm::startEdit,
        onDelete = vm::deleteNote,
        modifier = modifier,
    )
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.NOTES".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreenContent(
    lessonTitle: String,
    notes: List<NoteEntity>,
    draft: String,
    isEditing: Boolean,
    onBack: () -> Unit,
    onDraftChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancelEdit: () -> Unit,
    onEdit: (NoteEntity) -> Unit,
    onDelete: (NoteEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(0xFF00FF88)

    Scaffold(
        modifier = modifier.stableId("SCREEN.NOTES"),
        topBar = {
            TopAppBar(
                title = { Text("Notes", fontWeight = FontWeight.Bold, color = accent) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = accent) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Text(lessonTitle, color = Color(0xFF8892B0), style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp))
            // Draft input
            OutlinedTextField(
                value = draft,
                onValueChange = onDraftChange,
                placeholder = { Text("Write a note...", color = Color(0xFF8892B0)) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                maxLines = 6,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = Color(0xFF233554),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = accent,
                ),
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (isEditing) {
                    TextButton(onClick = onCancelEdit) { Text("Cancel", color = Color(0xFF8892B0)) }
                    Spacer(Modifier.width(8.dp))
                }
                Button(
                    onClick = onSave,
                    enabled = draft.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(if (isEditing) "Update" else "Save Note", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
            if (notes.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(top = 32.dp), contentAlignment = Alignment.Center) {
                    Text("No notes yet. Write your first note above.", color = Color(0xFF8892B0))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(notes, key = { it.id }) { note ->
                        NoteCard(note, accent, onEdit = onEdit, onDelete = onDelete)
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteCard(note: NoteEntity, accent: Color, onEdit: (NoteEntity) -> Unit, onDelete: (NoteEntity) -> Unit) {
    val fmt = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    Column(
        Modifier.fillMaxWidth().background(Color(0xFF111827), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF233554), RoundedCornerShape(12.dp)).padding(12.dp)
    ) {
        Text(note.content, color = Color.White, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(fmt.format(Date(note.updatedAt)), style = MaterialTheme.typography.labelSmall, color = Color(0xFF8892B0))
            Row {
                IconButton(onClick = { onEdit(note) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Edit, null, tint = accent, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = { onDelete(note) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, null, tint = Color(0xFFFF4444), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
