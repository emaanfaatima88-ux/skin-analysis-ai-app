package com.example.fypskinbuddy

// Do NOT import com.google.firebase.Timestamp
// We are using Long to match the data saved by System.currentTimeMillis()

data class Remedy(
    val id: String = "",
    val name: String = "",
    val skinType: String = "",
    val createdAt: Long? = null // This type must be Long
)