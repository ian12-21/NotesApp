package com.example.notesapp.ui.good.detail

import com.example.notesapp.data.Note

/**
 * UI State za detail/edit ekran jedne bilješke.
 *
 * Razdvajamo "originalni" Note i "draft" polja (editTitle, editContent)
 * da možemo pratiti je li korisnik nešto promijenio (isModified)
 * i omogućiti "Discard changes" funkcionalnost.
 */
data class NoteDetailUiState(
    val note: Note? = null,
    val isLoading: Boolean = true,
    val notFound: Boolean = false,
    val editTitle: String = "",
    val editContent: String = "",
    val isSaving: Boolean = false,
    val isSaved: Boolean = false // signalizira UI-u da se može vratiti nazad
) {
    val isModified: Boolean
        get() = note != null && (editTitle != note.title || editContent != note.content)
}
