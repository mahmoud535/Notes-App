package com.example.mynotesapp.domain.usecase

import com.example.mynotesapp.domain.model.Note
import javax.inject.Inject

class SaveNoteUseCase @Inject constructor(
    private val insertNoteUseCase: InsertNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase
) {
    suspend operator fun invoke(note: Note?) {
        if (note == null) return
        
        if (note.id == 0L) {
            insertNoteUseCase(note)
        } else {
            updateNoteUseCase(note)
        }
    }
}

