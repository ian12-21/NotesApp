package com.example.notesapp.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * "Lažni" data source - simulira bazu podataka ili remote API.
 *
 * Za demo držimo bilješke u memoriji kroz MutableStateFlow.
 *
 * Singleton - jedna instanca po cijeloj aplikaciji
 * (instanciramo je u NotesApplication klasi).
 *
 * Korištenje StateFlow-a ovdje pokazuje "reactive data layer" pattern:
 * svaki tko se subscribe-a (Repository, ViewModel, UI) automatski dobije
 * notifikaciju kad se podaci promijene.
 *
 * suspend delay() simulira mrežno kašnjenje - u demu se vidi loading spinner.
 */
class FakeNotesDataSource {

    private val _notes = MutableStateFlow(initialNotes())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    private var nextId: Long = initialNotes().size + 1L

    suspend fun addNote(title: String, content: String): Note {
        delay(SIMULATED_DELAY_MS) // simulacija mrežnog zahtjeva
        val newNote = Note(
            id = nextId++,
            title = title,
            content = content
        )
        _notes.update { current -> current + newNote }
        return newNote
    }

    suspend fun updateNote(note: Note) {
        delay(SIMULATED_DELAY_MS)
        _notes.update { current ->
            current.map { if (it.id == note.id) note else it }
        }
    }

    suspend fun deleteNote(id: Long) {
        delay(SIMULATED_DELAY_MS)
        _notes.update { current -> current.filterNot { it.id == id } }
    }

    suspend fun toggleFavorite(id: Long) {
        delay(SIMULATED_DELAY_MS)
        _notes.update { current ->
            current.map { if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it }
        }
    }

    suspend fun getNoteById(id: Long): Note? {
        delay(SIMULATED_DELAY_MS)
        return _notes.value.firstOrNull { it.id == id }
    }

    companion object {
        // Kratki delay - dovoljno da se vidi loading state ali ne iritira
        private const val SIMULATED_DELAY_MS = 400L

        private fun initialNotes(): List<Note> = listOf(
            Note(
                id = 1,
                title = "Dobrodošli u Notes App!",
                content = "Ovo je demo aplikacija za prezentaciju Modern Android App Architecture. " +
                        "Pogledajte BAD i GOOD verziju iste aplikacije.",
                isFavorite = true
            ),
            Note(
                id = 2,
                title = "Kupovina",
                content = "Mlijeko, kruh, jaja, kava, čokolada."
            ),
            Note(
                id = 3,
                title = "Ideje za projekt",
                content = "Razmisliti o tome kako primijeniti MVVM u svom sljedećem projektu. " +
                        "Razdvojiti UI od logike. Koristiti Repository pattern."
            ),
            Note(
                id = 4,
                title = "Knjige za pročitati",
                content = "Clean Code - Robert C. Martin\nPragmatic Programmer - Hunt & Thomas",
                isFavorite = true
            )
        )
    }
}
