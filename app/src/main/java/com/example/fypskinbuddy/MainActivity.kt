package com.example.fypskinbuddy

import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.VideoView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val videoView = findViewById<VideoView>(R.id.videoView)
        val navBtn = findViewById<LinearLayout>(R.id.navigation_bar)

        val videoPath = "android.resource://${packageName}/${R.raw.intro}"
        val uri = Uri.parse(videoPath)

        videoView.setVideoURI(uri)
        videoView.start()

        // Loop video
        videoView.setOnCompletionListener {
            videoView.start()
        }

        // Next screen
        navBtn.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}
