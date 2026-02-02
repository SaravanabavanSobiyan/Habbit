package com.example.habbit.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.habbit.R
import com.example.habbit.models.Habit

class HabitAdapter(
    private var habits: List<Habit>,
    private val onHabitChecked: (Habit, Boolean) -> Unit,
    private val onHabitEdit: (Habit) -> Unit,
    private val onHabitDelete: (Habit) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cbCompleted: CheckBox = itemView.findViewById(R.id.cbCompleted)
        private val tvHabitName: TextView = itemView.findViewById(R.id.tvHabitName)
        private val tvHabitTime: TextView = itemView.findViewById(R.id.tvHabitTime)
        private val btnEdit: ImageButton = itemView.findViewById(R.id.btnEdit)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)

        fun bind(habit: Habit) {
            tvHabitName.text = habit.name
            tvHabitTime.text = habit.targetTime
            cbCompleted.isChecked = habit.isCompleted

            cbCompleted.setOnCheckedChangeListener { _, isChecked ->
                onHabitChecked(habit, isChecked)
            }

            btnEdit.setOnClickListener {
                onHabitEdit(habit)
            }

            btnDelete.setOnClickListener {
                onHabitDelete(habit)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habbit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(habits[position])
    }

    override fun getItemCount(): Int = habits.size

    fun updateHabits(newHabits: List<Habit>) {
        habits = newHabits
        notifyDataSetChanged()
    }
}