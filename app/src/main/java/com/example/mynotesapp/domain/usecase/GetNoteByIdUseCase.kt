package com.example.mynotesapp.domain.usecase

import com.example.mynotesapp.domain.model.Note
import com.example.mynotesapp.domain.repository.NoteRepository
import javax.inject.Inject

class GetNoteByIdUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(id: Long): Note? = repository.getNoteById(id)
}
