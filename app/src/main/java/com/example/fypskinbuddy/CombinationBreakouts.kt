package com.example.fypskinbuddy

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.fypskinbuddy.databinding.ActivityCombinationBreakoutsBinding

class CombinationBreakouts : AppCompatActivity() {

    private lateinit var binding: ActivityCombinationBreakoutsBinding
    private val REMEDY_ID = "Combination_Breakout_013"
    private val REMEDY_NAME = "Garlic Clove & Rose Water"
    private val SKIN_TYPE = "Combination Skin"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCombinationBreakoutsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Back button functionality
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        val ivFavoriteIcon = findViewById<ImageView>(R.id.ivFavoriteIcon)
        val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid

        if (userId != null) {
            val favRef = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("users").document(userId)
                .collection("favorites").document(REMEDY_ID)

            // Check if already favorited to show the 'filled' heart
            favRef.get().addOnSuccessListener { doc ->
                if (doc.exists()) ivFavoriteIcon.setImageResource(R.drawable.favourite_filled)
            }

            // Toggle Favorite on click
            ivFavoriteIcon.setOnClickListener {
                favRef.get().addOnSuccessListener { document ->
                    if (document.exists()) {
                        favRef.delete().addOnSuccessListener {
                            ivFavoriteIcon.setImageResource(R.drawable.favourite)
                            android.widget.Toast.makeText(
                                this,
                                "Removed",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        val favoriteData = hashMapOf(
                            "name" to REMEDY_NAME,
                            "skinType" to SKIN_TYPE,
                            "createdAt" to System.currentTimeMillis()
                        )
                        favRef.set(favoriteData).addOnSuccessListener {
                            ivFavoriteIcon.setImageResource(R.drawable.favourite_filled)
                            android.widget.Toast.makeText(
                                this,
                                "Added to Favorites!",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }
    }
}
