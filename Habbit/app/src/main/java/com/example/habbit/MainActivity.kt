package com.example.habbit

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.habbit.databinding.ActivityMainBinding
import com.example.habbit.fragments.HabitsFragment
import com.example.habbit.fragments.MoodJournalFragment
import com.example.habbit.fragments.SettingsFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        setupBottomNavigation()
        setupFloatingActionButton()

        // Load default fragment
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HabitsFragment())
                .commit()
            binding.bottomNavigation.selectedItemId = R.id.nav_habits
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_habits -> {
                    replaceFragment(HabitsFragment())
                    updateToolbarTitle("Habits Tracker")
                    true
                }
                R.id.nav_mood -> {
                    replaceFragment(MoodJournalFragment())
                    updateToolbarTitle("Mood Journal")
                    true
                }
                R.id.nav_settings -> {
                    replaceFragment(SettingsFragment())
                    updateToolbarTitle("Settings")
                    true
                }
                else -> false
            }
        }
    }

    private fun setupFloatingActionButton() {
        binding.fabQuickAction.setOnClickListener {
            showQuickActionDialog()
        }
    }

    private fun showQuickActionDialog() {
        val options = arrayOf("Add New Habit", "Quick Mood Entry", "Log Water Intake")

        MaterialAlertDialogBuilder(this)
            .setTitle("Quick Action")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> addNewHabit()
                    1 -> quickMoodEntry()
                    2 -> logWaterIntake()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun addNewHabit() {
        // Navigate to habits fragment and trigger add habit
        binding.bottomNavigation.selectedItemId = R.id.nav_habits
        (supportFragmentManager.findFragmentById(R.id.fragment_container) as? HabitsFragment)?.showAddHabitDialog()
    }

    private fun quickMoodEntry() {
        // Navigate to mood fragment
        binding.bottomNavigation.selectedItemId = R.id.nav_mood
    }

    private fun logWaterIntake() {
        // Show water intake dialog
        MaterialAlertDialogBuilder(this)
            .setTitle("💧 Water Intake")
            .setMessage("Great! You drank a glass of water. Stay hydrated!")
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    private fun updateToolbarTitle(title: String) {
        supportActionBar?.title = title
    }
}