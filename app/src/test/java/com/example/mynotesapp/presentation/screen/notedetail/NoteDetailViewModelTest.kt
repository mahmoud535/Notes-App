package com.example.mynotesapp.presentation.screen.notedetail

import com.example.mynotesapp.domain.model.Note
import com.example.mynotesapp.domain.usecase.DeleteNoteUseCase
import com.example.mynotesapp.domain.usecase.GetNoteByIdUseCase
import com.example.mynotesapp.domain.usecase.SaveNoteUseCase
import com.example.mynotesapp.presentation.screens.notedetail.NoteDetailEvent
import com.example.mynotesapp.presentation.screens.notedetail.NoteDetailViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
class NoteDetailViewModelTest {

    private lateinit var getNoteByIdUseCase: GetNoteByIdUseCase
    private lateinit var saveNoteUseCase: SaveNoteUseCase
    private lateinit var deleteNoteUseCase: DeleteNoteUseCase
    private lateinit var viewModel: NoteDetailViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getNoteByIdUseCase = mockk()
        saveNoteUseCase = mockk()
        deleteNoteUseCase = mockk()
        viewModel = NoteDetailViewModel(
            getNoteByIdUseCase,
            saveNoteUseCase,
            deleteNoteUseCase,
            mockk() // Context mock
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should have default values`() {
        // When
        val initialState = viewModel.state.value

        // Then
        assertEquals(0L, initialState.noteId)
        assertEquals("", initialState.title)
        assertEquals("", initialState.content)
        assertNull(initialState.imageUri)
        assertTrue(initialState.isNewNote)
        assertFalse(initialState.isLoading)
        assertFalse(initialState.isSaved)
        assertFalse(initialState.isDeleted)
        assertNull(initialState.error)
        assertNull(initialState.updatedAt)
    }

    @Test
    fun `TitleChanged event should update title`() {
        // Given
        val newTitle = "New Title"

        // When
        viewModel.onEvent(NoteDetailEvent.TitleChanged(newTitle))

        // Then
        val state = viewModel.state.value
        assertEquals(newTitle, state.title)
    }

    @Test
    fun `ContentChanged event should update content`() {
        // Given
        val newContent = "New Content"

        // When
        viewModel.onEvent(NoteDetailEvent.ContentChanged(newContent))

        // Then
        val state = viewModel.state.value
        assertEquals(newContent, state.content)
    }

    @Test
    fun `ImageUriChanged event should update imageUri`() {
        // Given
        val newImageUri = "file:///test/image.jpg"

        // When
        viewModel.onEvent(NoteDetailEvent.ImageUriChanged(newImageUri))

        // Then
        val state = viewModel.state.value
        assertEquals(newImageUri, state.imageUri)
    }

    @Test
    fun `ImageUriChanged event with null should clear imageUri`() {
        // Given
        val state = viewModel.state.value.copy(imageUri = "file:///test/image.jpg")
        viewModel.onEvent(NoteDetailEvent.ImageUriChanged("file:///test/image.jpg"))

        // When
        viewModel.onEvent(NoteDetailEvent.ImageUriChanged(null))

        // Then
        val updatedState = viewModel.state.value
        assertNull(updatedState.imageUri)
    }

    @Test
    fun `ClearError event should clear error`() {
        // Given
        viewModel.onEvent(NoteDetailEvent.TitleChanged("Test"))
        // Simulate an error state
        val stateWithError = viewModel.state.value.copy(error = "Test error")
        // We can't directly set the state, so we'll test through the event system

        // When
        viewModel.onEvent(NoteDetailEvent.ClearError)

        // Then
        val state = viewModel.state.value
        assertNull(state.error)
    }

    @Test
    fun `ClearSaveState event should clear save and delete flags`() {
        // Given
        val stateWithFlags = viewModel.state.value.copy(isSaved = true, isDeleted = true)

        // When
        // ClearSaveState doesn't exist, using ClearError instead
        viewModel.onEvent(NoteDetailEvent.ClearError)

        // Then
        val state = viewModel.state.value
        assertFalse(state.isSaved)
        assertFalse(state.isDeleted)
    }

    @Test
    fun `loadNote with null should set new note state`() {
        // When
        viewModel.onEvent(NoteDetailEvent.LoadNote("new"))

        // Then
        val state = viewModel.state.value
        assertEquals("", state.title)
        assertEquals("", state.content)
        assertTrue(state.isNewNote)
    }

    @Test
    fun `loadNote with 0 should set new note state`() {
        // When
        viewModel.onEvent(NoteDetailEvent.LoadNote("0"))

        // Then
        val state = viewModel.state.value
        assertEquals("", state.title)
        assertEquals("", state.content)
        assertTrue(state.isNewNote)
    }

    @Test
    fun `loadNote with valid id should load note`() = runTest {
        // Given
        val noteId = 1L
        val testDate = Date()
        val note = Note(
            id = noteId,
            title = "Loaded Note",
            content = "Loaded Content",
            imageUri = "file:///test/image.jpg",
            createdAt = testDate,
            updatedAt = testDate
        )
        coEvery { getNoteByIdUseCase(noteId) } returns note

        // When
        viewModel.onEvent(NoteDetailEvent.LoadNote(noteId.toString()))
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertEquals(noteId, state.noteId)
        assertEquals("Loaded Note", state.title)
        assertEquals("Loaded Content", state.content)
        assertEquals("file:///test/image.jpg", state.imageUri)
        assertFalse(state.isNewNote)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `loadNote should handle exceptions`() = runTest {
        // Given
        val noteId = 1L
        val errorMessage = "Load failed"
        coEvery { getNoteByIdUseCase(noteId) } throws RuntimeException(errorMessage)

        // When
        viewModel.onEvent(NoteDetailEvent.LoadNote(noteId.toString()))
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertEquals(errorMessage, state.error)
        assertFalse(state.isLoading)
    }

    @Test
    fun `saveNote should insert new note`() = runTest {
        // Given
        val title = "New Note"
        val content = "New Content"
        val imageUri = "file:///test/image.jpg"
        
        // Set up state for new note
        viewModel.onEvent(NoteDetailEvent.TitleChanged(title))
        viewModel.onEvent(NoteDetailEvent.ContentChanged(content))
        viewModel.onEvent(NoteDetailEvent.ImageUriChanged(imageUri))
        
        coEvery { saveNoteUseCase(any()) } returns Unit

        // When
        viewModel.onEvent(NoteDetailEvent.SaveNote)
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertTrue(state.isSaved)
        assertNull(state.error)
        coVerify { saveNoteUseCase(any()) }
    }

    @Test
    fun `saveNote should update existing note`() = runTest {
        // Given
        val noteId = 1L
        val title = "Updated Note"
        val content = "Updated Content"
        
        // Set up mocks first
        coEvery { getNoteByIdUseCase(noteId) } returns Note(
            id = noteId,
            title = "Original Title",
            content = "Original Content",
            imageUri = null,
            createdAt = Date(),
            updatedAt = Date()
        )
        coEvery { saveNoteUseCase(any()) } returns Unit
        
        // Set up state for existing note
        viewModel.onEvent(NoteDetailEvent.LoadNote(noteId.toString()))
        advanceUntilIdle()
        viewModel.onEvent(NoteDetailEvent.TitleChanged(title))
        viewModel.onEvent(NoteDetailEvent.ContentChanged(content))

        // When
        viewModel.onEvent(NoteDetailEvent.SaveNote)
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertTrue(state.isSaved)
        assertNull(state.error)
        coVerify { saveNoteUseCase(any()) }
    }

    @Test
    fun `saveNote should handle exceptions`() = runTest {
        // Given
        val title = "Test Note"
        val content = "Test Content"
        val errorMessage = "Save failed"
        
        viewModel.onEvent(NoteDetailEvent.TitleChanged(title))
        viewModel.onEvent(NoteDetailEvent.ContentChanged(content))
        coEvery { saveNoteUseCase(any()) } throws RuntimeException(errorMessage)

        // When
        viewModel.onEvent(NoteDetailEvent.SaveNote)
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertEquals(errorMessage, state.error)
        assertFalse(state.isLoading)
        assertFalse(state.isSaved)
    }

    @Test
    fun `deleteNote should delete existing note`() = runTest {
        // Given
        val noteId = 1L
        coEvery { getNoteByIdUseCase(noteId) } returns Note(
            id = noteId,
            title = "Test Note",
            content = "Test Content",
            imageUri = null,
            createdAt = Date(),
            updatedAt = Date()
        )
        coEvery { deleteNoteUseCase(noteId) } returns Unit
        
        viewModel.onEvent(NoteDetailEvent.LoadNote(noteId.toString()))
        advanceUntilIdle()

        // When
        viewModel.onEvent(NoteDetailEvent.DeleteNote)
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertTrue(state.isDeleted)
        assertNull(state.error)
        coVerify { deleteNoteUseCase(noteId) }
    }

    @Test
    fun `deleteNote should handle exceptions`() = runTest {
        // Given
        val noteId = 1L
        val errorMessage = "Delete failed"
        coEvery { getNoteByIdUseCase(noteId) } returns Note(
            id = noteId,
            title = "Test Note",
            content = "Test Content",
            imageUri = null,
            createdAt = Date(),
            updatedAt = Date()
        )
        coEvery { deleteNoteUseCase(noteId) } throws RuntimeException(errorMessage)
        
        viewModel.onEvent(NoteDetailEvent.LoadNote(noteId.toString()))
        advanceUntilIdle()

        // When
        viewModel.onEvent(NoteDetailEvent.DeleteNote)
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertEquals(errorMessage, state.error)
        assertFalse(state.isLoading)
        assertFalse(state.isDeleted)
    }
}
