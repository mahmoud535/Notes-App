package com.example.mynotesapp.presentation.screens.notes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.mynotesapp.presentation.navigation.NotesRoutes

@Composable
fun NotesScreen(
    navController: NavHostController,
    viewModel: NotesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    NotesView(
        notes = state.notes,
        isLoading = state.isLoading,
        error = state.error,
        onNoteClick = { noteId ->
            navController.navigate(NotesRoutes.NoteDetail.createRoute(noteId.toString()))
        },
        onDeleteNote = { noteId ->
            viewModel.onEvent(NotesEvent.DeleteNote(noteId))
        }
    )
}
