package com.example.mynotesapp.presentation.screens.notedetail

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mynotesapp.domain.model.Note
import com.example.mynotesapp.domain.usecase.DeleteNoteUseCase
import com.example.mynotesapp.domain.usecase.GetNoteByIdUseCase
import com.example.mynotesapp.domain.usecase.SaveNoteUseCase
import com.example.mynotesapp.presentation.util.ImagePickerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteDetailViewModel @Inject constructor(
    private val getNoteByIdUseCase: GetNoteByIdUseCase,
    private val saveNoteUseCase: SaveNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(NoteDetailState())
    val state = _state.asStateFlow()
    
    private var originalCreatedAt: java.util.Date? = null

    val imagePickerManager = ImagePickerManager(context) { imageUri ->
        onEvent(NoteDetailEvent.ImageUriChanged(imageUri))
    }

    val requiredPermissions = listOf(
        android.Manifest.permission.CAMERA,
        android.Manifest.permission.READ_EXTERNAL_STORAGE
    )

    fun onEvent(event: NoteDetailEvent) {
        when (event) {
            is NoteDetailEvent.LoadNote -> {
                loadNote(event.noteId)
            }
            is NoteDetailEvent.TitleChanged -> {
                _state.value = _state.value.copy(title = event.title)
            }
            is NoteDetailEvent.ContentChanged -> {
                _state.value = _state.value.copy(content = event.content)
            }
            is NoteDetailEvent.ImageUriChanged -> {
                _state.value = _state.value.copy(imageUri = event.imageUri)
            }
            is NoteDetailEvent.SaveNote -> {
                saveNote()
            }
            is NoteDetailEvent.DeleteNote -> {
                deleteNote()
            }
            is NoteDetailEvent.ClearError -> {
                _state.value = _state.value.copy(error = null)
            }
        }
    }

    private fun loadNote(noteId: String) {
        if (noteId == "new") {
            _state.value = NoteDetailState(isNewNote = true)
            return
        }

        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isLoading = true)
                val note = getNoteByIdUseCase(noteId.toLong())
                if (note != null) {
                    originalCreatedAt = note.createdAt
                    _state.value = _state.value.copy(
                        noteId = note.id,
                        title = note.title,
                        content = note.content,
                        imageUri = note.imageUri,
                        isNewNote = false,
                        isLoading = false,
                        updatedAt = formatDate(note.updatedAt)
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load note"
                )
            }
        }
    }

    private fun saveNote() {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isLoading = true)
                val currentState = _state.value
                val note = Note(
                    id = if (currentState.isNewNote) 0L else currentState.noteId,
                    title = currentState.title,
                    content = currentState.content,
                    imageUri = currentState.imageUri,
                    createdAt = if (currentState.isNewNote) java.util.Date() else originalCreatedAt ?: java.util.Date(),
                    updatedAt = java.util.Date()
                )
                saveNoteUseCase(note)
                _state.value = _state.value.copy(isLoading = false, isSaved = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to save note"
                )
            }
        }
    }

    private fun deleteNote() {
        viewModelScope.launch {
            try {
                _state.value.noteId.let { noteId ->
                    if (noteId > 0) {
                        _state.value = _state.value.copy(isLoading = true)
                        deleteNoteUseCase(noteId)
                        _state.value = _state.value.copy(isLoading = false, isDeleted = true)
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to delete note"
                )
            }
        }
    }

    private fun formatDate(date: java.util.Date): String {
        val formatter = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault())
        return formatter.format(date)
    }
}
