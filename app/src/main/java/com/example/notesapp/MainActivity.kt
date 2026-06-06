package com.example.notesapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.notesapp.navigation.NotesNavGraph
import com.example.notesapp.ui.theme.NotesAppTheme

/**
 * Jedina Activity u aplikaciji - "single activity architecture".
 *
 * Jetpack Navigation Compose nas oslobađa višestrukih Activity-a;
 * sva navigacija ide kroz NavHost unutar ovog jednog setContent bloka.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NotesAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NotesNavGraph()
                }
            }
        }
    }
}
