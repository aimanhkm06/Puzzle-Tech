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
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class GameActivity2 : AppCompatActivity() {

    // 🎵 Music
    private lateinit var mediaPlayer: MediaPlayer

    // ⏱ Timer
    private lateinit var timerText: TextView
    private var seconds = 0
    private var isRunning = true
    private var isPaused = false

    // 🎮 Game State
    private var ramInstalled = false
    private var cpuInstalled = false
    private var gpuInstalled = false
    private var ssdInstalled = false

    // Views (anchor + slots)
    private lateinit var motherboard: ImageView
    private lateinit var ramSlot: ImageView
    private lateinit var cpuSlot: ImageView
    private lateinit var gpuSlot: ImageView
    private lateinit var ssdSlot: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game2)

        // ⏱ Timer
        timerText = findViewById(R.id.txtTimer)
        startTimer()

        // Anchor motherboard
        motherboard = findViewById(R.id.motherboard)

        // 🎮 Components (items)
        val imgRam = findViewById<ImageView>(R.id.ItemRam)
        val imgCpu = findViewById<ImageView>(R.id.ItemCpu)
        val imgGpu = findViewById<ImageView>(R.id.Itemgpu)
        val imgSsd = findViewById<ImageView>(R.id.Itemssd)

        // Slots
        ramSlot = findViewById(R.id.Slotram)
        cpuSlot = findViewById(R.id.SlotCpu)
        gpuSlot = findViewById(R.id.Slotgpu)
        ssdSlot = findViewById(R.id.Slotssd)

        val btnPause = findViewById<ImageButton>(R.id.btnPause)
        val btnRestart = findViewById<ImageButton>(R.id.btnRestart)
        val btnLogBook = findViewById<ImageButton>(R.id.btnLogBook)
        val pauseOverlay = findViewById<ImageView>(R.id.imgPauseOverlay)

        pauseOverlay.visibility = View.GONE

        // 🎵 Music
        mediaPlayer = MediaPlayer.create(this, R.raw.bg_lagu)
        mediaPlayer.isLooping = true
        mediaPlayer.start()

        // 🔥 Position slot ikut motherboard
        positionSlots()

        // ================= DRAG =================
        imgRam.setOnTouchListener { v, e ->
            if (e.action == MotionEvent.ACTION_DOWN && !ramInstalled) {
                v.startDragAndDrop(
                    ClipData.newPlainText("component", "RAM"),
                    View.DragShadowBuilder(v),
                    null,
                    0
                )
                true
            } else false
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
            } else false
        }

        imgGpu.setOnTouchListener { v, e ->
            if (e.action == MotionEvent.ACTION_DOWN && !gpuInstalled) {
                v.startDragAndDrop(
                    ClipData.newPlainText("component", "GPU"),
                    View.DragShadowBuilder(v),
                    null,
                    0
                )
                true
            } else false
        }

        imgSsd.setOnTouchListener { v, e ->
            if (e.action == MotionEvent.ACTION_DOWN && !ssdInstalled) {
                v.startDragAndDrop(
                    ClipData.newPlainText("component", "SSD"),
                    View.DragShadowBuilder(v),
                    null,
                    0
                )
                true
            } else false
        }

        // ================= DROP =================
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

        gpuSlot.setOnDragListener { _, e ->
            handleDrop(e, "GPU") {
                gpuSlot.setImageResource(R.drawable.gpu)
                imgGpu.visibility = View.INVISIBLE
                gpuInstalled = true
            }
        }

        ssdSlot.setOnDragListener { _, e ->
            handleDrop(e, "SSD") {
                ssdSlot.setImageResource(R.drawable.ssd)
                imgSsd.visibility = View.INVISIBLE
                ssdInstalled = true
            }
        }

        // ================= BUTTON =================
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
                            "RAM - Temporary memory used to store data while programs are running.\n\n" +
                            "GPU - Responsible for processing graphics and displaying images on the screen.\n\n" +
                            "SSD - A storage device used to save the operating system, software, and files."
                )
                .setPositiveButton("Close", null)
                .show()
        }
    }

    /**
     * 🔥 Slot position ikut motherboard width/height
     */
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

            ssdSlot.x = boardX + boardW * 0.59f
            ssdSlot.y = boardY + boardH * 0.62f

            gpuSlot.x = boardX + boardW * 0.26f
            gpuSlot.y = boardY + boardH * 0.60f
        }
    }

    // ================= HELPER =================
    private fun handleDrop(
        event: DragEvent,
        expected: String,
        onSuccess: () -> Unit
    ): Boolean {
        if (event.action == DragEvent.ACTION_DROP) {
            val item = event.clipData.getItemAt(0).text.toString()
            if (item == expected) {
                onSuccess()
                Toast.makeText(this, "$expected Installed!", Toast.LENGTH_SHORT).show()
                checkComplete()
            }
        }
        return true
    }

    private fun checkComplete() {
        if (ramInstalled && cpuInstalled && gpuInstalled && ssdInstalled) {
            showCompleteDialog()
        }
    }

    private fun showCompleteDialog() {
        isRunning = false
        mediaPlayer.pause()

        val minutes = seconds / 60
        val secs = seconds % 60

        AlertDialog.Builder(this)
            .setTitle("🏆 STAGE 2 COMPLETE!")
            .setMessage(
                "All components installed successfully!\n\n" +
                        "⏱ Time Taken: %02d:%02d".format(minutes, secs)
            )
            .setCancelable(false)
            .setPositiveButton("Next Stage") { _, _ ->
                val intent = Intent(this, GameActivity3::class.java)
                intent.putExtra("TIME_STAGE_2", seconds)
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Restart Stage") { _, _ ->
                finish()
                startActivity(intent)
            }
            .show()
    }

    // ⏱ TIMER
    private fun startTimer() {
        Thread {
            while (!isFinishing) {
                if (isRunning) {
                    runOnUiThread {
                        timerText.text = String.format("%02d:%02d", seconds / 60, seconds % 60)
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