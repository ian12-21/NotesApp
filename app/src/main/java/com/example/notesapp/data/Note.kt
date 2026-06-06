package com.example.notesapp.data

/**
 * Domain model - reprezentacija jedne bilješke u aplikaciji.
 *
 * data class automatski daje equals(), hashCode(), toString() i copy().
 * Immutable (sva polja su val) - svaka promjena stvara novi objekt preko copy().
 * To je važno jer StateFlow detektira promjenu po equality, ne po referenci.
 */
data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
