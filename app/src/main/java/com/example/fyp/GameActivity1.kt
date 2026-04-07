package com.example.fyp

import android.content.ClipData
import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.view.DragEvent
import android.view.MotionEvent
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class GameActivity1 : AppCompatActivity() {

    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var timerText: TextView

    private var seconds = 0
    private var isRunning = true
    private var isPaused = false

    private var ramInstalled = false
    private var cpuInstalled = false

    // VIEW
    private lateinit var motherboard: ImageView
    private lateinit var ramSlot: ImageView
    private lateinit var cpuSlot: ImageView
    private lateinit var imgRam: ImageView
    private lateinit var imgCpu: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game1)

        timerText = findViewById(R.id.txtTimer)
        motherboard = findViewById(R.id.motherboard)
        ramSlot = findViewById(R.id.ram)
        cpuSlot = findViewById(R.id.Cpu)
        imgRam = findViewById(R.id.imgram)
        imgCpu = findViewById(R.id.pngCpu)

        val btnPause = findViewById<ImageButton>(R.id.btnPause)
        val btnRestart = findViewById<ImageButton>(R.id.btnRestart)
        val btnLogBook = findViewById<ImageButton>(R.id.btnLogBook)
        val pauseOverlay = findViewById<ImageView>(R.id.imgPauseOverlay)

        pauseOverlay.visibility = View.GONE

        startTimer()

        mediaPlayer = MediaPlayer.create(this, R.raw.bg_lagu)
        mediaPlayer.isLooping = true
        mediaPlayer.start()

        positionSlots()

        imgRam.setOnTouchListener { v, e ->
            if (e.action == MotionEvent.ACTION_DOWN && !ramInstalled) {
                v.startDragAndDrop(
                    ClipData.newPlainText("component", "RAM"),
                    View.DragShadowBuilder(v),
                    null,
                    0
                )
                true
            } else {
                false
            }
        }

        imgCpu.setOnTouchListener { v, e ->
            if (e.action == MotionEvent.ACTION_DOWN && !cpuInstalled) {
                v.startDragAndDrop(
                    ClipData.newPlainText("component", "CPU"),
                    View.DragShadowBuilder(v),
                    null,
                    0
                )
                true
            } else {
                false
            }
        }

        ramSlot.setOnDragListener { _, e ->
            handleDrop(e, "RAM") {
                ramSlot.setImageResource(R.drawable.ram)
                imgRam.visibility = View.INVISIBLE
                ramInstalled = true
            }
        }

        cpuSlot.setOnDragListener { _, e ->
            handleDrop(e, "CPU") {
                cpuSlot.setImageResource(R.drawable.cpu)
                imgCpu.visibility = View.INVISIBLE
                cpuInstalled = true
            }
        }

        btnPause.setOnClickListener {
            if (!isPaused) {
                mediaPlayer.pause()
                isRunning = false
                pauseOverlay.visibility = View.VISIBLE
                isPaused = true
            } else {
                mediaPlayer.start()
                isRunning = true
                pauseOverlay.visibility = View.GONE
                isPaused = false
            }
        }

        btnRestart.setOnClickListener {
            finish()
            startActivity(intent)
        }

        btnLogBook.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Log Book")
                .setMessage(
                    "CPU - The brain of the computer that processes instructions.\n\n" +
                            "RAM - Temporary memory used to store data while programs are running."
                )
                .setPositiveButton("Close", null)
                .show()
        }
    }

    private fun positionSlots() {
        motherboard.post {
            val boardX = motherboard.x
            val boardY = motherboard.y
            val boardW = motherboard.width.toFloat()
            val boardH = motherboard.height.toFloat()

            ramSlot.x = boardX + boardW * 0.64f
            ramSlot.y = boardY + boardH * 0.05f

            cpuSlot.x = boardX + boardW * 0.42f
            cpuSlot.y = boardY + boardH * 0.15f
        }
    }

    private fun handleDrop(event: DragEvent, expected: String, onSuccess: () -> Unit): Boolean {
        if (event.action == DragEvent.ACTION_DROP) {
            val item = event.clipData.getItemAt(0).text.toString()
            if (item == expected) {
                onSuccess()
                checkComplete()
            }
        }
        return true
    }

    private fun checkComplete() {
        if (ramInstalled && cpuInstalled) {
            showCompleteDialog()
        }
    }

    private fun showCompleteDialog() {
        isRunning = false
        mediaPlayer.pause()

        AlertDialog.Builder(this)
            .setTitle("🎉 STAGE 1 COMPLETE")
            .setMessage("Time: %02d:%02d".format(seconds / 60, seconds % 60))
            .setCancelable(false)
            .setPositiveButton("Next Stage") { _, _ ->
                val intent = Intent(this, GameActivity2::class.java)
                intent.putExtra("TIME_STAGE_1", seconds)
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Restart Stage") { _, _ ->
                finish()
                startActivity(intent)
            }
            .show()
    }

    private fun startTimer() {
        Thread {
            while (!isFinishing) {
                if (isRunning) {
                    runOnUiThread {
                        timerText.text = "%02d:%02d".format(seconds / 60, seconds % 60)
                    }
                    seconds++
                }
                Thread.sleep(1000)
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::mediaPlayer.isInitialized) {
            mediaPlayer.release()
        }
    }
}