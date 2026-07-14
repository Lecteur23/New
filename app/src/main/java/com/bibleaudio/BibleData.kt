package com.bibleaudio

data class Book(
    val abbrev: String,
    val name: String,
    val chapters: List<List<String>>,
    val testament: Testament,
    val bookNumber: Int,
    val audioFolder: String
)

enum class Testament {
    OLD, NEW
}

data class BibleReference(
    val book: Book,
    val chapterIndex: Int,
    val verseIndex: Int = 0
) {
    val chapterNumber: Int get() = chapterIndex + 1
    val verseNumber: Int get() = verseIndex + 1

    fun getVerseText(): String {
        return if (chapterIndex < book.chapters.size && verseIndex < book.chapters[chapterIndex].size) {
            book.chapters[chapterIndex][verseIndex]
        } else ""
    }

    fun getChapterText(): String {
        return if (chapterIndex < book.chapters.size) {
            book.chapters[chapterIndex].joinToString("\n\n") { verse ->
                "${verseIndex + 1}. $verse"
            }
        } else ""
    }

    fun getAudioPath(): String {
        return "${book.audioFolder}/${chapterNumber}.mp3"
    }
}
