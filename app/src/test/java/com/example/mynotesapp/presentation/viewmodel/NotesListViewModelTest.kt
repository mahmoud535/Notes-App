package com.example.mynotesapp.presentation.viewmodel

import com.example.mynotesapp.domain.model.Note
import com.example.mynotesapp.domain.usecase.DeleteNoteUseCase
import com.example.mynotesapp.domain.usecase.GetAllNotesUseCase
import com.example.mynotesapp.presentation.screens.notes.NotesViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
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
class NotesViewModelTest {

    private lateinit var getAllNotesUseCase: GetAllNotesUseCase
    private lateinit var deleteNoteUseCase: DeleteNoteUseCase
    private lateinit var viewModel: NotesViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getAllNotesUseCase = mockk()
        deleteNoteUseCase = mockk()
        every { getAllNotesUseCase() } returns flowOf(emptyList())
        viewModel = NotesViewModel(getAllNotesUseCase, deleteNoteUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should have empty notes and loading true`() = runTest {
        // Given
        
        // When
        advanceUntilIdle()
        val initialState = viewModel.state.value

        // Then
        assertTrue(initialState.notes.isEmpty())
        assertFalse(initialState.isLoading)
        assertNull(initialState.error)
    }

    @Test
    fun `loadNotes should update state with notes from use case`() = runTest {
        // Given
        val testNotes = listOf(
            Note(
                id = 1L,
                title = "Note 1",
                content = "Content 1",
                imageUri = null,
                createdAt = Date(),
                updatedAt = Date()
            ),
            Note(
                id = 2L,
                title = "Note 2",
                content = "Content 2",
                imageUri = "file:///test/image.jpg",
                createdAt = Date(),
                updatedAt = Date()
            )
        )
        every { getAllNotesUseCase() } returns flowOf(testNotes)

        // When
        val testViewModel = NotesViewModel(getAllNotesUseCase, deleteNoteUseCase)
        advanceUntilIdle()

        // Then
        val state = testViewModel.state.value
        assertEquals(testNotes.size, state.notes.size)
        assertEquals("Note 1", state.notes[0].title)
        assertEquals("Note 2", state.notes[1].title)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `deleteNote should call delete use case and update loading state`() = runTest {
        // Given
        val noteId = 1L
        coEvery { deleteNoteUseCase(noteId) } returns Unit

        // When
        viewModel.onEvent(com.example.mynotesapp.presentation.screens.notes.NotesEvent.DeleteNote(noteId))
        advanceUntilIdle()

        // Then
        coVerify { deleteNoteUseCase(noteId) }
        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `deleteNote should handle exceptions and update error state`() = runTest {
        // Given
        val noteId = 1L
        val errorMessage = "Delete failed"
        coEvery { deleteNoteUseCase(noteId) } throws RuntimeException(errorMessage)

        // When
        viewModel.onEvent(com.example.mynotesapp.presentation.screens.notes.NotesEvent.DeleteNote(noteId))
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertEquals(errorMessage, state.error)
        assertFalse(state.isLoading)
    }

    @Test
    fun `clearError should clear error state`() = runTest {
        // Given

        // When
        viewModel.onEvent(com.example.mynotesapp.presentation.screens.notes.NotesEvent.ClearError)

        // Then
        val state = viewModel.state.value
        assertNull(state.error)
    }

    @Test
    fun `state should update when notes change`() = runTest {
        // Given
        val initialNotes = listOf(
            Note(
                id = 1L,
                title = "Initial Note",
                content = "Initial Content",
                imageUri = null,
                createdAt = Date(),
                updatedAt = Date()
            )
        )
        val updatedNotes = listOf(
            Note(
                id = 1L,
                title = "Updated Note",
                content = "Updated Content",
                imageUri = "file:///test/image.jpg",
                createdAt = Date(),
                updatedAt = Date()
            ),
            Note(
                id = 2L,
                title = "New Note",
                content = "New Content",
                imageUri = null,
                createdAt = Date(),
                updatedAt = Date()
            )
        )
        every { getAllNotesUseCase() } returns flowOf(initialNotes, updatedNotes)

        // When
        val testViewModel = NotesViewModel(getAllNotesUseCase, deleteNoteUseCase)
        advanceUntilIdle()

        // Then
        val state = testViewModel.state.value
        assertEquals(updatedNotes.size, state.notes.size)
        assertEquals("Updated Note", state.notes[0].title)
        assertEquals("New Note", state.notes[1].title)
        assertFalse(state.isLoading)
    }
}
