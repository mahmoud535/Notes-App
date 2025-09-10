package com.example.mynotesapp.presentation.navigation

sealed class NotesRoutes(val route: String) {
    data object NotesList : NotesRoutes("notes_list")
    data object NoteDetail : NotesRoutes("note_detail/{noteId}") {
        fun createRoute(noteId: String) = "note_detail/$noteId"
    }
}
