package com.bibleaudio

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class ReaderActivityWithService : AppCompatActivity(), AudioService.AudioServiceListener {

    private lateinit var bibleManager: BibleManager
    private lateinit var reference: BibleReference
    private lateinit var textContent: TextView
    private lateinit var btnPlayPause: ImageButton
    private lateinit var btnNext: ImageButton
    private lateinit var btnPrevious: ImageButton
    private lateinit var seekBar: SeekBar
    private lateinit var currentTime: TextView
    private lateinit var totalTime: TextView

    private var audioService: AudioService? = null
    private var serviceBound = false
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var progressManager: ProgressManager

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val audioBinder = binder as AudioService.AudioBinder
            audioService = audioBinder.getService()
            audioService?.setListener(this@ReaderActivityWithService)
            serviceBound = true

            // Si le service jouait déjà quelque chose, sync l'UI
            audioService?.getCurrentReference()?.let { ref ->
                if (ref.book.abbrev == reference.book.abbrev &&
                    ref.chapterIndex == reference.chapterIndex) {
                    updateUIState()
                }
            } ?: run {
                // Sinon charger le chapitre actuel
                audioService?.loadAudio(reference)
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            audioService = null
            serviceBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reader)

        val bookAbbrev = intent.getStringExtra("BOOK_ABBREV") ?: return
        val chapterIndex = intent.getIntExtra("CHAPTER_INDEX", 0)

        bibleManager = BibleManager(this)
        bibleManager.loadBible()
        progressManager = ProgressManager(this)

        val book = bibleManager.getBook(bookAbbrev) ?: return
        reference = BibleReference(book, chapterIndex)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = "${book.name} - Chapitre ${reference.chapterNumber}"
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        textContent = findViewById(R.id.textContent)
        btnPlayPause = findViewById(R.id.btnPlayPause)
        btnNext = findViewById(R.id.btnNext)
        btnPrevious = findViewById(R.id.btnPrevious)
        seekBar = findViewById(R.id.seekBar)
        currentTime = findViewById(R.id.currentTime)
        totalTime = findViewById(R.id.totalTime)

        loadChapter()
        setupControls()
        setupNotesButton()

        // Bind au service
        Intent(this, AudioService::class.java).also { intent ->
            bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }
    }

    private fun setupNotesButton() {
        val fabAddNote = findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAddNote)
        fabAddNote.setOnClickListener {
            AddNoteHelper.showAddNoteDialog(this, reference) {
                // Note sauvegardée
            }
        }
    }

    private fun loadChapter() {
        val verses = reference.book.chapters[reference.chapterIndex]
        val text = verses.mapIndexed { index, verse ->
            "${index + 1}. $verse"
        }.joinToString("\n\n")
        textContent.text = text
    }

    private fun setupControls() {
        btnPlayPause.setOnClickListener {
            audioService?.let { service ->
                if (service.isPlayingAudio()) {
                    service.pause()
                } else {
                    service.play()
                    progressManager.saveProgress(reference.book.abbrev, reference.chapterIndex)
                }
            }
        }

        btnNext.setOnClickListener {
            audioService?.next()
        }

        btnPrevious.setOnClickListener {
            audioService?.previous()
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    audioService?.seekTo(progress)
                    currentTime.text = formatTime(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        handler.post(updateSeekBar)
    }

    private val updateSeekBar = object : Runnable {
        override fun run() {
            audioService?.let { service ->
                val position = service.getCurrentPosition()
                val duration = service.getDuration()

                if (duration > 0) {
                    seekBar.max = duration
                    seekBar.progress = position
                    currentTime.text = formatTime(position)
                    totalTime.text = formatTime(duration)
                }
            }
            handler.postDelayed(this, 100)
        }
    }

    private fun updateUIState() {
        audioService?.let { service ->
            val isPlaying = service.isPlayingAudio()
            btnPlayPause.setImageResource(
                if (isPlaying) android.R.drawable.ic_media_pause
                else android.R.drawable.ic_media_play
            )

            val duration = service.getDuration()
            if (duration > 0) {
                seekBar.max = duration
                totalTime.text = formatTime(duration)
            }
        }
    }

    private fun goToChapter(newReference: BibleReference) {
        reference = newReference
        findViewById<MaterialToolbar>(R.id.toolbar).title =
            "${reference.book.name} - Chapitre ${reference.chapterNumber}"
        loadChapter()
    }

    private fun formatTime(milliseconds: Int): String {
        val seconds = (milliseconds / 1000) % 60
        val minutes = (milliseconds / 1000) / 60
        return String.format("%d:%02d", minutes, seconds)
    }

    // AudioServiceListener callbacks
    override fun onPlaybackStateChanged(isPlaying: Boolean) {
        btnPlayPause.setImageResource(
            if (isPlaying) android.R.drawable.ic_media_pause
            else android.R.drawable.ic_media_play
        )
    }

    override fun onProgressUpdate(position: Int, duration: Int) {
        // Géré par updateSeekBar
    }

    override fun onChapterChanged(reference: BibleReference) {
        this.reference = reference
        goToChapter(reference)
    }

    override fun onCompletion() {
        // Audio terminé, on pourrait passer au chapitre suivant automatiquement
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateSeekBar)
        if (serviceBound) {
            audioService?.setListener(null)
            unbindService(serviceConnection)
            serviceBound = false
        }
        // Note: on ne stop PAS le service ici, pour qu'il continue en arrière-plan
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
