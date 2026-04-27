package com.example.fypskinbuddy
import com.google.android.material.floatingactionbutton.FloatingActionButton

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.fypskinbuddy.databinding.ActivityDrySkinProblemBinding

class DrySkinProblem : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dry_skin_problem)

        // Back button click
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Individual buttons (make sure these IDs exist in your XML)
        val rednessButton = findViewById<Button>(R.id.redness)
        val itchinessButton = findViewById<Button>(R.id.itchiness)
        val dullTexButton = findViewById<Button>(R.id.dullTexture)
        val flakinessButton = findViewById<Button>(R.id.flakiness)
        val crackedButton = findViewById<Button>(R.id.crackedSkin)
        val chatBot = findViewById<FloatingActionButton>(R.id.chatButton)


        // Set click listeners for each button
        rednessButton.setOnClickListener {

                // Check if SkinTypeSelection class exists and is reachable
                try {
                    val intent = Intent(this, RednessIrritationActivity::class.java)
                    startActivity(intent)
                } catch (e: Exception) {
                    // Log the exception if a crash occurs here
                    e.printStackTrace()
                    // Optionally show a message box to the user instead of letting it crash silently
                    // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
                }

        }

        itchinessButton.setOnClickListener {
            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this,ItchinessActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        dullTexButton.setOnClickListener {
            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this, DullTextureActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }

        flakinessButton.setOnClickListener {
            try {
                val intent = Intent(this, FlakinessActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }

        crackedButton.setOnClickListener {
            try {
                val intent = Intent(this, DryCrackedActivity::class.java)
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
