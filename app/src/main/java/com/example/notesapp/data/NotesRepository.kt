package com.example.notesapp.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository INTERFACE - definira ŠTO se može s podacima, ne KAKO.
 *
 * Zašto interface, a ne odmah klasa?
 *   1) ViewModel ovisi o apstrakciji, ne o konkretnoj implementaciji
 *      → lakše testiranje (mock/fake implementacija u testu).
 *   2) Lako zamijeniti FakeDataSource za pravi Room ili Retrofit
 *      bez mijenjanja ViewModela ili UI-a.
 *
 * Repository je JEDINA točka kroz koju ViewModel pristupa podacima.
 * U pravoj aplikaciji Repository orkestrira više izvora (Room + Retrofit + cache)
 * i nudi "Single Source of Truth" prema ostatku aplikacije.
 */
interface NotesRepository {
    val notes: Flow<List<Note>>
    suspend fun addNote(title: String, content: String)
    suspend fun updateNote(note: Note)
    suspend fun deleteNote(id: Long)
    suspend fun toggleFavorite(id: Long)
    suspend fun getNoteById(id: Long): Note?
}

/**
 * Implementacija koja koristi FakeNotesDataSource.
 * U pravoj aplikaciji bi ovdje bila orkestracija više izvora podataka.
 */
class NotesRepositoryImpl(
    private val dataSource: FakeNotesDataSource
) : NotesRepository {

    override val notes: Flow<List<Note>> = dataSource.notes

    override suspend fun addNote(title: String, content: String) {
        dataSource.addNote(title, content)
    }

    override suspend fun updateNote(note: Note) {
        dataSource.updateNote(note)
    }

    override suspend fun deleteNote(id: Long) {
        dataSource.deleteNote(id)
    }

    override suspend fun toggleFavorite(id: Long) {
        dataSource.toggleFavorite(id)
    }

    override suspend fun getNoteById(id: Long): Note? {
        return dataSource.getNoteById(id)
    }
}
