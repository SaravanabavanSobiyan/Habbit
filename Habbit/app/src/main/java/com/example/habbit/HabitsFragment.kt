package com.example.habbit.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R
import com.example.habbit.adapters.HabitAdapter
import com.example.habbit.models.Habit
import com.example.habbit.utils.PreferenceManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class HabitsFragment : Fragment() {

    private lateinit var preferenceManager: PreferenceManager
    private lateinit var habitAdapter: HabitAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var tvProgress: TextView
    private val habits = mutableListOf<Habit>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_habbits, container, false)
        preferenceManager = PreferenceManager(requireContext())
        initViews(view)
        loadHabits()
        return view
    }

    private fun initViews(view: View) {
        progressBar = view.findViewById(R.id.progressBar)
        tvProgress = view.findViewById(R.id.tvProgress)
        val rvHabits: RecyclerView = view.findViewById(R.id.rvHabits)
        val btnAddHabit: MaterialButton = view.findViewById(R.id.btnAddHabit)

        habitAdapter = HabitAdapter(
            habits,
            onHabitChecked = { habit, isChecked ->
                habit.isCompleted = isChecked
                saveHabits()
                updateProgress()
            },
            onHabitEdit = { habit ->
                showAddEditHabitDialog(habit)
            },
            onHabitDelete = { habit ->
                showDeleteConfirmationDialog(habit)
            }
        )

        rvHabits.layoutManager = LinearLayoutManager(requireContext())
        rvHabits.adapter = habitAdapter

        btnAddHabit.setOnClickListener {
            showAddEditHabitDialog()
        }
    }

    fun showAddHabitDialog() {
        showAddEditHabitDialog(null)
    }

    private fun showAddEditHabitDialog(habit: Habit? = null) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dailog_add_habbit, null)
        val etHabitName: EditText = dialogView.findViewById(R.id.etHabitName)
        val etHabitDescription: EditText = dialogView.findViewById(R.id.etHabitDescription)

        habit?.let {
            etHabitName.setText(it.name)
            etHabitDescription.setText(it.description)
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setTitle(if (habit == null) "Add New Habit" else "Edit Habit")
            .setPositiveButton("Save") { dialog, _ ->
                val name = etHabitName.text.toString().trim()
                if (name.isNotEmpty()) {
                    if (habit == null) {
                        // Add new habit
                        val newHabit = Habit(
                            name = name,
                            description = etHabitDescription.text.toString().trim(),
                            targetTime = "Daily"
                        )
                        habits.add(newHabit)
                    } else {
                        // Edit existing habit
                        habit.name = name
                        habit.description = etHabitDescription.text.toString().trim()
                    }
                    saveHabits()
                    updateHabitsList()
                    updateProgress()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        dialog.show()
    }

    private fun showDeleteConfirmationDialog(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '${habit.name}'?")
            .setPositiveButton("Delete") { dialog, _ ->
                habits.remove(habit)
                saveHabits()
                updateHabitsList()
                updateProgress()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun loadHabits() {
        habits.clear()
        habits.addAll(preferenceManager.getHabits())
        updateHabitsList()
        updateProgress()
    }

    private fun saveHabits() {
        preferenceManager.saveHabits(habits)
    }

    private fun updateHabitsList() {
        habitAdapter.updateHabits(habits)
    }

    private fun updateProgress() {
        val completedCount = habits.count { it.isCompleted }
        val totalCount = habits.size
        val progress = if (totalCount > 0) (completedCount * 100) / totalCount else 0

        progressBar.progress = progress
        tvProgress.text = "$progress% Complete ($completedCount/$totalCount)"
    }
}