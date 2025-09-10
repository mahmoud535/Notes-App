package com.example.mynotesapp.presentation.screens.notedetail

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun NoteDetailScreen(
    navController: NavHostController,
    noteId: String,
    viewModel: NoteDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    
    var showImagePicker by remember { mutableStateOf(false) }
    var showPermissionDialog by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            viewModel.imagePickerManager.tempImageFile?.let { file ->
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val savedPath = viewModel.imagePickerManager.imageManager.saveImageFromUri(android.net.Uri.fromFile(file))
                        viewModel.imagePickerManager.onImageSelected(savedPath)
                        viewModel.imagePickerManager.cleanupTempFile()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        viewModel.imagePickerManager.onImageSelected(null)
                    }
                }
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { selectedUri ->
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val savedPath = viewModel.imagePickerManager.imageManager.saveImageFromUri(selectedUri)
                    viewModel.imagePickerManager.onImageSelected(savedPath)
                } catch (e: Exception) {
                    e.printStackTrace()
                    viewModel.imagePickerManager.onImageSelected(null)
                }
            }
        }
    }

    LaunchedEffect(noteId) {
        viewModel.onEvent(NoteDetailEvent.LoadNote(noteId))
    }

    LaunchedEffect(state.isSaved, state.isDeleted) {
        if (state.isSaved || state.isDeleted) {
            navController.popBackStack()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.imagePickerManager.cleanupTempFile()
        }
    }

    NoteDetailView(
        state = state,
        onEvent = { event ->
            when (event) {
                is NoteDetailEvent.SaveNote -> {
                    viewModel.onEvent(event)
                }
                is NoteDetailEvent.DeleteNote -> {
                    viewModel.onEvent(event)
                }
                is NoteDetailEvent.TitleChanged -> {
                    viewModel.onEvent(event)
                }
                is NoteDetailEvent.ContentChanged -> {
                    viewModel.onEvent(event)
                }
                is NoteDetailEvent.ImageUriChanged -> {
                    viewModel.onEvent(event)
                }
                is NoteDetailEvent.ClearError -> {
                    viewModel.onEvent(event)
                }
                else -> {}
            }
        },
        imagePickerManager = viewModel.imagePickerManager,
        showImagePicker = showImagePicker,
        showPermissionDialog = showPermissionDialog,
        onImagePickerDismiss = { showImagePicker = false },
        onPermissionDialogDismiss = { showPermissionDialog = true },
        onCameraClick = {
            showImagePicker = false
            showPermissionDialog = false
            val tempUri = viewModel.imagePickerManager.createTempImageFile()
            tempUri?.let { uri ->
                cameraLauncher.launch(uri)
            }
        },
        onGalleryClick = {
            showImagePicker = false
            showPermissionDialog = false
            galleryLauncher.launch("image/*")
        },
        onPermissionResult = { granted ->
            if (granted) {
                showImagePicker = true
                showPermissionDialog = false
            } else {
                showPermissionDialog = false
            }
        },
        requiredPermissions = viewModel.requiredPermissions,
        showDeleteButton = noteId != "new"
    )
}
