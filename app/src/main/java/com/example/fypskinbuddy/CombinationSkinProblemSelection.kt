package com.example.fypskinbuddy

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.fypskinbuddy.databinding.ActivityCombinationSkinProblemSelectionBinding
import com.google.android.material.floatingactionbutton.FloatingActionButton

class CombinationSkinProblemSelection : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_combination_skin_problem_selection)

        // Back button click
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Individual buttons (make sure these IDs exist in your XML)
        val tzoneButton = findViewById<Button>(R.id.tzone)
        val breakButton = findViewById<Button>(R.id.breakouts)
        val cheekButton = findViewById<Button>(R.id.drycheeks)
        val unevenButton = findViewById<Button>(R.id.unevntexture)
        val vporeButton = findViewById<Button>(R.id.visiblepores)
        val chatBot = findViewById<FloatingActionButton>(R.id.chatButton)

        // Set click listeners for each button
        tzoneButton.setOnClickListener {

            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this, CombinationTZone::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }
        breakButton.setOnClickListener {
            try {
                val intent = Intent(this, CombinationBreakouts::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }
        cheekButton.setOnClickListener {
            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this, CombinationDryCheeks::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        unevenButton.setOnClickListener {
            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this, CombinationUnevenTexture::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }

        vporeButton.setOnClickListener {
            try {
                val intent = Intent(this, CombinationVisiblePores::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }

        chatBot.setOnClickListener {
            val intent = Intent(this, IntroActivity::class.java)
            startActivity(intent)
        }

    }
}
