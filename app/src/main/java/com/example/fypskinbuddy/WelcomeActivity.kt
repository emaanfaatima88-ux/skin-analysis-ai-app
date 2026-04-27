package com.example.fypskinbuddy

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

class WelcomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        val btnGetStarted = findViewById<FrameLayout>(R.id.btnGetStarted)

        // Add the Touch Listener for the animation
        btnGetStarted.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    // Shrink slightly when pressed
                    view.animate()
                        .scaleX(0.92f)
                        .scaleY(0.92f)
                        .setDuration(150)
                        .setInterpolator(OvershootInterpolator())
                        .start()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    // Return to original size when released
                    view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(150)
                        .setInterpolator(OvershootInterpolator())
                        .start()

                    // If it was a clean "Up" action, trigger the navigation
                    if (event.action == MotionEvent.ACTION_UP) {
                        navigateToLogin()
                    }
                }
            }
            true // Tells Android we handled the touch
        }
    }

    private fun navigateToLogin() {
        try {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            // Slide animation between screens
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}