package com.example.mynotesapp.domain.usecase

import com.example.mynotesapp.domain.model.Note
import com.example.mynotesapp.domain.repository.NoteRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Date

class UpdateNoteUseCaseTest {

    private lateinit var repository: NoteRepository
    private lateinit var useCase: UpdateNoteUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = UpdateNoteUseCase(repository)
    }

    @Test
    fun `invoke should update note successfully`() = runTest {
        // Given
        val note = Note(
            id = 1L,
            title = "Updated Note",
            content = "Updated Content",
            imageUri = "file:///test/image.jpg",
            createdAt = Date(),
            updatedAt = Date()
        )
        coEvery { repository.updateNote(note) } returns Unit

        // When
        useCase(note)

        // Then
        coVerify { repository.updateNote(note) }
    }

    @Test
    fun `invoke should handle note without image`() = runTest {
        // Given
        val note = Note(
            id = 1L,
            title = "Note without Image",
            content = "Content without image",
            imageUri = null,
            createdAt = Date(),
            updatedAt = Date()
        )
        coEvery { repository.updateNote(note) } returns Unit

        // When
        useCase(note)

        // Then
        coVerify { repository.updateNote(note) }
    }

    @Test
    fun `invoke should propagate repository exceptions`() = runTest {
        // Given
        val note = Note(
            id = 1L,
            title = "Test Note",
            content = "Test Content",
            imageUri = null,
            createdAt = Date(),
            updatedAt = Date()
        )
        val exception = RuntimeException("Database error")
        coEvery { repository.updateNote(note) } throws exception

        // When & Then
        try {
            useCase(note)
            assert(false) { "Expected exception to be thrown" }
        } catch (e: RuntimeException) {
            assertEquals("Database error", e.message)
        }
    }
}
