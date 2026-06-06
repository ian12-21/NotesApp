package com.example.notesapp

import android.app.Application
import com.example.notesapp.data.FakeNotesDataSource
import com.example.notesapp.data.NotesRepository
import com.example.notesapp.data.NotesRepositoryImpl

/**
 * Application klasa - postoji jedna instanca tijekom cijelog života aplikacije.
 *
 * Ovdje ručno kreiramo dependencies (data source, repository).
 * U pravoj aplikaciji koristio bi se Hilt ili Koin za Dependency Injection,
 * ali za demo držimo stvari jednostavnima i bez "magije" anotacija.
 *
 * Ovo je tzv. "Service Locator" pattern - dependencies su dostupne
 * preko aplikacijske instance: (context.applicationContext as NotesApplication).repository
 */
class NotesApplication : Application() {

    // lazy = inicijaliziraj tek kad se prvi put dohvati
    val notesRepository: NotesRepository by lazy {
        NotesRepositoryImpl(FakeNotesDataSource())
    }
}
