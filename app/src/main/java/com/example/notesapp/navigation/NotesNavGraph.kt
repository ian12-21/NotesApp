package com.example.notesapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.notesapp.ui.bad.BadNotesScreen
import com.example.notesapp.ui.good.detail.NoteDetailScreen
import com.example.notesapp.ui.good.list.NotesListScreen
import com.example.notesapp.ui.home.HomeScreen

/**
 * Navigation graf - centralno mjesto definicije svih ekrana i ruta.
 *
 * Koristimo Jetpack Navigation Compose.
 * U pravoj aplikaciji bi rute bile sealed class / type-safe (Compose 1.7+).
 * Za demo držimo string rute jer su čitljivije i jednostavnije za objasniti.
 */
object Routes {
    const val HOME = "home"
    const val BAD_NOTES = "bad_notes"
    const val GOOD_NOTES_LIST = "good_notes_list"
    const val GOOD_NOTES_DETAIL = "good_notes_detail/{noteId}"
    fun goodNotesDetail(noteId: Long) = "good_notes_detail/$noteId"
}

@Composable
fun NotesNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                onOpenBad = { navController.navigate(Routes.BAD_NOTES) },
                onOpenGood = { navController.navigate(Routes.GOOD_NOTES_LIST) }
            )
        }

        composable(Routes.BAD_NOTES) {
            BadNotesScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.GOOD_NOTES_LIST) {
            NotesListScreen(
                onNoteClick = { id -> navController.navigate(Routes.goodNotesDetail(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.GOOD_NOTES_DETAIL,
            arguments = listOf(navArgument("noteId") { type = NavType.LongType })
        ) {
            // ViewModel automatski dobije noteId kroz SavedStateHandle.
            // To je magija Navigation Compose-a: argumenti iz rute postaju
            // dostupni kao keys u SavedStateHandle ViewModela.
            NoteDetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
