package com.example.fypskinbuddy

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlin.reflect.KClass

// ⭐ CRITICAL FIX: IMPORT ALL REFERENCED ACTIVITIES ⭐
import com.example.fypskinbuddy.RednessIrritationActivity
import com.example.fypskinbuddy.DrySkinProblem
import com.example.fypskinbuddy.AcneSkinProblemActivity
import com.example.fypskinbuddy.CombinationSkinProblemSelection
// Also ensure the FavouritesUpdateListener interface is imported or defined
// in the same package (as discussed in previous fixes).

// 1. Implement the FavoritesUpdateListener interface
class FavouritesActivity : AppCompatActivity(), FavoritesUpdateListener {

    private val TAG = "FavouritesActivity"
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var favoritesRecyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyTextView: TextView
    private lateinit var backButton: ImageView
    private lateinit var adapter: FavouritesAdapter
    private val favoriteRemedies = mutableListOf<Remedy>()

    // Map to quickly find the activity based on Remedy ID prefix or full ID
    // The type definition is correct here: <String, Class<out AppCompatActivity>>
    private val remedyActivityMap = mapOf<String, Class<out AppCompatActivity>>(
        "Sensitive_Redness_Irritation_001" to RednessIrritationActivity::class.java,
        "Sensitive_Itchiness_002" to ItchinessActivity::class.java,
        "Dull_Texture_003" to DullTextureActivity::class.java,
        "Flakiness_Activity_004" to FlakinessActivity::class.java,
        "Dry_Cracked_005" to DryCrackedActivity::class.java,
        "Pimple_Activity_006" to PimpleActivity::class.java,
        "Blakhead_007" to BlackheadActivity::class.java,
        "Enlarged_Pores_008" to EnlargedPoresActivity::class.java,
        "Excess_Shine_009" to ExcessShineActivity::class.java,
        "Clogged_Pores_010" to CloggedPoreActivity::class.java,
        "Makeup_Smudging_011" to MakeupSmudgingActivity::class.java,
        "Combination_TZone_012" to CombinationTZone::class.java,
        "Combination_Breakout_013" to CombinationBreakouts::class.java,
        "Combination_DryCheeks_014" to CombinationDryCheeks::class.java,
        "Combination_UnevenTexture_015" to CombinationUnevenTexture::class.java,
        "Sensitive_Weather_016" to SensitiveWeather::class.java,
        "Sensitive_Itching_017" to SensitiveItching::class.java,
        "Sensitive_Redness_Irritation_018" to SensitiveRedness::class.java,
        "Sensitive_Burning_Sensation_019" to SensitiveBurning::class.java,
        "Sensitive_Patches_020" to SensitivePatches::class.java,
        "Whitehead_Activity_021" to WhiteheadActivity::class.java,
        "Breakout_Activity_022" to BreakoutActivity::class.java,
        "Dark_Spot_Activity_023" to DarkSpotActivity::class.java,
        "Cyst_Activity_024" to CystActivity::class.java,
        "Acne_Scar_Activity_025" to AcneScarActivity::class.java,
        "WrinkledUnevenTone_026" to WrinkledUnevenTone::class.java,
        "WrinkledThinnerTexture_027" to WrinkledThinnerTexture::class.java,
        "WrinkledDryness_028" to WrinkledDryness::class.java,
        "WrinkledFineLines_029" to WrinkledFineLines::class.java,
        "WrinkledLossOfElasticity_030" to WrinkledLossOfElasticity::class.java,
        "Normal_Bumps_031" to NormalBumps::class.java,
        "Normal_Sensitivity_032" to NormalSensitivity::class.java,
        "Normal_Oiliness_033" to NormalOiliness::class.java,
        "Normal_Threading_034" to NormalThreading::class.java,
        "Normal_Pimple_035" to NormalPimple::class.java,
        "Dehydrated_Tightness_036" to DehydratedTightness::class.java
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favourites)
        backButton = findViewById(R.id.backButton) // Now this works!
        backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Initialize UI components
        favoritesRecyclerView = findViewById(R.id.favoritesRecyclerView)
        progressBar = findViewById(R.id.progressBar)
        emptyTextView = findViewById(R.id.emptyTextView)

        // --- Setup RecyclerView ---
        favoritesRecyclerView.layoutManager = LinearLayoutManager(this)

        // 2. Instantiate FavouritesAdapter, passing 'this' as the listener
        adapter = FavouritesAdapter(favoriteRemedies, this)
        favoritesRecyclerView.adapter = adapter

        // --- Fetch Data ---
        fetchFavoriteRemedies()
    }

    // 3. Implementation of the Callback Interface functions

    override fun onListEmptied(isEmpty: Boolean) {
        if (isEmpty) {
            emptyTextView.visibility = View.VISIBLE
            favoritesRecyclerView.visibility = View.GONE
        } else {
            emptyTextView.visibility = View.GONE
            favoritesRecyclerView.visibility = View.VISIBLE
        }
    }

    // ⭐ Navigation Logic: Correctly implemented ⭐
    override fun onRemedyClicked(remedyId: String, remedyName: String) {

        // 1. Look up the target activity using the remedyActivityMap
        val targetActivityClass = remedyActivityMap[remedyId]

        if (targetActivityClass != null) {
            // 2. If found, create and start the Intent
            val intent = Intent(this, targetActivityClass)

            // OPTIONAL: If your detail activities need the ID to load fresh data, pass it here:
            // intent.putExtra("REMEDY_ID", remedyId)

            startActivity(intent)
        } else {
            // 3. Handle case where the remedy ID is saved but not mapped to an activity
            Toast.makeText(this, "Error: Details screen not configured for $remedyName", Toast.LENGTH_LONG).show()
            Log.e(TAG, "Navigation failed: No activity mapped for Remedy ID: $remedyId")
        }
    }


    private fun fetchFavoriteRemedies() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        progressBar.visibility = View.VISIBLE
        emptyTextView.visibility = View.GONE
        favoritesRecyclerView.visibility = View.GONE
        favoriteRemedies.clear()

        db.collection("users").document(userId)
            .collection("favorites")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { result ->
                progressBar.visibility = View.GONE

                if (result.isEmpty) {
                    onListEmptied(true)
                    emptyTextView.text = "You haven't added any favorite remedies yet! Start exploring to save some."
                } else {
                    onListEmptied(false)

                    for (document in result) {
                        val remedy = document.toObject(Remedy::class.java).copy(id = document.id)
                        favoriteRemedies.add(remedy)
                    }

                    adapter.notifyDataSetChanged()
                    Log.d(TAG, "Successfully loaded ${favoriteRemedies.size} favorites.")
                }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                emptyTextView.visibility = View.VISIBLE
                emptyTextView.text = "Error loading favorites: ${e.message}"
                Log.e(TAG, "Error fetching favorites", e)
                Toast.makeText(this, "Failed to load favorites.", Toast.LENGTH_SHORT).show()
            }
    }
}