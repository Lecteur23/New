package com.bibleaudio

import android.content.Context
import android.content.SharedPreferences

class ProgressManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("BibleProgress", Context.MODE_PRIVATE)

    fun saveProgress(bookAbbrev: String, chapterIndex: Int) {
        prefs.edit()
            .putString("last_book", bookAbbrev)
            .putInt("last_chapter", chapterIndex)
            .apply()
    }

    fun getLastBook(): String? {
        return prefs.getString("last_book", null)
    }

    fun getLastChapter(): Int {
        return prefs.getInt("last_chapter", 0)
    }

    fun hasProgress(): Boolean {
        return getLastBook() != null
    }
}
