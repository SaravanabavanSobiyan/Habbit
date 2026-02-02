package com.example.habbit.fragments

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import androidx.fragment.app.Fragment
import com.example.habbit.R
import com.example.habbit.utils.NotificationHelper
import com.example.habbit.utils.PreferenceManager
import com.google.android.material.button.MaterialButton
import com.example.habbit.models.MoodEntry
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import java.util.Calendar

class SettingsFragment : Fragment(), SensorEventListener {

    private lateinit var preferenceManager: PreferenceManager
    private lateinit var switchReminder: SwitchMaterial
    private lateinit var etInterval: TextInputEditText
    private lateinit var switchStepCounter: SwitchMaterial
    private lateinit var switchShakeDetection: SwitchMaterial

    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var stepCounter: Sensor? = null
    private var lastStepCount = 0
    private var lastShakeTime: Long = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)
        preferenceManager = PreferenceManager(requireContext())
        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        initViews(view)
        loadSettings()
        return view
    }

    private fun initViews(view: View) {
        switchReminder = view.findViewById(R.id.switchReminder)
        etInterval = view.findViewById(R.id.etInterval)
        switchStepCounter = view.findViewById(R.id.switchStepCounter)
        switchShakeDetection = view.findViewById(R.id.switchShakeDetection)
        val btnExportData: MaterialButton = view.findViewById(R.id.btnExportData)
        val btnClearData: MaterialButton = view.findViewById(R.id.btnClearData)

        switchReminder.setOnCheckedChangeListener { _, isChecked ->
            preferenceManager.setReminderEnabled(isChecked)
            if (isChecked) {
                setupWaterReminder()
            } else {
                cancelWaterReminder()
            }
        }

        etInterval.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val interval = etInterval.text.toString().toIntOrNull() ?: 120
                preferenceManager.setReminderInterval(interval)
                if (switchReminder.isChecked) {
                    setupWaterReminder()
                }
            }
        }
        switchStepCounter.setOnCheckedChangeListener { _, isChecked ->
            preferenceManager.setStepCounterEnabled(isChecked)
            setupStepCounter(isChecked)
        }

        switchShakeDetection.setOnCheckedChangeListener { _, isChecked ->
            preferenceManager.setShakeDetectionEnabled(isChecked)
            setupShakeDetection(isChecked)
        }

        btnExportData.setOnClickListener {
            showExportDialog()
        }

        btnClearData.setOnClickListener {
            showClearDataDialog()
        }
    }

    private fun loadSettings() {
        switchReminder.isChecked = preferenceManager.isReminderEnabled()
        etInterval.setText(preferenceManager.getReminderInterval().toString())
        switchStepCounter.isChecked = preferenceManager.isStepCounterEnabled()
        switchShakeDetection.isChecked = preferenceManager.isShakeDetectionEnabled()

        // Setup sensors based on saved state
        setupStepCounter(switchStepCounter.isChecked)
        setupShakeDetection(switchShakeDetection.isChecked)
    }

    private fun setupWaterReminder() {
        val interval = preferenceManager.getReminderInterval()
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(requireContext(), NotificationHelper::class.java).apply {
            action = "WATER_REMINDER"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Cancel existing alarm
        alarmManager.cancel(pendingIntent)

        if (preferenceManager.isReminderEnabled()) {
            // Set repeating alarm
            val triggerTime = System.currentTimeMillis() + (interval * 60 * 1000)
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                (interval * 60 * 1000).toLong(),
                pendingIntent
            )
        }
    }

    private fun cancelWaterReminder() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), NotificationHelper::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun setupStepCounter(enabled: Boolean) {
        stepCounter = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (enabled && stepCounter != null) {
            sensorManager?.registerListener(this, stepCounter, SensorManager.SENSOR_DELAY_NORMAL)
        } else {
            sensorManager?.unregisterListener(this)
        }
    }

    private fun setupShakeDetection(enabled: Boolean) {
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (enabled && accelerometer != null) {
            sensorManager?.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL)
        } else {
            sensorManager?.unregisterListener(this)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            when (event.sensor.type) {
                Sensor.TYPE_STEP_COUNTER -> {
                    val steps = event.values[0].toInt()
                    // Simple step counting logic
                    if (lastStepCount == 0) {
                        lastStepCount = steps
                    }
                    val newSteps = steps - lastStepCount
                    preferenceManager.setStepsToday(newSteps)
                }
                Sensor.TYPE_ACCELEROMETER -> {
                    detectShake(event)
                }
            }
        }
    }

    private fun detectShake(event: SensorEvent) {
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val acceleration = Math.sqrt((x * x + y * y + z * z).toDouble()) - SensorManager.GRAVITY_EARTH
        val shakeThreshold = 2.0

        if (acceleration > shakeThreshold) {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastShakeTime > 1000) { // Prevent multiple shakes in short time
                lastShakeTime = currentTime
                // Quick mood entry on shake
                showQuickMoodDialog()
            }
        }
    }

    private fun showQuickMoodDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Quick Mood Entry")
            .setMessage("You shook your phone! How are you feeling?")
            .setPositiveButton("Happy 😊") { dialog, _ ->
                saveQuickMood("😊", "Quick entry - Shake detected")
                dialog.dismiss()
            }
            .setNegativeButton("Stressed 😠") { dialog, _ ->
                saveQuickMood("😠", "Quick entry - Shake detected")
                dialog.dismiss()
            }
            .setNeutralButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun saveQuickMood(emoji: String, note: String) {
        val moodEntry = MoodEntry(emoji = emoji, note = note)
        val currentEntries = preferenceManager.getMoodEntries().toMutableList()
        currentEntries.add(0, moodEntry)
        preferenceManager.saveMoodEntries(currentEntries)
    }

    private fun showExportDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Export Data")
            .setMessage("This feature would export your wellness data to a file. (Implementation details would depend on specific requirements)")
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showClearDataDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Clear All Data")
            .setMessage("Are you sure you want to clear all your wellness data? This action cannot be undone.")
            .setPositiveButton("Clear") { dialog, _ ->
                preferenceManager.clearAllData()
                dialog.dismiss()
                requireActivity().recreate() // Refresh the app
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed for this implementation
    }

    override fun onPause() {
        super.onPause()
        sensorManager?.unregisterListener(this)
    }

    override fun onResume() {
        super.onResume()
        // Re-register sensors based on settings
        if (preferenceManager.isStepCounterEnabled()) {
            setupStepCounter(true)
        }
        if (preferenceManager.isShakeDetectionEnabled()) {
            setupShakeDetection(true)
        }
    }
}