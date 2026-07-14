package com.bibleaudio

data class Note(
    val id: Long = 0,
    val bookAbbrev: String,
    val bookName: String,
    val chapterNumber: Int,
    val verseNumber: Int = 0, // 0 = note sur tout le chapitre
    val title: String,
    val content: String,
    val category: NoteCategory = NoteCategory.REFLEXION,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun getReference(): String {
        return if (verseNumber > 0) {
            "$bookName $chapterNumber:$verseNumber"
        } else {
            "$bookName $chapterNumber"
        }
    }
}

enum class NoteCategory(val displayName: String, val emoji: String) {
    MYSTERE("Mystère", "🔍"),
    REFLEXION("Réflexion", "💭"),
    PRIERE("Prière", "🙏"),
    QUESTION("Question", "❓"),
    REVELATION("Révélation", "💡"),
    ENSEIGNEMENT("Enseignement", "📖"),
    AUTRE("Autre", "📝")
}
