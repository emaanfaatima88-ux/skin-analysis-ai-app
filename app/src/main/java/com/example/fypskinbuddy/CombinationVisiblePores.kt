package com.example.fypskinbuddy

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.fypskinbuddy.databinding.ActivityCombinationVisiblePoresBinding

class CombinationVisiblePores : AppCompatActivity() {

    private lateinit var binding: ActivityCombinationVisiblePoresBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCombinationVisiblePoresBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Back button functionality
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }
}
