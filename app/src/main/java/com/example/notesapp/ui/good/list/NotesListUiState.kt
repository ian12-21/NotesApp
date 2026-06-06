package com.example.notesapp.ui.good.list

import com.example.notesapp.data.Note

/**
 * UI State - immutable snapshot stanja ekrana u jednom trenutku.
 *
 * Ključni princip: UI = f(state). UI samo crta ono što piše ovdje.
 * Sve što korisnik vidi mora postojati u UiState-u.
 *
 * Zašto data class s default vrijednostima?
 *   - Lako kreirati početno stanje: NotesListUiState()
 *   - Lako mijenjati samo dio: state.copy(isLoading = true)
 *   - Immutable - ne može se slučajno modificirati iz UI sloja
 */
data class NotesListUiState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val showAddDialog: Boolean = false,
    val draftTitle: String = "",
    val draftContent: String = ""
)
