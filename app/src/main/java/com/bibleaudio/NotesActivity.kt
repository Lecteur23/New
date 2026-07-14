package com.bibleaudio

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.tabs.TabLayout

class NotesActivity : AppCompatActivity() {

    private lateinit var notesDb: NotesDatabase
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var tabLayout: TabLayout
    private var currentFilter: NoteCategory? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notes)

        notesDb = NotesDatabase(this)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = "Mes Notes"
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        recyclerView = findViewById(R.id.recyclerView)
        emptyView = findViewById(R.id.emptyView)
        tabLayout = findViewById(R.id.tabLayout)

        recyclerView.layoutManager = LinearLayoutManager(this)

        setupTabs()
        loadNotes()
    }

    private fun setupTabs() {
        tabLayout.addTab(tabLayout.newTab().setText("Toutes"))
        NoteCategory.values().forEach { category ->
            tabLayout.addTab(tabLayout.newTab().setText("${category.emoji} ${category.displayName}"))
        }

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        currentFilter = null
                        loadNotes()
                    }
                    else -> {
                        currentFilter = NoteCategory.values()[tab.position!! - 1]
                        loadNotes()
                    }
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun loadNotes() {
        val notes = if (currentFilter != null) {
            notesDb.getNotesByCategory(currentFilter!!)
        } else {
            notesDb.getAllNotes()
        }

        if (notes.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyView.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE

            val adapter = NotesAdapter(notes) { note ->
                // Ouvrir le chapitre correspondant
                val intent = Intent(this, ReaderActivityWithService::class.java)
                intent.putExtra("BOOK_ABBREV", note.bookAbbrev)
                intent.putExtra("CHAPTER_INDEX", note.chapterNumber - 1)
                startActivity(intent)
            }
            recyclerView.adapter = adapter
        }
    }

    override fun onResume() {
        super.onResume()
        loadNotes()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
