package com.example.fypskinbuddy

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.fypskinbuddy.databinding.ActivityDehydratedSkinBinding
import com.google.android.material.floatingactionbutton.FloatingActionButton

class DehydratedSkin : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dehydrated_skin)

        // Back button click
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Individual buttons (make sure these IDs exist in your XML)
        val tightButton = findViewById<Button>(R.id.tightness)
        val creaseButton = findViewById<Button>(R.id.crease)
        val tiredButton = findViewById<Button>(R.id.tired)
        val flakyButton = findViewById<Button>(R.id.flaky)
        val dehydrateButton = findViewById<Button>(R.id.dehydration)
        val chatBot = findViewById<FloatingActionButton>(R.id.chatButton)

        // Set click listeners for each button
        tightButton.setOnClickListener {

            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this, DehydratedTightness::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }
        creaseButton.setOnClickListener {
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
        tiredButton.setOnClickListener {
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

        flakyButton.setOnClickListener {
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

        dehydrateButton.setOnClickListener {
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
