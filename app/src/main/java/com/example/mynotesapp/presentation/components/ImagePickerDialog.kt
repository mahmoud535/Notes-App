package com.example.mynotesapp.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.LocalContentAlpha
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mynotesapp.R
import com.example.mynotesapp.presentation.theme.MyNotesAppTheme

@Preview(showBackground = true)
@Composable
fun ImagePickerDialogPreview() {
    MyNotesAppTheme {
        ImagePickerDialog(
            onDismiss = {},
            onCameraClick = {},
            onGalleryClick = {}
        )
    }
}


@Composable
fun ImagePickerDialog(
    onDismiss: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Select Image Source")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Choose how you want to add an image to your note:")
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCameraClick
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.camera),
                        contentDescription = "Camera",
                        modifier = Modifier.size(20.dp),
                        tint = LocalContentColor.current.copy(alpha = LocalContentAlpha.current)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Camera")
                }
                
                Button(
                    onClick = onGalleryClick
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.gallery),
                        contentDescription = "Gallery",
                        modifier = Modifier
                            .size(20.dp)
                            .align(Alignment.CenterVertically),
                        tint = LocalContentColor.current.copy(alpha = LocalContentAlpha.current)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Gallery")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

