package com.example.mynotesapp.presentation.components

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import com.example.mynotesapp.R

@Composable
fun PermissionHandler(
    permissions: List<String>,
    onPermissionResult: (Boolean) -> Unit,
) {
    val context = LocalContext.current

    fun allGranted(): Boolean =
        permissions.all { p ->
            ContextCompat.checkSelfPermission(context, p) == PermissionChecker.PERMISSION_GRANTED
        }

    var showRationaleDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            val granted = result.values.all { it }
            onPermissionResult(granted)
        }

    if (allGranted()) {
        LaunchedEffect(Unit) { onPermissionResult(true) }
        return
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false; onPermissionResult(false) },
            title = { Text(stringResource(R.string.permissions_required)) },
            text = { Text(stringResource(R.string.open_settings_description)) },
            confirmButton = {
                TextButton(onClick = {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    context.startActivity(intent)
                    showSettingsDialog = false
                }) { Text(stringResource(R.string.open_settings)) }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false; onPermissionResult(false) }) { Text(stringResource(R.string.cancel)) }
            }
        )
        return
    }

    if (showRationaleDialog) {
        AlertDialog(
            onDismissRequest = { showRationaleDialog = false; onPermissionResult(false) },
            title = { Text(stringResource(R.string.permissions_required)) },
            text = { Text(stringResource(R.string.permission_rationale)) },
            confirmButton = {
                TextButton(onClick = {
                    showRationaleDialog = false
                    launcher.launch(permissions.toTypedArray())
                }) { Text(stringResource(R.string.grant_permissions)) }
            },
            dismissButton = {
                TextButton(onClick = { showRationaleDialog = false; onPermissionResult(false) }) { Text(stringResource(R.string.cancel)) }
            }
        )
        return
    }

    AlertDialog(
        onDismissRequest = { onPermissionResult(false) },
        title = { Text(stringResource(R.string.permissions_required)) },
        text = { Text(stringResource(R.string.permission_rationale)) },
        confirmButton = {
            TextButton(onClick = {
                launcher.launch(permissions.toTypedArray())
            }) {
                Text(stringResource(R.string.grant_permissions))
            }
        },
        dismissButton = {
            TextButton(onClick = { onPermissionResult(false) }) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}


