package com.example.lab1

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.concurrent.TimeUnit

class SecondActivity : AppCompatActivity() {
    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var buttonPlay: Button
    private lateinit var buttonPause: Button
    private lateinit var buttonNext: Button
    private lateinit var buttonRewindBack: Button
    private lateinit var buttonRewindForward: Button
    private lateinit var volumeSeekBar: SeekBar
    private lateinit var progressSeekBar: SeekBar
    private lateinit var goToMenuButton: Button
    private lateinit var timeLeft: TextView
    private lateinit var trackTitle: TextView
    private lateinit var handler: Handler
    private lateinit var runnable: Runnable

    private val songs = listOf(R.raw.test, R.raw.test2)
    private var currentSongIndex = 0
    private val REWIND_TIME_MS = 5000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        initViews()
        setupMediaPlayer()
        setupListeners()

        handler = Handler()
        updateProgressBar()
    }

    private fun initViews() {
        buttonPlay = findViewById(R.id.puskButton)
        buttonPause = findViewById(R.id.stopButton)
        buttonNext = findViewById(R.id.nextButton)
        buttonRewindBack = findViewById(R.id.rewindBackButton)
        buttonRewindForward = findViewById(R.id.rewindForwardButton)
        volumeSeekBar = findViewById(R.id.volumeSeekBar)
        progressSeekBar = findViewById(R.id.durationSeekBar)
        goToMenuButton = findViewById(R.id.button)
        timeLeft = findViewById(R.id.timeLeft)
        trackTitle = findViewById(R.id.trackTitleTextView)
    }

    private fun setupMediaPlayer() {
        mediaPlayer = MediaPlayer.create(this, songs[currentSongIndex])
        updateTrackTitle()

        mediaPlayer.setOnCompletionListener {
            playNextSong()
        }
    }

    private fun setupListeners() {

        buttonPlay.setOnClickListener {
            if (!mediaPlayer.isPlaying) {
                mediaPlayer.start()
                updateProgressBar()
            }
        }


        buttonPause.setOnClickListener {
            if (mediaPlayer.isPlaying) {
                mediaPlayer.pause()
            }
        }


        buttonNext.setOnClickListener {
            playNextSong()
        }


        buttonRewindBack.setOnClickListener {
            rewind(-REWIND_TIME_MS)
        }


        buttonRewindForward.setOnClickListener {
            rewind(REWIND_TIME_MS)
        }


        goToMenuButton.setOnClickListener {
            mediaPlayer.stop()
            startActivity(Intent(this, MainMenuActivity::class.java))
            finish()
        }


        volumeSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val volume = progress / 100f
                mediaPlayer.setVolume(volume, volume)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })


        progressSeekBar.max = mediaPlayer.duration
        progressSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    mediaPlayer.seekTo(progress)
                    updateTimeLeft()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun playNextSong() {
        mediaPlayer.stop()
        mediaPlayer.release()

        currentSongIndex = (currentSongIndex + 1) % songs.size
        mediaPlayer = MediaPlayer.create(this, songs[currentSongIndex])
        updateTrackTitle()

        mediaPlayer.setOnCompletionListener {
            playNextSong()
        }

        if (buttonPlay.isPressed) {
            mediaPlayer.start()
        }

        progressSeekBar.max = mediaPlayer.duration
        updateProgressBar()
    }

    private fun rewind(milliseconds: Int) {
        val newPosition = mediaPlayer.currentPosition + milliseconds
        val safePosition = when {
            newPosition < 0 -> 0
            newPosition > mediaPlayer.duration -> mediaPlayer.duration
            else -> newPosition
        }
        mediaPlayer.seekTo(safePosition)
        updateProgressBar()
    }

    private fun updateProgressBar() {
        progressSeekBar.progress = mediaPlayer.currentPosition
        updateTimeLeft()

        runnable = Runnable {
            updateProgressBar()
        }
        handler.postDelayed(runnable, 1000)
    }

    private fun updateTimeLeft() {
        val duration = mediaPlayer.duration - mediaPlayer.currentPosition
        val minutes = TimeUnit.MILLISECONDS.toMinutes(duration.toLong())
        val seconds = TimeUnit.MILLISECONDS.toSeconds(duration.toLong()) -
                TimeUnit.MINUTES.toSeconds(minutes)
        timeLeft.text = String.format("%02d:%02d", minutes, seconds)
    }

    private fun updateTrackTitle() {
        trackTitle.text = when(currentSongIndex) {
            0 -> "Hopelessly devoted to you"
            1 -> "You're The One That I Want"
            else -> "Неизвестный трек"
        }
    }

    override fun onStop() {
        super.onStop()
        if (mediaPlayer.isPlaying) {
            mediaPlayer.stop()
        }
        mediaPlayer.release()
        handler.removeCallbacks(runnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer.release()
        handler.removeCallbacks(runnable)
    }
}