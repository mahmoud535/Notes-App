package com.example.mynotesapp.presentation.screens.notedetail

import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.mynotesapp.R
import com.example.mynotesapp.presentation.components.ImagePickerDialog
import com.example.mynotesapp.presentation.components.PermissionHandler
import com.example.mynotesapp.presentation.theme.MyNotesAppTheme
import com.example.mynotesapp.presentation.util.ImagePickerManager

@Preview(showBackground = true)
@Composable
fun NoteDetailViewNewNotePreview() {
    MyNotesAppTheme {
        NoteDetailView(
            state = NoteDetailState(
                title = "New Note",
                content = "This is a new note being created.",
                isNewNote = true,
                isLoading = false
            ),
            onEvent = {},
            imagePickerManager = null,
            showImagePicker = false,
            showPermissionDialog = false,
            showDeleteButton= true,
            onImagePickerDismiss = {},
            onPermissionDialogDismiss = {},
            onCameraClick = {},
            onGalleryClick = {},
            onPermissionResult = {},
            requiredPermissions = emptyList()
        )
    }
}


@Composable
fun NoteDetailView(
    state: NoteDetailState,
    onEvent: (NoteDetailEvent) -> Unit,
    imagePickerManager: ImagePickerManager?,
    showImagePicker: Boolean,
    showPermissionDialog: Boolean,
    showDeleteButton: Boolean = false,
    onImagePickerDismiss: () -> Unit,
    onPermissionDialogDismiss: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onPermissionResult: (Boolean) -> Unit,
    requiredPermissions: List<String>,
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Title field
            OutlinedTextField(
                value = state.title,
                onValueChange = { onEvent(NoteDetailEvent.TitleChanged(it)) },
                label = { Text(stringResource(R.string.title_optional)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Content field
            OutlinedTextField(
                value = state.content,
                onValueChange = { onEvent(NoteDetailEvent.ContentChanged(it)) },
                label = { Text(stringResource(R.string.content)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                maxLines = 10
            )

            // Image section
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.image_attachment),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (state.imageUri != null) {
                        // Show current image
                        val imageFile =
                            imagePickerManager?.imageManager?.getImageFile(state.imageUri!!)
                        if (imageFile != null) {
                            AsyncImage(
                                model = imageFile,
                                contentDescription = stringResource(R.string.note_image),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            // Image file not found
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(stringResource(R.string.image_not_found))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onPermissionDialogDismiss() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.change_image))
                            }

                            OutlinedButton(
                                onClick = { onEvent(NoteDetailEvent.ImageUriChanged(null)) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.remove))
                            }
                        }
                    } else {
                        // Show add image button
                        OutlinedButton(
                            onClick = { onPermissionDialogDismiss() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.attach_image))
                        }
                    }
                }
            }

            // Last modified timestamp (for existing notes)
            if (!state.isNewNote && state.updatedAt != null) {
                Text(
                    text = stringResource(R.string.last_modified, state.updatedAt ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        FloatingActionButton(
            onClick = {
                if (!state.isLoading) {
                    onEvent(NoteDetailEvent.SaveNote)
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Icon(
                    Icons.Default.Check,
                    contentDescription = stringResource(R.string.save_note)
                )
            }
        }

        if (showDeleteButton && !state.isNewNote) {
            FloatingActionButton(
                onClick = {
                    if (!state.isLoading) {
                        onEvent(NoteDetailEvent.DeleteNote)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                containerColor = MaterialTheme.colorScheme.error
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onError
                    )
                } else {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(R.string.delete_note)
                    )
                }
            }
        }
    }

    // Permission handler for image picker
    if (showPermissionDialog) {
        PermissionHandler(
            permissions = requiredPermissions,
            onPermissionResult = onPermissionResult
        )
    }

    // Image picker dialog
    if (showImagePicker) {
        ImagePickerDialog(
            onDismiss = onImagePickerDismiss,
            onCameraClick = onCameraClick,
            onGalleryClick = onGalleryClick
        )
    }
}