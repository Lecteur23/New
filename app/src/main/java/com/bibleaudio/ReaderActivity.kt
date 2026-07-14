package com.bibleaudio

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import java.io.IOException

class ReaderActivity : AppCompatActivity() {

    private lateinit var bibleManager: BibleManager
    private lateinit var reference: BibleReference
    private lateinit var textContent: TextView
    private lateinit var btnPlayPause: ImageButton
    private lateinit var btnNext: ImageButton
    private lateinit var btnPrevious: ImageButton
    private lateinit var seekBar: SeekBar
    private lateinit var currentTime: TextView
    private lateinit var totalTime: TextView

    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var progressManager: ProgressManager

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
        setupAudioPlayer()
        setupControls()
    }

    private fun loadChapter() {
        val verses = reference.book.chapters[reference.chapterIndex]
        val text = verses.mapIndexed { index, verse ->
            "${index + 1}. $verse"
        }.joinToString("\n\n")
        textContent.text = text
    }

    private fun setupAudioPlayer() {
        val audioResId = getAudioResourceId()
        if (audioResId == 0) {
            btnPlayPause.isEnabled = false
            return
        }

        mediaPlayer = MediaPlayer.create(this, audioResId)
        mediaPlayer?.let { player ->
            seekBar.max = player.duration
            totalTime.text = formatTime(player.duration)

            player.setOnCompletionListener {
                isPlaying = false
                btnPlayPause.setImageResource(android.R.drawable.ic_media_play)
                handler.removeCallbacks(updateSeekBar)
            }
        }
    }

    private fun getAudioResourceId(): Int {
        val folder = reference.book.audioFolder
        val chapter = reference.chapterNumber
        val resourceName = "audio_${folder}_${chapter}"

        return try {
            val resId = resources.getIdentifier(resourceName, "raw", packageName)
            if (resId == 0) {
                android.util.Log.e("ReaderActivity", "Audio resource not found: $resourceName")
            }
            resId
        } catch (e: Exception) {
            android.util.Log.e("ReaderActivity", "Error loading audio: ${e.message}")
            0
        }
    }

    private fun setupControls() {
        btnPlayPause.setOnClickListener {
            if (isPlaying) {
                pauseAudio()
            } else {
                playAudio()
            }
        }

        btnNext.setOnClickListener {
            goToChapter(reference.chapterIndex + 1)
        }

        btnPrevious.setOnClickListener {
            goToChapter(reference.chapterIndex - 1)
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    mediaPlayer?.seekTo(progress)
                    currentTime.text = formatTime(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun playAudio() {
        mediaPlayer?.start()
        isPlaying = true
        btnPlayPause.setImageResource(android.R.drawable.ic_media_pause)
        handler.post(updateSeekBar)
        progressManager.saveProgress(reference.book.abbrev, reference.chapterIndex)
    }

    private fun pauseAudio() {
        mediaPlayer?.pause()
        isPlaying = false
        btnPlayPause.setImageResource(android.R.drawable.ic_media_play)
        handler.removeCallbacks(updateSeekBar)
    }

    private val updateSeekBar = object : Runnable {
        override fun run() {
            mediaPlayer?.let {
                seekBar.progress = it.currentPosition
                currentTime.text = formatTime(it.currentPosition)
                handler.postDelayed(this, 100)
            }
        }
    }

    private fun goToChapter(newChapterIndex: Int) {
        if (newChapterIndex < 0 || newChapterIndex >= reference.book.chapters.size) {
            return
        }

        releaseMediaPlayer()

        reference = BibleReference(reference.book, newChapterIndex)
        findViewById<MaterialToolbar>(R.id.toolbar).title =
            "${reference.book.name} - Chapitre ${reference.chapterNumber}"

        loadChapter()
        setupAudioPlayer()
    }

    private fun formatTime(milliseconds: Int): String {
        val seconds = (milliseconds / 1000) % 60
        val minutes = (milliseconds / 1000) / 60
        return String.format("%d:%02d", minutes, seconds)
    }

    private fun releaseMediaPlayer() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        isPlaying = false
        handler.removeCallbacks(updateSeekBar)
    }

    override fun onDestroy() {
        super.onDestroy()
        releaseMediaPlayer()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
