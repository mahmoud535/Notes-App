package com.example.mynotesapp.presentation.screens.notedetail

data class NoteDetailState(
    val noteId: Long = 0,
    val title: String = "",
    val content: String = "",
    val imageUri: String? = null,
    val isNewNote: Boolean = true,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false,
    val error: String? = null,
    val updatedAt: String? = null
)
