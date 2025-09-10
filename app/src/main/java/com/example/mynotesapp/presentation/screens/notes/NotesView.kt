package com.example.mynotesapp.presentation.screens.notes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.mynotesapp.R
import com.example.mynotesapp.domain.model.Note
import com.example.mynotesapp.presentation.components.NoteItem
import com.example.mynotesapp.presentation.theme.MyNotesAppTheme
import java.text.SimpleDateFormat
import java.util.*

@Preview(showBackground = true)
@Composable
fun NotesViewPreview() {
    val sampleNotes = listOf(
        Note(
            id = 1L,
            title = "First Note",
            content = "This is the first note with some sample content.",
            imageUri = "",
            createdAt = Date(),
            updatedAt = Date()
        ),
        Note(
            id = 2L,
            title = "Second Note",
            content = "This is the second note without an image.",
            imageUri = null,
            createdAt = Date(),
            updatedAt = Date()
        ),
        Note(
            id = 3L,
            title = "Third Note",
            content = "This is the third note with a very long content that should be truncated properly.",
            imageUri = null,
            createdAt = Date(),
            updatedAt = Date()
        )
    )

    MyNotesAppTheme {
        NotesView(
            notes = sampleNotes,
            isLoading = false,
            error = null,
            onNoteClick = { },
            onDeleteNote = { }
        )
    }
}

@Composable
fun NotesView(
    notes: List<Note>,
    isLoading: Boolean,
    error: String?,
    onNoteClick: (Long) -> Unit,
    onDeleteNote: (Long) -> Unit
) {
    when {
        isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        
        notes.isEmpty() -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_notes_yet),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.create_first_note_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notes) { note ->
                    NoteItem(
                        note = note,
                        onClick = { onNoteClick(note.id) },
                        onDeleteClick = { onDeleteNote(note.id) }
                    )
                }
            }
        }
    }

    error?.let {
        Text(
            text = it,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(16.dp)
        )
    }
}

