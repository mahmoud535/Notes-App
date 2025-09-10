package com.example.mynotesapp.presentation.screens.notes

import com.example.mynotesapp.domain.model.Note

data class NotesState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
