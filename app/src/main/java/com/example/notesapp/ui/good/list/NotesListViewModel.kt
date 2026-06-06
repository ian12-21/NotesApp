package com.example.notesapp.ui.good.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.notesapp.NotesApplication
import com.example.notesapp.data.NotesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel za listu bilješki - srce MVVM arhitekture.
 *
 * Odgovornosti:
 *   1. Drži UI state (u StateFlow-u) i preživljava konfiguracijske promjene.
 *   2. Reagira na korisnikove akcije (addNote, deleteNote, ...).
 *   3. Komunicira s Repository-em - ne zna ništa o tome odakle dolaze podaci.
 *
 * Što NE zna:
 *   - Ne zna ništa o Compose, View-ovima, Activity-u ili Context-u.
 *   - Zato se može testirati kao obična Kotlin klasa, bez Androida.
 *
 * viewModelScope: automatski se gasi kad se ViewModel uništi
 *   → nema memory leakova, nema "zombie" coroutina.
 */
class NotesListViewModel(
    private val repository: NotesRepository
) : ViewModel() {

    // _uiState je PRIVATE mutable - samo ViewModel može pisati.
    private val _uiState = MutableStateFlow(NotesListUiState(isLoading = true))

    // uiState je PUBLIC read-only - UI samo čita.
    // Ovo je važan pattern za inkapsulaciju.
    val uiState: StateFlow<NotesListUiState> = _uiState.asStateFlow()

    init {
        observeNotes()
    }

    /**
     * Subscribe na Flow iz Repository-a.
     * Svaki put kad se podaci u data sloju promijene,
     * onEach se okine i ažurira UI state - UI se automatski rerendera.
     */
    private fun observeNotes() {
        repository.notes
            .onEach { notes ->
                _uiState.update { it.copy(notes = notes, isLoading = false, errorMessage = null) }
            }
            .catch { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
            .launchIn(viewModelScope)
    }

    fun onAddNoteClick() {
        _uiState.update { it.copy(showAddDialog = true) }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(showAddDialog = false, draftTitle = "", draftContent = "") }
    }

    fun onDraftTitleChange(value: String) {
        _uiState.update { it.copy(draftTitle = value) }
    }

    fun onDraftContentChange(value: String) {
        _uiState.update { it.copy(draftContent = value) }
    }

    fun onConfirmAddNote() {
        val title = _uiState.value.draftTitle.trim()
        val content = _uiState.value.draftContent.trim()
        if (title.isBlank()) return

        viewModelScope.launch {
            repository.addNote(title, content)
            _uiState.update { it.copy(showAddDialog = false, draftTitle = "", draftContent = "") }
        }
    }

    fun onToggleFavorite(id: Long) {
        viewModelScope.launch {
            repository.toggleFavorite(id)
        }
    }

    fun onDeleteNote(id: Long) {
        viewModelScope.launch {
            repository.deleteNote(id)
        }
    }

    fun onErrorShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /**
     * Factory pattern za kreiranje ViewModela s parametrima.
     * Bez ovog, ViewModel mora imati prazan konstruktor.
     * Hilt bi ovo radio automatski preko @HiltViewModel anotacije.
     */
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as NotesApplication
                NotesListViewModel(repository = application.notesRepository)
            }
        }
    }
}
