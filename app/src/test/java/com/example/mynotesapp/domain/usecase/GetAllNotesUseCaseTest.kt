package com.example.mynotesapp.domain.usecase

import com.example.mynotesapp.domain.model.Note
import com.example.mynotesapp.domain.repository.NoteRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Date

class GetAllNotesUseCaseTest {

    private lateinit var repository: NoteRepository
    private lateinit var useCase: GetAllNotesUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetAllNotesUseCase(repository)
    }

    @Test
    fun `invoke should return all notes from repository`() = runTest {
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
        coEvery { repository.getAllNotes() } returns flowOf(testNotes)

        // When
        val result = useCase().toList()

        // Then
        assertEquals(1, result.size)
        assertEquals(testNotes, result[0])
    }

    @Test
    fun `invoke should return empty list when repository returns empty list`() = runTest {
        // Given
        coEvery { repository.getAllNotes() } returns flowOf(emptyList())

        // When
        val result = useCase().toList()

        // Then
        assertEquals(1, result.size)
        assertEquals(emptyList<Note>(), result[0])
    }

    @Test
    fun `invoke should propagate repository exceptions`() = runTest {
        // Given
        val exception = RuntimeException("Database error")
        coEvery { repository.getAllNotes() } throws exception

        // When & Then
        try {
            useCase().toList()
            assert(false) { "Expected exception to be thrown" }
        } catch (e: RuntimeException) {
            assertEquals("Database error", e.message)
        }
    }
}
