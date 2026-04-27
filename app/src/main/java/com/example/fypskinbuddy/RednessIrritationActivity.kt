package com.example.fypskinbuddy

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fypskinbuddy.databinding.ActivityRednessIrritationBinding // Assuming your binding name is correct
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RednessIrritationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRednessIrritationBinding

    // 1. Firebase Initialization
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    // 2. Remedy Specific Data (CRITICAL: Must be unique for this screen)
    private val REMEDY_ID = "Sensitive_Redness_Irritation_001"
    private val REMEDY_NAME = "Redness and Irritation Remedy"
    private val SKIN_TYPE = "Dry Skin" // This ties the remedy to its category

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ensure the binding class name matches your XML file name
        binding = ActivityRednessIrritationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Back button functionality
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // 3. Favorite Icon Setup
        val ivFavoriteIcon = findViewById<ImageView>(R.id.ivFavoriteIcon)

        // Check initial state when the activity starts
        checkIfFavorite(ivFavoriteIcon)

        // Set click listener to toggle favorite status
        ivFavoriteIcon.setOnClickListener {
            toggleFavorite(ivFavoriteIcon)
        }
    }

    // --- FAVORITE LOGIC ---

    /**
     * Checks Firestore to see if this specific remedy is favorited by the current user
     * and sets the icon state accordingly.
     */
    private fun checkIfFavorite(icon: ImageView) {
        val userId = auth.currentUser?.uid
        if (userId == null) return // Cannot check if user is not logged in

        firestore.collection("users").document(userId)
            .collection("favorites").document(REMEDY_ID)
            .get()
            .addOnSuccessListener { document ->
                // Set the icon based on document existence
                if (document.exists()) {
                    icon.setImageResource(R.drawable.favourite_filled) // Filled icon
                } else {
                    icon.setImageResource(R.drawable.favourite) // Outline icon
                }
            }
            .addOnFailureListener {
                Log.e("RednessActivity", "Failed to check favorite status.")
            }
    }

    /**
     * Toggles the favorite status (Add/Remove) in Firebase Firestore.
     */
    private fun toggleFavorite(icon: ImageView) {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "Please log in to save favorites.", Toast.LENGTH_SHORT).show()
            return
        }

        val favoriteRef = firestore.collection("users").document(userId)
            .collection("favorites").document(REMEDY_ID)

        // Disable icon during transaction to prevent double-click issues
        icon.isEnabled = false

        favoriteRef.get().addOnSuccessListener { document ->
            if (document.exists()) {
                // REMOVE from favorites
                favoriteRef.delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Removed from Favorites", Toast.LENGTH_SHORT).show()
                        icon.setImageResource(R.drawable.favourite) // Switch to empty icon
                    }
                    .addOnCompleteListener { icon.isEnabled = true } // Re-enable icon
            } else {
                // ADD to favorites
                val favoriteData = hashMapOf(
                    "name" to REMEDY_NAME,
                    "skinType" to SKIN_TYPE,
                    "createdAt" to System.currentTimeMillis()
                )
                favoriteRef.set(favoriteData)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Added to Favorites!", Toast.LENGTH_SHORT).show()
                        icon.setImageResource(R.drawable.favourite_filled) // Switch to filled icon
                    }
                    .addOnCompleteListener { icon.isEnabled = true } // Re-enable icon
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Error processing request.", Toast.LENGTH_SHORT).show()
            icon.isEnabled = true // Re-enable on failure
        }
    }
}