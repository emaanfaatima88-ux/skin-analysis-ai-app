package com.example.fypskinbuddy
import com.google.android.material.floatingactionbutton.FloatingActionButton

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.fypskinbuddy.databinding.ActivitySensitiveSkinProblemSelectionBinding

class SensitiveSkinProblemSelection : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensitive_skin_problem_selection)

        // Back button click
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Individual buttons (make sure these IDs exist in your XML)
        val redButton = findViewById<Button>(R.id.redness)
        val burningButton = findViewById<Button>(R.id.burning)
        val itchingButton = findViewById<Button>(R.id.itching)
        val weatherButton = findViewById<Button>(R.id.weather)
        val patchesButton = findViewById<Button>(R.id.patches)
        val chatBot = findViewById<FloatingActionButton>(R.id.chatButton)


        // Set click listeners for each button
        redButton.setOnClickListener {

            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this, SensitiveRedness::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }

        burningButton.setOnClickListener {
            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this, SensitiveBurning::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        itchingButton.setOnClickListener {
            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this, SensitiveItching::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }

        weatherButton.setOnClickListener {
            try {
                val intent = Intent(this, SensitiveWeather::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }

        patchesButton.setOnClickListener {
            try {
                val intent = Intent(this, SensitivePatches::class.java)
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
