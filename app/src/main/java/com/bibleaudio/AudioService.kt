package com.bibleaudio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

class AudioService : Service() {

    companion object {
        const val CHANNEL_ID = "BibleAudioChannel"
        const val ACTION_PLAY = "com.bibleaudio.PLAY"
        const val ACTION_PAUSE = "com.bibleaudio.PAUSE"
        const val ACTION_NEXT = "com.bibleaudio.NEXT"
        const val ACTION_PREVIOUS = "com.bibleaudio.PREVIOUS"
        const val ACTION_STOP = "com.bibleaudio.STOP"
    }

    private var mediaPlayer: MediaPlayer? = null
    private var currentReference: BibleReference? = null
    private var isPlaying = false
    private val binder = AudioBinder()
    private var listener: AudioServiceListener? = null

    interface AudioServiceListener {
        fun onPlaybackStateChanged(isPlaying: Boolean)
        fun onProgressUpdate(position: Int, duration: Int)
        fun onChapterChanged(reference: BibleReference)
        fun onCompletion()
    }

    inner class AudioBinder : Binder() {
        fun getService(): AudioService = this@AudioService
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY -> play()
            ACTION_PAUSE -> pause()
            ACTION_NEXT -> next()
            ACTION_PREVIOUS -> previous()
            ACTION_STOP -> stop()
        }
        return START_STICKY
    }

    fun setListener(listener: AudioServiceListener?) {
        this.listener = listener
    }

    fun loadAudio(reference: BibleReference) {
        currentReference = reference

        mediaPlayer?.release()

        val audioResId = getAudioResourceId(reference)
        if (audioResId != 0) {
            mediaPlayer = MediaPlayer.create(this, audioResId)
            mediaPlayer?.setOnCompletionListener {
                isPlaying = false
                listener?.onCompletion()
                updateNotification()
            }
        }
    }

    fun play() {
        mediaPlayer?.start()
        isPlaying = true
        startForeground(1, createNotification())
        listener?.onPlaybackStateChanged(true)
    }

    fun pause() {
        mediaPlayer?.pause()
        isPlaying = false
        updateNotification()
        listener?.onPlaybackStateChanged(false)
    }

    fun stop() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        isPlaying = false
        stopForeground(true)
        stopSelf()
    }

    fun next() {
        currentReference?.let { ref ->
            val newIndex = ref.chapterIndex + 1
            if (newIndex < ref.book.chapters.size) {
                val newRef = BibleReference(ref.book, newIndex)
                loadAudio(newRef)
                play()
                listener?.onChapterChanged(newRef)
            }
        }
    }

    fun previous() {
        currentReference?.let { ref ->
            val newIndex = ref.chapterIndex - 1
            if (newIndex >= 0) {
                val newRef = BibleReference(ref.book, newIndex)
                loadAudio(newRef)
                play()
                listener?.onChapterChanged(newRef)
            }
        }
    }

    fun seekTo(position: Int) {
        mediaPlayer?.seekTo(position)
    }

    fun getCurrentPosition(): Int = mediaPlayer?.currentPosition ?: 0

    fun getDuration(): Int = mediaPlayer?.duration ?: 0

    fun isPlayingAudio(): Boolean = isPlaying

    fun getCurrentReference(): BibleReference? = currentReference

    private fun getAudioResourceId(reference: BibleReference): Int {
        val folder = reference.book.audioFolder
        val chapter = reference.chapterNumber
        val resourceName = "audio_${folder}_${chapter}"
        return resources.getIdentifier(resourceName, "raw", packageName)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Lecture Audio Bible",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Contrôles de lecture audio"
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val title = currentReference?.let {
            "${it.book.name} - Chapitre ${it.chapterNumber}"
        } ?: "Bible Audio"

        val intent = Intent(this, ReaderActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            currentReference?.let { ref ->
                putExtra("BOOK_ABBREV", ref.book.abbrev)
                putExtra("CHAPTER_INDEX", ref.chapterIndex)
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val playPauseAction = if (isPlaying) {
            NotificationCompat.Action(
                android.R.drawable.ic_media_pause,
                "Pause",
                createPendingIntent(ACTION_PAUSE)
            )
        } else {
            NotificationCompat.Action(
                android.R.drawable.ic_media_play,
                "Play",
                createPendingIntent(ACTION_PLAY)
            )
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText("Lecture en cours")
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentIntent(pendingIntent)
            .addAction(
                NotificationCompat.Action(
                    android.R.drawable.ic_media_previous,
                    "Précédent",
                    createPendingIntent(ACTION_PREVIOUS)
                )
            )
            .addAction(playPauseAction)
            .addAction(
                NotificationCompat.Action(
                    android.R.drawable.ic_media_next,
                    "Suivant",
                    createPendingIntent(ACTION_NEXT)
                )
            )
            .setStyle(androidx.media.app.NotificationCompat.MediaStyle()
                .setShowActionsInCompactView(0, 1, 2))
            .setOngoing(isPlaying)
            .build()
    }

    private fun createPendingIntent(action: String): PendingIntent {
        val intent = Intent(this, AudioService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this, action.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun updateNotification() {
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(1, createNotification())
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
