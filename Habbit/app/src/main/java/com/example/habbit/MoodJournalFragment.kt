package com.example.habbit.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R
import com.example.habbit.adapters.MoodAdapter
import com.example.habbit.models.MoodEntry
import com.example.habbit.utils.PreferenceManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class MoodJournalFragment : Fragment() {

    private fun setupEmojiSelector(emojiContainer: ViewGroup) {
        val emojis = listOf("😊", "😄", "😢", "😠", "😐", "😴")
        emojis.forEach { emoji ->
            val textView = TextView(requireContext()).apply {
                text = emoji
                textSize = 32f
                setPadding(32, 16, 32, 16)
                setOnClickListener {
                    selectedEmoji = emoji
                    // Highlight selected emoji
                    for (i in 0 until emojiContainer.childCount) {
                        val child = emojiContainer.getChildAt(i) as TextView
                        child.background = if (child.text == emoji) {
                            ContextCompat.getDrawable(requireContext(), R.drawable.emoji_selected_bg)
                        } else {
                            null
                        }
                    }
                }
            }
            emojiContainer.addView(textView)
        }
    }

    private lateinit var preferenceManager: PreferenceManager
    private lateinit var moodAdapter: MoodAdapter
    private lateinit var etMoodNote: TextInputEditText
    private val moodEntries = mutableListOf<MoodEntry>()
    private var selectedEmoji: String = "😊"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mood_journal, container, false)
        preferenceManager = PreferenceManager(requireContext())
        initViews(view)
        loadMoodEntries()
        return view
    }

    private fun initViews(view: View) {
        etMoodNote = view.findViewById(R.id.etMoodNote)
        val rvMoodHistory: RecyclerView = view.findViewById(R.id.rvMoodHistory)
        val btnSaveMood: MaterialButton = view.findViewById(R.id.btnSaveMood)
        val emojiContainer: ViewGroup = view.findViewById(R.id.emojiContainer)

        // Setup emoji selector
        val emojis = listOf("😊", "😄", "😢", "😠", "😐", "😴")
        emojis.forEach { emoji ->
            val textView = TextView(requireContext()).apply {
                text = emoji
                textSize = 32f
                setPadding(16, 8, 16, 8)
                setOnClickListener {
                    selectedEmoji = emoji
                    // Highlight selected emoji
                    for (i in 0 until emojiContainer.childCount) {
                        val child = emojiContainer.getChildAt(i) as TextView
                        child.setBackgroundResource(
                            if (child.text == emoji) R.drawable.emoji_selected_bg
                            else android.R.color.transparent
                        )
                    }
                }
            }
            emojiContainer.addView(textView)
        }

        moodAdapter = MoodAdapter(moodEntries) { moodEntry ->
            shareMood(moodEntry)
        }

        rvMoodHistory.layoutManager = LinearLayoutManager(requireContext())
        rvMoodHistory.adapter = moodAdapter

        btnSaveMood.setOnClickListener {
            saveMoodEntry()
        }
    }

    private fun saveMoodEntry() {
        val note = etMoodNote.text.toString().trim()
        val moodEntry = MoodEntry(
            emoji = selectedEmoji,
            note = note
        )

        moodEntries.add(0, moodEntry)
        saveMoodEntries()
        updateMoodEntriesList()

        // Reset form
        etMoodNote.text?.clear()
        selectedEmoji = "😊"
    }

    private fun shareMood(moodEntry: MoodEntry) {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "My mood today: ${moodEntry.emoji} - ${moodEntry.note}")
        }
        startActivity(Intent.createChooser(shareIntent, "Share your mood"))
    }

    private fun loadMoodEntries() {
        moodEntries.clear()
        moodEntries.addAll(preferenceManager.getMoodEntries())
        updateMoodEntriesList()
    }

    private fun saveMoodEntries() {
        preferenceManager.saveMoodEntries(moodEntries)
    }

    private fun updateMoodEntriesList() {
        moodAdapter.updateEntries(moodEntries)
    }
}