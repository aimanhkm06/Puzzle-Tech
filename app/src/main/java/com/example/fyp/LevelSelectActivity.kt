package com.example.fyp

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class LevelSelectActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_stage)

        val btnStage1 = findViewById<Button>(R.id.btnStage1)
        val btnStage2 = findViewById<Button>(R.id.btnStage2)
        val btnStage3 = findViewById<Button>(R.id.btnStage3)

        val prefs: SharedPreferences =
            getSharedPreferences("GAME_PROGRESS", MODE_PRIVATE)

        val level2Unlocked = prefs.getBoolean("LEVEL_2", false)
        val level3Unlocked = prefs.getBoolean("LEVEL_3", false)

        // ================= STAGE 1 =================
        btnStage1.setOnClickListener {
            openGame(1)
        }

        // ================= STAGE 2 =================
        btnStage2.isEnabled = level2Unlocked
        btnStage2.setOnClickListener {
            if (level2Unlocked) {
                openGame(2)
            }
        }

        // ================= STAGE 3 =================
        btnStage3.isEnabled = level3Unlocked
        btnStage3.setOnClickListener {
            if (level3Unlocked) {
                openGame(3)
            }
        }
    }

    private fun openGame(stage: Int) {
        when (stage) {
            1 -> startActivity(Intent(this, GameActivity1::class.java))
            2 -> startActivity(Intent(this, GameActivity2::class.java))
            3 -> startActivity(Intent(this, GameActivity3::class.java))
        }
    }
}
