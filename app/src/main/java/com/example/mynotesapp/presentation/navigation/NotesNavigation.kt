package com.example.mynotesapp.presentation.navigation

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mynotesapp.R
import com.example.mynotesapp.presentation.screens.notedetail.NoteDetailEvent
import com.example.mynotesapp.presentation.screens.notedetail.NoteDetailScreen
import com.example.mynotesapp.presentation.screens.notedetail.NoteDetailViewModel
import com.example.mynotesapp.presentation.screens.notes.NotesScreen
import com.example.mynotesapp.presentation.theme.MyNotesAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesNavigation(
    startDestination: String = NotesRoutes.NotesList.route,
    navController: NavHostController = rememberNavController(),
) {
    val activity = LocalContext.current as Activity
    var currentScreen by remember { mutableStateOf(Any()) }
    var noteIdToDelete by remember { mutableStateOf<String?>(null) }

    MyNotesAppTheme {
        Scaffold(
            topBar = {
                when (currentScreen) {
                    NotesRoutes.NotesList.route -> {
                        TopAppBar(
                            title = { Text(stringResource(R.string.my_notes)) }
                        )
                    }
                    NotesRoutes.NoteDetail.route -> {
                        val noteId = remember {
                            navController.currentBackStackEntry?.arguments?.getString("noteId") ?: "new"
                        }
                        val isNewNote = noteId == "new"

                        TopAppBar(
                            title = {
                                Text(
                                    if (isNewNote)
                                        stringResource(R.string.new_note)
                                    else
                                        stringResource(R.string.edit_note)
                                )
                            },
                            navigationIcon = {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                                }
                            },
                            actions = {}
                        )
                    }
                }
            },
            floatingActionButton = {
                when (currentScreen) {
                    NotesRoutes.NotesList.route -> {
                        FloatingActionButton(
                            onClick = { navController.navigate(NotesRoutes.NoteDetail.createRoute("new")) }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_note))
                        }
                    }

                }
            }
        ) { paddingValues ->
            NavHost(
                modifier = Modifier.padding(paddingValues),
                navController = navController,
                startDestination = startDestination
            ) {
                composable(route = NotesRoutes.NotesList.route) {
                    currentScreen = NotesRoutes.NotesList.route
                    NotesScreen(navController = navController)
                }

                composable(route = NotesRoutes.NoteDetail.route) { backStackEntry ->
                    currentScreen = NotesRoutes.NoteDetail.route
                    val noteId = backStackEntry.arguments?.getString("noteId") ?: "new"
                    noteIdToDelete = noteId

                    NoteDetailScreen(
                        navController = navController,
                        noteId = noteId,
                    )
                }
            }
        }
    }

    BackHandler {
        when (navController.currentDestination?.route) {
            NotesRoutes.NotesList.route -> {
                activity.finish()
            }
            else -> {
                navController.navigateUp()
            }
        }
    }
}