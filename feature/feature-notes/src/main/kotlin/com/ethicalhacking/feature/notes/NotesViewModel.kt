package com.ethicalhacking.feature.notes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.database.EHDatabase
import com.ethicalhacking.core.database.entity.NoteEntity
import com.ethicalhacking.core.gamification.engine.XpEngine
import com.ethicalhacking.core.gamification.repository.GamificationRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NotesViewModel(
    app: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(app) {

    private val courseId: String = savedStateHandle["courseId"] ?: ""
    private val lessonId: String = savedStateHandle["lessonId"] ?: ""
    private val db = EHDatabase.getInstance(app)
    private val xpEngine = XpEngine(GamificationRepository(app))

    val notes: StateFlow<List<NoteEntity>> =
        db.noteDao().getNotesForLesson(courseId, lessonId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _editingNote = MutableStateFlow<NoteEntity?>(null)
    val editingNote: StateFlow<NoteEntity?> = _editingNote.asStateFlow()

    private val _draftText = MutableStateFlow("")
    val draftText: StateFlow<String> = _draftText.asStateFlow()

    fun onDraftChange(text: String) { _draftText.value = text }

    fun startNew() { _editingNote.value = null; _draftText.value = "" }

    fun startEdit(note: NoteEntity) { _editingNote.value = note; _draftText.value = note.content }

    fun saveNote() {
        val text = _draftText.value.trim()
        if (text.isEmpty()) return
        viewModelScope.launch {
            val existing = _editingNote.value
            db.noteDao().upsert(
                NoteEntity(
                    id = existing?.id ?: 0,
                    courseId = courseId,
                    lessonId = lessonId,
                    content = text,
                    updatedAt = System.currentTimeMillis(),
                )
            )
            if (existing == null) xpEngine.onNoteWritten()
            _editingNote.value = null
            _draftText.value = ""
        }
    }

    fun deleteNote(note: NoteEntity) = viewModelScope.launch { db.noteDao().delete(note) }
}
