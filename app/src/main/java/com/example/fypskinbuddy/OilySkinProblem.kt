package com.example.fypskinbuddy
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.fypskinbuddy.databinding.ActivityItchinessBinding

class OilySkinProblem : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_oily_skin_problem)

        // Back button click
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Individual buttons (make sure these IDs exist in your XML)
        val pimpleButton = findViewById<Button>(R.id.pimple)
        val bwHeadsButton = findViewById<Button>(R.id.bwHeads)
        val engPoreButton = findViewById<Button>(R.id.enlargePore)
        val excShineButton = findViewById<Button>(R.id.excessShine)
        val clogPoreButton = findViewById<Button>(R.id.cloggedPores)
        val makSmudgingButton = findViewById<Button>(R.id.makSmudging)
        val chatBot = findViewById<FloatingActionButton>(R.id.chatButton)

        // Set click listeners for each button
      pimpleButton.setOnClickListener {

            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this, PimpleActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }

        bwHeadsButton.setOnClickListener {
            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this, BlackheadActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        engPoreButton.setOnClickListener {
            // Check if SkinTypeSelection class exists and is reachable
            try {
                val intent = Intent(this, EnlargedPoresActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }

        excShineButton.setOnClickListener {
            try {
                val intent = Intent(this, ExcessShineActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }

        clogPoreButton.setOnClickListener {
            try {
                val intent = Intent(this, CloggedPoreActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                // Log the exception if a crash occurs here
                e.printStackTrace()
                // Optionally show a message box to the user instead of letting it crash silently
                // Toast.makeText(this, "Error starting skin type selection: ${e.message}", Toast.LENGTH_LONG).show()
            }

        }
        makSmudgingButton.setOnClickListener {
            try {
                val intent = Intent(this, MakeupSmudgingActivity::class.java)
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
