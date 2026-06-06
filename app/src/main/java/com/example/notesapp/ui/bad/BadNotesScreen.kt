package com.example.notesapp.ui.bad

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.notesapp.ui.theme.BadRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ========================================================================
 *  BAD VERSION
 *
 *  Ovaj file je NAMJERNO loš. Sve je nabacano u jedan composable:
 *    - State živi u `remember { }` direktno u UI sloju
 *    - "Baza podataka" je hardkodirana lista unutar composable funkcije
 *    - Async pozivi se rade direktno iz UI-a preko LaunchedEffect/rememberCoroutineScope
 *    - Nema ViewModela, nema Repository-a, nema slojeva
 *    - Nema separacije UI / business logike
 *
 *  Demo BUGOVI koje pokažemo uživo na prezentaciji:
 *    1) Rotiraj ekran → SVE bilješke se izgube (state je u remember).
 *    2) Otvoriš dialog, napišeš naslov, rotiraš → izgubljeno.
 *    3) Ne može se napisati unit test - sve ovisi o Compose runtime-u.
 *    4) Ne može se reuse - logika je zalijepljena za UI.
 *
 *  Ovo je "God Composable" anti-pattern.
 * ========================================================================
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadNotesScreen(
    onBack: () -> Unit
) {
    // 🚨 ANTI-PATTERN #1: State živi u UI sloju.
    // remember preživi rekompoziciju, ali NE preživi rotaciju ekrana.
    // Konfiguracijska promjena (rotation) = Activity se kreira ispočetka = sve se gubi.
    val notes = remember {
        mutableStateListOf(
            BadNote(1, "Dobrodošli (BAD verzija)", "Pokušaj rotirati ekran - sve će se izgubiti!", true),
            BadNote(2, "Kupovina", "Mlijeko, kruh, jaja."),
            BadNote(3, "TODO", "Ovaj kod je namjerno loš za potrebe demo prezentacije.")
        )
    }

    // 🚨 ANTI-PATTERN #2: UI state izmiješan sa svim ostalim.
    var isLoading by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var draftTitle by remember { mutableStateOf("") }
    var draftContent by remember { mutableStateOf("") }
    var nextId by remember { mutableStateOf(4L) }

    // 🚨 ANTI-PATTERN #3: Coroutine scope vezan za UI.
    // Ako korisnik napusti ekran usred async rada - posao se cancela
    // i možda izgubi podatke. Trebao bi biti viewModelScope.
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notes (BAD - sve u UI)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Nazad")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BadRed,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = BadRed
            ) {
                Icon(Icons.Default.Add, contentDescription = "Dodaj")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = notes, key = { it.id }) { note ->
                        BadNoteCard(
                            note = note,
                            // 🚨 ANTI-PATTERN #4: Poslovna logika živi u lambda u UI-u.
                            // Ne može se testirati bez UI-a, ne može se reusati.
                            onToggleFavorite = {
                                val idx = notes.indexOfFirst { it.id == note.id }
                                if (idx >= 0) notes[idx] = notes[idx].copy(isFavorite = !notes[idx].isFavorite)
                            },
                            onDelete = {
                                notes.removeAll { it.id == note.id }
                            }
                        )
                    }
                }
            }
        }

        if (showDialog) {
            Dialog(onDismissRequest = { showDialog = false }) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Nova bilješka", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = draftTitle,
                            onValueChange = { draftTitle = it },
                            label = { Text("Naslov") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = draftContent,
                            onValueChange = { draftContent = it },
                            label = { Text("Sadržaj") },
                            modifier = Modifier.fillMaxWidth().height(120.dp)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showDialog = false }) { Text("Odustani") }
                            Spacer(modifier = Modifier.size(8.dp))
                            Button(
                                enabled = draftTitle.isNotBlank(),
                                onClick = {
                                    // 🚨 ANTI-PATTERN #5: Async rad direktno iz composable scope-a.
                                    // Ako korisnik napusti ekran prije završetka - rad se cancela.
                                    scope.launch {
                                        isLoading = true
                                        delay(400) // simulacija network call-a
                                        notes.add(
                                            BadNote(
                                                id = nextId++,
                                                title = draftTitle.trim(),
                                                content = draftContent.trim()
                                            )
                                        )
                                        draftTitle = ""
                                        draftContent = ""
                                        showDialog = false
                                        isLoading = false
                                    }
                                }
                            ) { Text("Dodaj") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BadNoteCard(
    note: BadNote,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (note.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (note.isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Obriši")
            }
        }
    }
}

/**
 * 🚨 ANTI-PATTERN #6: data model definiran usred UI fajla.
 * Trebao bi biti u data sloju, dijeljen kroz aplikaciju.
 */
data class BadNote(
    val id: Long,
    val title: String,
    val content: String,
    val isFavorite: Boolean = false
)
