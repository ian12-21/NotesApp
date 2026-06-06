package com.example.notesapp.ui.good.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.notesapp.NotesApplication
import com.example.notesapp.data.NotesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel za ekran detalja jedne bilješke.
 *
 * SavedStateHandle: način da ViewModel preživi "process death".
 * Process death se događa kad Android ubije proces aplikacije u pozadini
 * zbog nedostatka memorije, ali korisnik se vrati u app.
 * Sustav rekreira sve - SavedStateHandle automatski vraća
 * argumente s kojima je ekran originalno otvoren (npr. noteId iz navigacije).
 *
 * Bez SavedStateHandle bismo nakon process death imali noteId = 0 i bug.
 */
class NoteDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: NotesRepository
) : ViewModel() {

    // Argument iz Navigation grafa, preživi process death zahvaljujući SavedStateHandle
    private val noteId: Long = checkNotNull(savedStateHandle["noteId"]) {
        "noteId argument je obavezan"
    }

    private val _uiState = MutableStateFlow(NoteDetailUiState())
    val uiState: StateFlow<NoteDetailUiState> = _uiState.asStateFlow()

    init {
        loadNote()
    }

    private fun loadNote() {
        viewModelScope.launch {
            val note = repository.getNoteById(noteId)
            if (note == null) {
                _uiState.update { it.copy(isLoading = false, notFound = true) }
            } else {
                _uiState.update {
                    it.copy(
                        note = note,
                        editTitle = note.title,
                        editContent = note.content,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(editTitle = value) }
    }

    fun onContentChange(value: String) {
        _uiState.update { it.copy(editContent = value) }
    }

    fun onSave() {
        val state = _uiState.value
        val original = state.note ?: return
        if (!state.isModified) {
            _uiState.update { it.copy(isSaved = true) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val updated = original.copy(
                title = state.editTitle.trim(),
                content = state.editContent.trim()
            )
            repository.updateNote(updated)
            _uiState.update { it.copy(isSaving = false, isSaved = true, note = updated) }
        }
    }

    fun onToggleFavorite() {
        val current = _uiState.value.note ?: return
        viewModelScope.launch {
            repository.toggleFavorite(current.id)
            val updated = current.copy(isFavorite = !current.isFavorite)
            _uiState.update { it.copy(note = updated) }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as NotesApplication
                val savedStateHandle = this.createSavedStateHandle()
                NoteDetailViewModel(
                    savedStateHandle = savedStateHandle,
                    repository = application.notesRepository
                )
            }
        }
    }
}
