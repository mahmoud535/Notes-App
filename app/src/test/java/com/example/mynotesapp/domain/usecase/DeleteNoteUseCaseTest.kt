package com.example.mynotesapp.domain.usecase

import com.example.mynotesapp.domain.repository.NoteRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class DeleteNoteUseCaseTest {

    private lateinit var repository: NoteRepository
    private lateinit var useCase: DeleteNoteUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = DeleteNoteUseCase(repository)
    }

    @Test
    fun `invoke should delete note successfully`() = runTest {
        // Given
        val noteId = 1L
        coEvery { repository.deleteNote(noteId) } returns Unit

        // When
        useCase(noteId)

        // Then
        coVerify { repository.deleteNote(noteId) }
    }

    @Test
    fun `invoke should propagate repository exceptions`() = runTest {
        // Given
        val noteId = 1L
        val exception = RuntimeException("Database error")
        coEvery { repository.deleteNote(noteId) } throws exception

        // When & Then
        try {
            useCase(noteId)
            assert(false) { "Expected exception to be thrown" }
        } catch (e: RuntimeException) {
            assertEquals("Database error", e.message)
        }
    }
}
