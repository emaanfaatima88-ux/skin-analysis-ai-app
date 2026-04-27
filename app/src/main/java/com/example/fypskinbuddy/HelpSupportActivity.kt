package com.example.fypskinbuddy

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class HelpSupportActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_help_support)

        // Back Button
        findViewById<ImageView>(R.id.backButton).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Setup FAQ Toggles
        setupFaq(R.id.faqCard1, R.id.answer1, R.id.arrow1)
        setupFaq(R.id.faqCard2, R.id.answer2, R.id.arrow2)
        setupFaq(R.id.faqCard3, R.id.answer3, R.id.arrow3)
        setupFaq(R.id.faqCard4, R.id.answer4, R.id.arrow4)

        // Email Support Button
        findViewById<Button>(R.id.btnEmailSupport).setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:support@skinbuddy.com")
                putExtra(Intent.EXTRA_SUBJECT, "SkinBuddy App Support")
            }
            try {
                startActivity(Intent.createChooser(intent, "Choose Email App"))
            } catch (e: Exception) {
                Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupFaq(cardId: Int, answerId: Int, arrowId: Int) {
        val card = findViewById<MaterialCardView>(cardId)
        val answer = findViewById<TextView>(answerId)
        val arrow = findViewById<ImageView>(arrowId)

        card.setOnClickListener {
            val isVisible = answer.visibility == View.VISIBLE

            // Animation for smooth expanding/collapsing
            TransitionManager.beginDelayedTransition(card.parent as ViewGroup, AutoTransition())

            if (isVisible) {
                answer.visibility = View.GONE
                arrow.setImageResource(R.drawable.drop_down)
            } else {
                answer.visibility = View.VISIBLE
                arrow.setImageResource(R.drawable.drop_up)
            }
        }
    }
}