package com.example.fypskinbuddy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import io.noties.markwon.Markwon

class ChatAdapter(private val messages: List<ChatMessage>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val VIEW_TYPE_USER = 1
    private val VIEW_TYPE_BOT = 2

    // Markwon instance to render Markdown (bold, lists, etc.)
    private lateinit var markwon: Markwon

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isUser) VIEW_TYPE_USER else VIEW_TYPE_BOT
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        // Initialize Markwon using the RecyclerView's context
        markwon = Markwon.create(recyclerView.context)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_USER) {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_user, parent, false)
            UserViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_bot, parent, false)
            BotViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        if (holder is UserViewHolder) {
            holder.bind(message.text)
        } else if (holder is BotViewHolder) {
            holder.bind(message.text)
        }
    }

    override fun getItemCount() = messages.size

    inner class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val txt: TextView = view.findViewById(R.id.txtMessage)
        fun bind(text: String) {
            txt.text = text
        }
    }

    inner class BotViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val txt: TextView = view.findViewById(R.id.txtMessage)
        fun bind(text: String) {
            // This line converts **text** into Bold text and removes the asterisks
            markwon.setMarkdown(txt, text)
        }
    }
}