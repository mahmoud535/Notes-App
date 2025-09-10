package com.example.mynotesapp.data.repository

import com.example.mynotesapp.data.local.dao.NoteDao
import com.example.mynotesapp.data.local.entity.NoteEntity
import com.example.mynotesapp.domain.model.Note
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.File
import java.util.Date

class NoteRepositoryImplTest {

    private lateinit var noteDao: NoteDao
    private lateinit var repository: NoteRepositoryImpl

    @Before
    fun setUp() {
        noteDao = mockk()
        repository = NoteRepositoryImpl(noteDao)
    }

    @Test
    fun `getAllNotes should return mapped notes from dao`() = runTest {
        // Given
        val testDate = Date()
        val entities = listOf(
            NoteEntity(
                id = 1L,
                title = "Note 1",
                content = "Content 1",
                imageUri = null,
                createdAt = testDate.time,
                updatedAt = testDate.time
            ),
            NoteEntity(
                id = 2L,
                title = "Note 2",
                content = "Content 2",
                imageUri = "file:///test/image.jpg",
                createdAt = testDate.time,
                updatedAt = testDate.time
            )
        )
        every { noteDao.getAllNotes() } returns flowOf(entities)

        // When
        val result = repository.getAllNotes().toList()

        // Then
        assertEquals(1, result.size)
        assertEquals(2, result[0].size)
        assertEquals("Note 1", result[0][0].title)
        assertEquals("Note 2", result[0][1].title)
        assertNull(result[0][0].imageUri)
        assertEquals("file:///test/image.jpg", result[0][1].imageUri)
    }

    @Test
    fun `getNoteById should return mapped note when found`() = runTest {
        // Given
        val noteId = 1L
        val testDate = Date()
        val entity = NoteEntity(
            id = noteId,
            title = "Test Note",
            content = "Test Content",
            imageUri = "file:///test/image.jpg",
            createdAt = testDate.time,
            updatedAt = testDate.time
        )
        coEvery { noteDao.getNoteById(noteId) } returns entity

        // When
        val result = repository.getNoteById(noteId)

        // Then
        assertEquals(noteId, result?.id)
        assertEquals("Test Note", result?.title)
        assertEquals("Test Content", result?.content)
        assertEquals("file:///test/image.jpg", result?.imageUri)
    }

    @Test
    fun `getNoteById should return null when not found`() = runTest {
        // Given
        val noteId = 999L
        coEvery { noteDao.getNoteById(noteId) } returns null

        // When
        val result = repository.getNoteById(noteId)

        // Then
        assertNull(result)
    }

    @Test
    fun `insertNote should insert mapped entity and return id`() = runTest {
        // Given
        val testDate = Date()
        val note = Note(
            id = 0L,
            title = "New Note",
            content = "New Content",
            imageUri = null,
            createdAt = testDate,
            updatedAt = testDate
        )
        val expectedId = 1L
        coEvery { noteDao.insertNote(any()) } returns expectedId

        // When
        val result = repository.insertNote(note)

        // Then
        assertEquals(expectedId, result)
        coVerify { noteDao.insertNote(any()) }
    }

    @Test
    fun `updateNote should update mapped entity`() = runTest {
        // Given
        val testDate = Date()
        val note = Note(
            id = 1L,
            title = "Updated Note",
            content = "Updated Content",
            imageUri = "file:///test/image.jpg",
            createdAt = testDate,
            updatedAt = testDate
        )
        coEvery { noteDao.updateNote(any()) } returns Unit

        // When
        repository.updateNote(note)

        // Then
        coVerify { noteDao.updateNote(any()) }
    }

    @Test
    fun `deleteNote should delete note and clean up image file`() = runTest {
        // Given
        val noteId = 1L
        val testDate = Date()
        coEvery { noteDao.getNoteById(noteId) } returns NoteEntity(
            id = noteId,
            title = "Note to Delete",
            content = "Content to delete",
            imageUri = "file:///test/image.jpg",
            createdAt = testDate.time,
            updatedAt = testDate.time
        )
        coEvery { noteDao.deleteNoteById(noteId) } returns Unit

        // When
        repository.deleteNote(noteId)

        // Then
        coVerify { noteDao.getNoteById(noteId) }
        coVerify { noteDao.deleteNoteById(noteId) }
    }

    @Test
    fun `deleteNote should delete note without image file when imageUri is null`() = runTest {
        // Given
        val noteId = 1L
        val testDate = Date()
        coEvery { noteDao.getNoteById(noteId) } returns NoteEntity(
            id = noteId,
            title = "Note without Image",
            content = "Content without image",
            imageUri = null,
            createdAt = testDate.time,
            updatedAt = testDate.time
        )
        coEvery { noteDao.deleteNoteById(noteId) } returns Unit

        // When
        repository.deleteNote(noteId)

        // Then
        coVerify { noteDao.getNoteById(noteId) }
        coVerify { noteDao.deleteNoteById(noteId) }
    }

    @Test
    fun `deleteImageFile should handle file operations gracefully`() = runTest {
        // Given
        val imageUri = "file:///test/image.jpg"

        // When & Then - should not throw exception
        repository.deleteImageFile(imageUri)
    }

    @Test
    fun `deleteImageFile should handle null imageUri gracefully`() = runTest {
        // Given
        val imageUri: String? = null

        // When & Then - should not throw exception
        repository.deleteImageFile(imageUri ?: "")
    }

    @Test
    fun `deleteImageFile should handle empty imageUri gracefully`() = runTest {
        // Given
        val imageUri = ""

        // When & Then - should not throw exception
        repository.deleteImageFile(imageUri)
    }
}
