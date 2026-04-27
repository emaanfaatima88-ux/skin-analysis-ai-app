package com.example.fypskinbuddy
interface FavoritesUpdateListener {
    fun onListEmptied(isEmpty: Boolean)
    fun onRemedyClicked(remedyId: String, remedyName: String)
}