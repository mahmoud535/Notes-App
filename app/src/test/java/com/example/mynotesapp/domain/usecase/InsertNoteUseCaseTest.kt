package com.example.mynotesapp.domain.usecase

import com.example.mynotesapp.domain.model.Note
import com.example.mynotesapp.domain.repository.NoteRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Date

class InsertNoteUseCaseTest {

    private lateinit var repository: NoteRepository
    private lateinit var useCase: InsertNoteUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = InsertNoteUseCase(repository)
    }

    @Test
    fun `invoke should insert note and return generated id`() = runTest {
        // Given
        val note = Note(
            id = 0L,
            title = "New Note",
            content = "New Content",
            imageUri = null,
            createdAt = Date(),
            updatedAt = Date()
        )
        val expectedId = 1L
        coEvery { repository.insertNote(note) } returns expectedId

        // When
        val result = useCase(note)

        // Then
        assertEquals(expectedId, result)
    }

    @Test
    fun `invoke should handle note with image`() = runTest {
        // Given
        val note = Note(
            id = 0L,
            title = "Note with Image",
            content = "Content with image",
            imageUri = "file:///test/image.jpg",
            createdAt = Date(),
            updatedAt = Date()
        )
        val expectedId = 2L
        coEvery { repository.insertNote(note) } returns expectedId

        // When
        val result = useCase(note)

        // Then
        assertEquals(expectedId, result)
    }

    @Test
    fun `invoke should propagate repository exceptions`() = runTest {
        // Given
        val note = Note(
            id = 0L,
            title = "Test Note",
            content = "Test Content",
            imageUri = null,
            createdAt = Date(),
            updatedAt = Date()
        )
        val exception = RuntimeException("Database error")
        coEvery { repository.insertNote(note) } throws exception

        // When & Then
        try {
            useCase(note)
            assert(false) { "Expected exception to be thrown" }
        } catch (e: RuntimeException) {
            assertEquals("Database error", e.message)
        }
    }
}
