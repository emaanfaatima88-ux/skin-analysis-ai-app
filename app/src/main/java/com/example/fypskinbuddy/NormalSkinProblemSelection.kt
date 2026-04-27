package com.example.fypskinbuddy
import com.google.android.material.floatingactionbutton.FloatingActionButton

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.fypskinbuddy.databinding.ActivityNormalSkinProblemSelectionBinding

class NormalSkinProblemSelection : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_normal_skin_problem_selection)

        // Back button click
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Individual buttons (make sure these IDs exist in your XML)
        val rPimpleButton = findViewById<Button>(R.id.randomPimple)
        val threadingButton = findViewById<Button>(R.id.threading)
        val oilinessButton = findViewById<Button>(R.id.oiliness)
        val tinyBumpsButton = findViewById<Button>(R.id.tinyBumps)
        val sensitivityButton = findViewById<Button>(R.id.sensitivity)
        val chatBot = findViewById<FloatingActionButton>(R.id.chatButton)


        // Set click listeners for each button
        rPimpleButton.setOnClickListener {

            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this, NormalPimple::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }

        threadingButton.setOnClickListener {
            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this, NormalThreading::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        oilinessButton.setOnClickListener {
            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this, NormalOiliness::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }

        sensitivityButton.setOnClickListener {
            try {
                val intent = Intent(this, NormalSensitivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }

        tinyBumpsButton.setOnClickListener {
            try {
                val intent = Intent(this, NormalBumps::class.java)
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
