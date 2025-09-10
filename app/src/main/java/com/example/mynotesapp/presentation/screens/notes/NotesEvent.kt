package com.example.mynotesapp.presentation.screens.notes

sealed class NotesEvent {
    data object LoadNotes : NotesEvent()
    data class DeleteNote(val noteId: Long) : NotesEvent()
    data object ClearError : NotesEvent()
}
