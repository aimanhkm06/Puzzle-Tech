package com.example.fyp

import android.content.ClipData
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

class GameActivity3 : AppCompatActivity() {

    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var timerText: TextView

    private var seconds = 0
    private var isRunning = true
    private var isPaused = false

    // ===== GAME STATE =====
    private var ramInstalled = false
    private var cpuInstalled = false
    private var heatsinkInstalled = false
    private var gpuInstalled = false
    private var ssdInstalled = false
    private var psuInstalled = false

    // ===== Anchor + Slots =====
    private lateinit var motherboard: ImageView
    private lateinit var ramSlot: ImageView
    private lateinit var cpuSlot: ImageView
    private lateinit var heatsinkSlot: ImageView
    private lateinit var gpuSlot: ImageView
    private lateinit var ssdSlot: ImageView
    private lateinit var psuSlot: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game3)

        // ===== TIMER =====
        timerText = findViewById(R.id.txtTimer)
        startTimer()

        // ===== MUSIC =====
        mediaPlayer = MediaPlayer.create(this, R.raw.bg_lagu)
        mediaPlayer.isLooping = true
        mediaPlayer.start()

        // ===== ANCHOR =====
        motherboard = findViewById(R.id.motherboard)

        // ===== ITEMS =====
        val ram = findViewById<ImageView>(R.id.ItemRam1)
        val cpu = findViewById<ImageView>(R.id.ItemCpu1)
        val heatsink = findViewById<ImageView>(R.id.Itemheatsink)
        val gpu = findViewById<ImageView>(R.id.Itemgpu1)
        val ssd = findViewById<ImageView>(R.id.Itemssd1)
        val psu = findViewById<ImageView>(R.id.Itempsu)

        // ===== SLOTS =====
        ramSlot = findViewById(R.id.Slotram1)
        cpuSlot = findViewById(R.id.SlotCpu1)
        heatsinkSlot = findViewById(R.id.Slotheatsink)
        gpuSlot = findViewById(R.id.Slotgpu1)
        ssdSlot = findViewById(R.id.Slotssd1)
        psuSlot = findViewById(R.id.Slotpsu)

        // ===== UI =====
        val btnPause = findViewById<ImageButton>(R.id.btnPause)
        val btnRestart = findViewById<ImageButton>(R.id.btnRestart)
        val btnLogBook = findViewById<ImageButton>(R.id.btnLogBook)
        val pauseOverlay = findViewById<ImageView>(R.id.imgPauseOverlay)
        pauseOverlay.visibility = View.GONE

        // 🔥 FIX: posisi slot ikut motherboard
        positionSlots()

        // 🔒 LOCK HEATSINK SLOT AT START
        heatsinkSlot.isEnabled = false

        // ===== DRAG SETUP =====
        dragItem(ram, "RAM") { !ramInstalled }
        dragItem(cpu, "CPU") { !cpuInstalled }
        dragItem(heatsink, "HEATSINK") { cpuInstalled && !heatsinkInstalled }
        dragItem(gpu, "GPU") { !gpuInstalled }
        dragItem(ssd, "SSD") { !ssdInstalled }
        dragItem(psu, "PSU") { !psuInstalled }

        // ===== DROP LOGIC =====
        ramSlot.setOnDragListener { _, e ->
            handleDrop(e, "RAM") {
                ramSlot.setImageResource(R.drawable.ram)
                ram.visibility = View.INVISIBLE
                ramInstalled = true
            }
        }

        cpuSlot.setOnDragListener { _, e ->
            handleDrop(e, "CPU") {
                cpuSlot.setImageResource(R.drawable.cpu)
                cpu.visibility = View.INVISIBLE
                cpuInstalled = true

                // 🔓 UNLOCK HEATSINK SLOT LEPAS CPU
                heatsinkSlot.isEnabled = true
                toast("CPU Installed! Now install Heatsink")
            }
        }

        heatsinkSlot.setOnDragListener { _, e ->
            if (!heatsinkSlot.isEnabled) {
                if (e.action == DragEvent.ACTION_DROP) toast("Install CPU first!")
                return@setOnDragListener true
            }

            handleDrop(e, "HEATSINK") {
                heatsinkSlot.setImageResource(R.drawable.heatsink)
                heatsink.visibility = View.INVISIBLE
                heatsinkInstalled = true
            }
        }

        gpuSlot.setOnDragListener { _, e ->
            handleDrop(e, "GPU") {
                gpuSlot.setImageResource(R.drawable.gpu)
                gpu.visibility = View.INVISIBLE
                gpuInstalled = true
            }
        }

        ssdSlot.setOnDragListener { _, e ->
            handleDrop(e, "SSD") {
                ssdSlot.setImageResource(R.drawable.ssd)
                ssd.visibility = View.INVISIBLE
                ssdInstalled = true
            }
        }

        psuSlot.setOnDragListener { _, e ->
            handleDrop(e, "PSU") {
                psuSlot.setImageResource(R.drawable.psu)
                psu.visibility = View.INVISIBLE
                psuInstalled = true
            }
        }

        // ===== BUTTONS =====
        btnPause.setOnClickListener {
            if (!isPaused) {
                isRunning = false
                mediaPlayer.pause()
                pauseOverlay.visibility = View.VISIBLE
                isPaused = true
            } else {
                isRunning = true
                mediaPlayer.start()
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
                            "Heatsink - Helps remove heat from the CPU to prevent overheating.\n\n" +
                            "GPU - Responsible for processing graphics and displaying images on the screen.\n\n" +
                            "SSD - A storage device used to save the operating system, software, and files.\n\n" +
                            "PSU - Supplies electrical power to all components in the computer."
                )
                .setPositiveButton("Close", null)
                .show()
        }
    }

    /**
     * Semua SLOT position ikut motherboard
     */
    private fun positionSlots() {
        motherboard.post {
            val boardX = motherboard.x
            val boardY = motherboard.y
            val boardW = motherboard.width.toFloat()
            val boardH = motherboard.height.toFloat()

            ramSlot.x = boardX + boardW * 0.64f
            ramSlot.y = boardY + boardH * 0.06f

            cpuSlot.x = boardX + boardW * 0.42f
            cpuSlot.y = boardY + boardH * 0.15f

            heatsinkSlot.x = boardX + boardW * 0.34f
            heatsinkSlot.y = boardY + boardH * 0.15f

            ssdSlot.x = boardX + boardW * 0.60f
            ssdSlot.y = boardY + boardH * 0.62f

            gpuSlot.x = boardX + boardW * 0.26f
            gpuSlot.y = boardY + boardH * 0.60f

            psuSlot.x = boardX + boardW * 0.57f
            psuSlot.y = boardY + boardH * 0.88f
        }
    }

    // ===== HELPERS =====
    private fun dragItem(view: View, label: String, canDrag: () -> Boolean) {
        view.setOnTouchListener { v, e ->
            if (e.action == MotionEvent.ACTION_DOWN && canDrag()) {
                v.startDragAndDrop(
                    ClipData.newPlainText("component", label),
                    View.DragShadowBuilder(v),
                    null,
                    0
                )
                true
            } else false
        }
    }

    private fun handleDrop(event: DragEvent, expected: String, onSuccess: () -> Unit): Boolean {
        if (event.action == DragEvent.ACTION_DROP) {
            val item = event.clipData.getItemAt(0).text.toString()
            if (item == expected) {
                onSuccess()
                toast("$expected Installed")
                checkComplete()
            }
        }
        return true
    }

    private fun checkComplete() {
        if (ramInstalled && cpuInstalled && heatsinkInstalled &&
            gpuInstalled && ssdInstalled && psuInstalled
        ) {
            showCompleteDialog()
        }
    }

    private fun showCompleteDialog() {
        isRunning = false
        mediaPlayer.pause()

        AlertDialog.Builder(this)
            .setTitle("🎉 STAGE 3 COMPLETE!")
            .setMessage("Time Taken: %02d:%02d".format(seconds / 60, seconds % 60))
            .setCancelable(false)
            .setPositiveButton("Finish") { _, _ ->
                finish()
            }
            .show()
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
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