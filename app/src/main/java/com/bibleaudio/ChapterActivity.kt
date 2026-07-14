package com.bibleaudio

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

class ChapterActivity : AppCompatActivity() {

    private lateinit var bibleManager: BibleManager
    private lateinit var book: Book

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chapter)

        val bookAbbrev = intent.getStringExtra("BOOK_ABBREV") ?: return

        bibleManager = BibleManager(this)
        bibleManager.loadBible()

        book = bibleManager.getBook(bookAbbrev) ?: return

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = book.name
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = GridLayoutManager(this, 3)

        val adapter = ChapterAdapter(book.chapters.size) { chapterIndex ->
            // Utilise ReaderActivityWithService pour lecture en arrière-plan
            val intent = Intent(this, ReaderActivityWithService::class.java)
            intent.putExtra("BOOK_ABBREV", book.abbrev)
            intent.putExtra("CHAPTER_INDEX", chapterIndex)
            startActivity(intent)
        }
        recyclerView.adapter = adapter
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
