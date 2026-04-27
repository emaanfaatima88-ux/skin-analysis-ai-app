package com.example.fypskinbuddy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class FavouritesAdapter(
    private val remediesList: MutableList<Remedy>,
    private val listener: FavoritesUpdateListener
) : RecyclerView.Adapter<FavouritesAdapter.RemedyViewHolder>() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    class RemedyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.tvRemedyName)
        val skinType: TextView = itemView.findViewById(R.id.tvSkinTypeTag)
        val removeIcon: ImageView = itemView.findViewById(R.id.ivRemoveFavorite)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RemedyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite_remedy, parent, false)
        return RemedyViewHolder(view)
    }

    override fun onBindViewHolder(holder: RemedyViewHolder, position: Int) {
        val remedy = remediesList[position]

        // Set Name
        holder.name.text = remedy.name

        // Set Skin Type with safety check
        val typeValue = if (remedy.skinType.isNotEmpty()) remedy.skinType else "General"
        holder.skinType.text = holder.itemView.context.getString(
            R.string.skin_type_format,
            typeValue
        )

        // Remove button logic
        holder.removeIcon.setOnClickListener {
            // Using bindingAdapterPosition is safer than 'position' during removals
            val currentPos = holder.bindingAdapterPosition
            if (currentPos != RecyclerView.NO_POSITION) {
                removeFavorite(remedy.id, currentPos, holder.itemView.context)
            }
        }

        // Navigate to details logic
        holder.itemView.setOnClickListener {
            listener.onRemedyClicked(remedy.id, remedy.name)
        }
    }

    override fun getItemCount(): Int = remediesList.size

    private fun removeFavorite(remedyId: String, position: Int, context: android.content.Context) {
        val userId = auth.currentUser?.uid ?: return

        db.collection("users").document(userId)
            .collection("favorites").document(remedyId)
            .delete()
            .addOnSuccessListener {
                if (position < remediesList.size) {
                    remediesList.removeAt(position)
                    notifyItemRemoved(position)
                    notifyItemRangeChanged(position, remediesList.size)

                    if (remediesList.isEmpty()) {
                        listener.onListEmptied(true)
                    }
                    Toast.makeText(context, "Removed from favorites", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}