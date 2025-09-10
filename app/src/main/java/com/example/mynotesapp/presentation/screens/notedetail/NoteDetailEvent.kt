package com.example.mynotesapp.presentation.screens.notedetail

sealed class NoteDetailEvent {
    data class LoadNote(val noteId: String) : NoteDetailEvent()
    data class TitleChanged(val title: String) : NoteDetailEvent()
    data class ContentChanged(val content: String) : NoteDetailEvent()
    data class ImageUriChanged(val imageUri: String?) : NoteDetailEvent()
    data object SaveNote : NoteDetailEvent()
    data object DeleteNote : NoteDetailEvent()
    data object ClearError : NoteDetailEvent()
}
