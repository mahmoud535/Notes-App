package com.example.mynotesapp.data.local.entity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteEntityTest {

    @Test
    fun `noteEntity should be created with correct properties`() {
        // Given
        val id = 1L
        val title = "Test Note"
        val content = "Test Content"
        val imageUri = "file:///test/image.jpg"
        val createdAt = 1640995200000L
        val updatedAt = 1641081600000L

        // When
        val noteEntity = NoteEntity(
            id = id,
            title = title,
            content = content,
            imageUri = imageUri,
            createdAt = createdAt,
            updatedAt = updatedAt
        )

        // Then
        assertEquals(id, noteEntity.id)
        assertEquals(title, noteEntity.title)
        assertEquals(content, noteEntity.content)
        assertEquals(imageUri, noteEntity.imageUri)
        assertEquals(createdAt, noteEntity.createdAt)
        assertEquals(updatedAt, noteEntity.updatedAt)
    }

    @Test
    fun `noteEntity should be created with default values`() {
        // When
        val noteEntity = NoteEntity(
            title = "Test Note",
            content = "Test Content",
            createdAt = 1640995200000L,
            updatedAt = 1641081600000L
        )

        // Then
        assertEquals(0L, noteEntity.id)
        assertEquals("Test Note", noteEntity.title)
        assertEquals("Test Content", noteEntity.content)
        assertNull(noteEntity.imageUri)
        assertEquals(1640995200000L, noteEntity.createdAt)
        assertEquals(1641081600000L, noteEntity.updatedAt)
    }

    @Test
    fun `noteEntity should be created with null imageUri`() {
        // When
        val noteEntity = NoteEntity(
            id = 1L,
            title = "Test Note",
            content = "Test Content",
            imageUri = null,
            createdAt = 1640995200000L,
            updatedAt = 1641081600000L
        )

        // Then
        assertNull(noteEntity.imageUri)
    }

    @Test
    fun `noteEntity copy should work correctly`() {
        // Given
        val originalNoteEntity = NoteEntity(
            id = 1L,
            title = "Original Title",
            content = "Original Content",
            imageUri = "file:///test/original.jpg",
            createdAt = 1640995200000L,
            updatedAt = 1641081600000L
        )

        // When
        val copiedNoteEntity = originalNoteEntity.copy(
            title = "Updated Title",
            content = "Updated Content"
        )

        // Then
        assertEquals(1L, copiedNoteEntity.id)
        assertEquals("Updated Title", copiedNoteEntity.title)
        assertEquals("Updated Content", copiedNoteEntity.content)
        assertEquals("file:///test/original.jpg", copiedNoteEntity.imageUri)
        assertEquals(1640995200000L, copiedNoteEntity.createdAt)
        assertEquals(1641081600000L, copiedNoteEntity.updatedAt)
    }

    @Test
    fun `noteEntity copy should handle null imageUri`() {
        // Given
        val originalNoteEntity = NoteEntity(
            id = 1L,
            title = "Original Title",
            content = "Original Content",
            imageUri = "file:///test/original.jpg",
            createdAt = 1640995200000L,
            updatedAt = 1641081600000L
        )

        // When
        val copiedNoteEntity = originalNoteEntity.copy(imageUri = null)

        // Then
        assertNull(copiedNoteEntity.imageUri)
        assertEquals("Original Title", copiedNoteEntity.title)
        assertEquals("Original Content", copiedNoteEntity.content)
    }

    @Test
    fun `noteEntity with same properties but different timestamps should not be equal`() {
        // Given
        val noteEntity1 = NoteEntity(
            id = 1L,
            title = "Test Note",
            content = "Test Content",
            imageUri = "file:///test/image.jpg",
            createdAt = 1640995200000L,
            updatedAt = 1640995200000L
        )
        val noteEntity2 = NoteEntity(
            id = 1L,
            title = "Test Note",
            content = "Test Content",
            imageUri = "file:///test/image.jpg",
            createdAt = 1640995200000L,
            updatedAt = 1641081600000L
        )

        // When & Then
        assertNotEquals(noteEntity1, noteEntity2)
    }

    @Test
    fun `noteEntity with different imageUri should not be equal`() {
        // Given
        val noteEntity1 = NoteEntity(
            id = 1L,
            title = "Test Note",
            content = "Test Content",
            imageUri = "file:///test/image1.jpg",
            createdAt = 1640995200000L,
            updatedAt = 1641081600000L
        )
        val noteEntity2 = NoteEntity(
            id = 1L,
            title = "Test Note",
            content = "Test Content",
            imageUri = "file:///test/image2.jpg",
            createdAt = 1640995200000L,
            updatedAt = 1641081600000L
        )

        // When & Then
        assertNotEquals(noteEntity1, noteEntity2)
    }

    @Test
    fun `noteEntity with one null imageUri should not be equal to noteEntity with imageUri`() {
        // Given
        val noteEntity1 = NoteEntity(
            id = 1L,
            title = "Test Note",
            content = "Test Content",
            imageUri = null,
            createdAt = 1640995200000L,
            updatedAt = 1641081600000L
        )
        val noteEntity2 = NoteEntity(
            id = 1L,
            title = "Test Note",
            content = "Test Content",
            imageUri = "file:///test/image.jpg",
            createdAt = 1640995200000L,
            updatedAt = 1641081600000L
        )

        // When & Then
        assertNotEquals(noteEntity1, noteEntity2)
    }
}
