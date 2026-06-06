# Notes App — MVVM Demo

Demo aplikacija za prezentaciju **Modern Android App Architecture (MVVM, ViewModel)**.

Pokazuje **istu funkcionalnost na dva načina**:
- ❌ **BAD verzija** — sva logika u jednom Composable, bez slojeva. Rotacija ekrana = svi podaci se gube.
- ✅ **GOOD verzija (MVVM)** — UI → ViewModel → Repository → DataSource. State preživljava rotaciju i process death.

## Pokretanje

1. Otvori projekt u **Android Studio Hedgehog (2023.1.1)** ili novijem
2. Pričekaj da Gradle sync završi (prvi put potrajat će par minuta — skida sve dependencies)
3. Pokreni na emulatoru ili pravom uređaju (minSdk = 24, target = 34)
4. Na početnom ekranu odaberi BAD ili GOOD verziju

## Što pogledati u kodu

```
app/src/main/java/com/example/notesapp/
├── data/                          ← Data sloj (zajednički za GOOD)
│   ├── Note.kt                    – domain model
│   ├── FakeNotesDataSource.kt     – "baza" u memoriji
│   └── NotesRepository.kt         – apstrakcija nad data sourceom
│
├── ui/
│   ├── bad/
│   │   └── BadNotesScreen.kt      ← 🚨 ANTI-PATTERN showcase
│   │
│   ├── good/                      ← ✅ MVVM po Google preporukama
│   │   ├── list/
│   │   │   ├── NotesListScreen.kt        – samo UI (stateless)
│   │   │   ├── NotesListViewModel.kt     – state + logika
│   │   │   └── NotesListUiState.kt       – immutable snapshot stanja
│   │   └── detail/
│   │       ├── NoteDetailScreen.kt
│   │       ├── NoteDetailViewModel.kt    – koristi SavedStateHandle
│   │       └── NoteDetailUiState.kt
│   │
│   ├── home/HomeScreen.kt         – početni ekran s 2 gumba
│   └── theme/                     – Material 3 theme
│
├── navigation/NotesNavGraph.kt    – Jetpack Navigation Compose
├── NotesApplication.kt            – manualni DI (umjesto Hilta)
└── MainActivity.kt                – jedina Activity (single-activity arch)

app/src/test/java/com/example/notesapp/
└── NotesListViewModelTest.kt      – unit testovi (rade na JVM-u, bez emulatora!)
```

## Demo flow za prezentaciju

### Demo 1 — "The Problem" (~3 min)
1. Otvori BAD verziju
2. Dodaj novu bilješku
3. **Rotiraj ekran** → sve bilješke nestanu, vraćaju se na demo data
4. Pokušaj otvoriti dialog, napisati naslov, rotiraj → izgubljeno

### Demo 2 — "The Solution" (~5-7 min)
1. Otvori GOOD verziju
2. Dodaj bilješku, rotiraj → state ostaje
3. Otvori detalje, mijenjaj naslov, rotiraj → izmjene ostaju
4. Prošetaj kroz kod u IDE-u: `NotesListScreen` → `NotesListViewModel` → `NotesRepository` → `FakeNotesDataSource`

### Demo 3 — "Testability" (~2-3 min)
1. Otvori `NotesListViewModelTest.kt`
2. Pokreni testove — sve prolazi za milisekunde, bez emulatora
3. Argument: pokušaj testirati `BadNotesScreen` ovako — ne ide

## Tech stack

- **Kotlin 2.0** + **Jetpack Compose** (Material 3)
- **ViewModel** + **StateFlow**
- **Navigation Compose**
- **Coroutines** (`viewModelScope`)
- **JUnit 4** + **kotlinx-coroutines-test** za unit testove

> **Bez Hilta** — namjerno. Dependencies se kreiraju ručno u `NotesApplication`
> da bi se izbjegao "magični" sloj DI anotacija i fokus ostao na arhitekturi.
> U pravoj aplikaciji koristio bi se Hilt (`@HiltViewModel`, `@Inject`).
