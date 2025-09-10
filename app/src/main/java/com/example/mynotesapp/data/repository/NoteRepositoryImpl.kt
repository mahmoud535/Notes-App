package com.example.mynotesapp.data.repository

import com.example.mynotesapp.data.local.dao.NoteDao
import com.example.mynotesapp.data.mapper.NoteMapper
import com.example.mynotesapp.domain.model.Note
import com.example.mynotesapp.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import javax.inject.Inject

class NoteRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao,
) : NoteRepository {

    override fun getAllNotes(): Flow<List<Note>> {
        return noteDao.getAllNotes().map { entities ->
            entities.map { NoteMapper.toDomain(it) }
        }
    }

    override suspend fun getNoteById(id: Long): Note? {
        return noteDao.getNoteById(id)?.let { NoteMapper.toDomain(it) }
    }

    override suspend fun insertNote(note: Note): Long {
        return noteDao.insertNote(NoteMapper.toEntity(note))
    }

    override suspend fun updateNote(note: Note) {
        noteDao.updateNote(NoteMapper.toEntity(note))
    }

    override suspend fun deleteNote(id: Long) {
        val note = getNoteById(id)
        note?.imageUri?.let { imageUri ->
            deleteImageFile(imageUri)
        }
        noteDao.deleteNoteById(id)
    }

    override suspend fun deleteImageFile(imageUri: String) {
        try {
            val file = File(imageUri)
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
