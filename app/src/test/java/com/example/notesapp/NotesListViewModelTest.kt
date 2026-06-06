package com.example.notesapp

import com.example.notesapp.data.Note
import com.example.notesapp.data.NotesRepository
import com.example.notesapp.ui.good.list.NotesListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit testovi za NotesListViewModel.
 *
 * Ključna poenta: ovo se izvršava na JVM-u, bez emulatora i bez Android sustava.
 * Brzo (milisekunde), deterministički, jednostavno za debugiranje.
 *
 * Sve to je moguće JER ViewModel ne zna ništa o Compose / Activity / Context.
 * Trebamo samo Fake Repository - obična Kotlin klasa koja implementira interface.
 *
 * Pokušaj testirati BadNotesScreen ovako - ne ide. Treba ti Compose UI test,
 * pun emulator, deset sekundi po testu.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NotesListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        // ViewModel koristi viewModelScope koji ide na Main dispatcher.
        // U testu zamjenjujemo Main s TestDispatcher-om da možemo kontrolirati vrijeme.
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has loading true`() = runTest {
        val repo = FakeNotesRepository(emptyList())
        val viewModel = NotesListViewModel(repo)

        // Prije advance-a, init je tek postavljen, isLoading = true
        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `loads notes from repository on init`() = runTest {
        val notes = listOf(
            Note(id = 1, title = "Test 1", content = "Sadržaj 1"),
            Note(id = 2, title = "Test 2", content = "Sadržaj 2")
        )
        val repo = FakeNotesRepository(notes)
        val viewModel = NotesListViewModel(repo)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.notes.size)
        assertEquals("Test 1", state.notes[0].title)
        assertEquals(false, state.isLoading)
    }

    @Test
    fun `onConfirmAddNote adds note when title is not blank`() = runTest {
        val repo = FakeNotesRepository(emptyList())
        val viewModel = NotesListViewModel(repo)
        advanceUntilIdle()

        viewModel.onDraftTitleChange("Nova bilješka")
        viewModel.onDraftContentChange("Sadržaj")
        viewModel.onConfirmAddNote()
        advanceUntilIdle()

        assertEquals(1, repo.savedNotes.size)
        assertEquals("Nova bilješka", repo.savedNotes[0].title)
        // Dialog se zatvorio i draft je resetiran
        assertEquals(false, viewModel.uiState.value.showAddDialog)
        assertEquals("", viewModel.uiState.value.draftTitle)
    }

    @Test
    fun `onConfirmAddNote does nothing when title is blank`() = runTest {
        val repo = FakeNotesRepository(emptyList())
        val viewModel = NotesListViewModel(repo)
        advanceUntilIdle()

        viewModel.onDraftTitleChange("   ") // samo razmaci
        viewModel.onConfirmAddNote()
        advanceUntilIdle()

        assertEquals(0, repo.savedNotes.size)
    }

    @Test
    fun `onDeleteNote removes note from repository`() = runTest {
        val notes = listOf(
            Note(id = 1, title = "Test", content = "")
        )
        val repo = FakeNotesRepository(notes)
        val viewModel = NotesListViewModel(repo)
        advanceUntilIdle()

        viewModel.onDeleteNote(1)
        advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.notes.size)
    }
}

/**
 * Fake implementacija Repository-a za testove.
 *
 * Ovo je razlog zašto smo Repository definirali kao interface:
 * možemo mu napraviti minimalnu implementaciju za test - bez baze, bez API-ja,
 * bez ičega što usporava i komplicira test.
 */
private class FakeNotesRepository(initial: List<Note>) : NotesRepository {
    val savedNotes = mutableListOf<Note>().apply { addAll(initial) }
    private val _flow = MutableStateFlow(initial)
    override val notes: Flow<List<Note>> = _flow.asStateFlow()

    override suspend fun addNote(title: String, content: String) {
        val newNote = Note(
            id = (savedNotes.maxOfOrNull { it.id } ?: 0L) + 1,
            title = title,
            content = content
        )
        savedNotes += newNote
        _flow.update { savedNotes.toList() }
    }

    override suspend fun updateNote(note: Note) {
        val idx = savedNotes.indexOfFirst { it.id == note.id }
        if (idx >= 0) savedNotes[idx] = note
        _flow.update { savedNotes.toList() }
    }

    override suspend fun deleteNote(id: Long) {
        savedNotes.removeAll { it.id == id }
        _flow.update { savedNotes.toList() }
    }

    override suspend fun toggleFavorite(id: Long) {
        val idx = savedNotes.indexOfFirst { it.id == id }
        if (idx >= 0) savedNotes[idx] = savedNotes[idx].copy(isFavorite = !savedNotes[idx].isFavorite)
        _flow.update { savedNotes.toList() }
    }

    override suspend fun getNoteById(id: Long): Note? = savedNotes.firstOrNull { it.id == id }
}
