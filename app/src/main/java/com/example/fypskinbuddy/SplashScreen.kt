package com.example.fypskinbuddy

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SplashScreen : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)

        val logo = findViewById<ImageView>(R.id.imgLogo)
        val appName = findViewById<TextView>(R.id.tvAppName)
        val poweredBy = findViewById<TextView>(R.id.tvPoweredBy)

        // --- Prepare Initial State (Hidden and shifted down) ---
        logo.alpha = 0f
        logo.scaleX = 0.6f
        logo.scaleY = 0.6f
        logo.translationY = 100f

        appName.alpha = 0f
        appName.translationY = 50f

        poweredBy.alpha = 0f

        // --- Start Smooth Animations ---

        // 1. Logo Animation: Fades in, scales up, and moves up simultaneously
        logo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .translationY(0f)
            .setDuration(1200)
            .setInterpolator(OvershootInterpolator(1.5f)) // The "bounce" effect
            .start()

        // 2. App Name Animation: Starts slightly after the logo
        appName.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(1000)
            .setStartDelay(400) // Delay makes it feel more natural
            .start()

        // 3. Powered By text: Simple fade at the very end
        poweredBy.animate()
            .alpha(1f)
            .setDuration(800)
            .setStartDelay(1000)
            .start()

        // --- Transition to next screen ---
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, WelcomeActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 3500) // Slightly longer to appreciate the smooth movement
    }
}