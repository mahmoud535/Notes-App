package com.example.mynotesapp.data.mapper

import com.example.mynotesapp.data.local.entity.NoteEntity
import com.example.mynotesapp.domain.model.Note
import java.util.Date

object NoteMapper {
    fun toDomain(entity: NoteEntity): Note {
        return Note(
            id = entity.id,
            title = entity.title,
            content = entity.content,
            imageUri = entity.imageUri,
            createdAt = Date(entity.createdAt),
            updatedAt = Date(entity.updatedAt)
        )
    }

    fun toEntity(domain: Note): NoteEntity {
        return NoteEntity(
            id = domain.id,
            title = domain.title,
            content = domain.content,
            imageUri = domain.imageUri,
            createdAt = domain.createdAt.time,
            updatedAt = domain.updatedAt.time
        )
    }
}
