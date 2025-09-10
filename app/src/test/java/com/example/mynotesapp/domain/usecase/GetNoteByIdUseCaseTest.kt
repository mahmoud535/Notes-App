package com.example.mynotesapp.domain.usecase

import com.example.mynotesapp.domain.model.Note
import com.example.mynotesapp.domain.repository.NoteRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.util.Date

class GetNoteByIdUseCaseTest {

    private lateinit var repository: NoteRepository
    private lateinit var useCase: GetNoteByIdUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetNoteByIdUseCase(repository)
    }

    @Test
    fun `invoke should return note when found`() = runTest {
        // Given
        val noteId = 1L
        val expectedNote = Note(
            id = noteId,
            title = "Test Note",
            content = "Test Content",
            imageUri = "file:///test/image.jpg",
            createdAt = Date(),
            updatedAt = Date()
        )
        coEvery { repository.getNoteById(noteId) } returns expectedNote

        // When
        val result = useCase(noteId)

        // Then
        assertEquals(expectedNote, result)
    }

    @Test
    fun `invoke should return null when note not found`() = runTest {
        // Given
        val noteId = 999L
        coEvery { repository.getNoteById(noteId) } returns null

        // When
        val result = useCase(noteId)

        // Then
        assertNull(result)
    }

    @Test
    fun `invoke should propagate repository exceptions`() = runTest {
        // Given
        val noteId = 1L
        val exception = RuntimeException("Database error")
        coEvery { repository.getNoteById(noteId) } throws exception

        // When & Then
        try {
            useCase(noteId)
            assert(false) { "Expected exception to be thrown" }
        } catch (e: RuntimeException) {
            assertEquals("Database error", e.message)
        }
    }
}
