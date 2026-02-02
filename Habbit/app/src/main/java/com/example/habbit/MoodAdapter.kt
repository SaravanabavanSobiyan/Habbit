package com.example.habbit.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R
import com.example.habbit.models.MoodEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoodAdapter(
    private var moodEntries: List<MoodEntry>,
    private val onShareMood: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    private val dateFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())

    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvEmoji: TextView = itemView.findViewById(R.id.tvEmoji)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvNote: TextView = itemView.findViewById(R.id.tvNote)
        private val btnShare: ImageButton = itemView.findViewById(R.id.btnShare)

        fun bind(entry: MoodEntry) {
            tvEmoji.text = entry.emoji
            tvDate.text = dateFormat.format(Date(entry.timestamp))
            tvNote.text = entry.note.ifEmpty { "No note" }

            btnShare.setOnClickListener {
                onShareMood(entry)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        holder.bind(moodEntries[position])
    }

    override fun getItemCount(): Int = moodEntries.size

    fun updateEntries(newEntries: List<MoodEntry>) {
        moodEntries = newEntries.sortedByDescending { it.timestamp }
        notifyDataSetChanged()
    }
}