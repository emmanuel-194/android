package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.WaterEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HydrationUiState(
    val currentIntakeMl: Int = 0,
    val goalMl: Int = 2000,
    val history: List<WaterEntry> = emptyList(),
    val showResetConfirmation: Boolean = false,
    val celebratedGoal: Boolean = false,
    val lastAddedAmount: Int = 0
) {
    val progress: Float
        get() = if (goalMl > 0) (currentIntakeMl.toFloat() / goalMl.toFloat()).coerceAtLeast(0f) else 0f

    val progressFraction: Float
        get() = progress.coerceIn(0f, 1f)

    val remainingMl: Int
        get() = (goalMl - currentIntakeMl).coerceAtLeast(0)

    val isGoalReached: Boolean
        get() = currentIntakeMl >= goalMl

    val percentage: Int
        get() = (progress * 100).toInt()

    val glassesCount: Int
        get() = currentIntakeMl / 250

    val totalGlasses: Int
        get() = goalMl / 250
}

class HydrationViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("hydration_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(HydrationUiState())
    val uiState: StateFlow<HydrationUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val savedDate = prefs.getString("last_date", "")

        if (savedDate != todayKey) {
            // New day: reset daily count
            prefs.edit()
                .putString("last_date", todayKey)
                .putInt("current_intake", 0)
                .putString("history_json", "[]")
                .apply()
            _uiState.value = HydrationUiState()
        } else {
            val intake = prefs.getInt("current_intake", 0)
            val historyJson = prefs.getString("history_json", "[]") ?: "[]"
            val historyList = mutableListOf<WaterEntry>()

            try {
                val jsonArray = JSONArray(historyJson)
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    historyList.add(
                        WaterEntry(
                            id = obj.getLong("id"),
                            amountMl = obj.getInt("amountMl"),
                            timestamp = obj.getLong("timestamp")
                        )
                    )
                }
            } catch (e: Exception) {
                // If corrupted, ignore
            }

            _uiState.update {
                it.copy(
                    currentIntakeMl = intake,
                    history = historyList,
                    celebratedGoal = intake >= 2000
                )
            }
        }
    }

    private fun saveData(intake: Int, history: List<WaterEntry>) {
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val jsonArray = JSONArray()
        history.forEach { entry ->
            val obj = JSONObject()
            obj.put("id", entry.id)
            obj.put("amountMl", entry.amountMl)
            obj.put("timestamp", entry.timestamp)
            jsonArray.put(obj)
        }

        prefs.edit()
            .putString("last_date", todayKey)
            .putInt("current_intake", intake)
            .putString("history_json", jsonArray.toString())
            .apply()
    }

    fun addWater(amountMl: Int = 250) {
        viewModelScope.launch {
            val newEntry = WaterEntry(amountMl = amountMl)
            _uiState.update { currentState ->
                val newIntake = currentState.currentIntakeMl + amountMl
                val newHistory = listOf(newEntry) + currentState.history
                saveData(newIntake, newHistory)

                currentState.copy(
                    currentIntakeMl = newIntake,
                    history = newHistory,
                    lastAddedAmount = amountMl,
                    celebratedGoal = newIntake >= currentState.goalMl
                )
            }
        }
    }

    fun reset() {
        viewModelScope.launch {
            saveData(0, emptyList())
            _uiState.update {
                it.copy(
                    currentIntakeMl = 0,
                    history = emptyList(),
                    showResetConfirmation = false,
                    celebratedGoal = false,
                    lastAddedAmount = 0
                )
            }
        }
    }

    fun deleteEntry(entry: WaterEntry) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                val newHistory = currentState.history.filter { it.id != entry.id }
                val newIntake = (currentState.currentIntakeMl - entry.amountMl).coerceAtLeast(0)
                saveData(newIntake, newHistory)
                currentState.copy(
                    currentIntakeMl = newIntake,
                    history = newHistory,
                    celebratedGoal = newIntake >= currentState.goalMl
                )
            }
        }
    }

    fun showResetConfirmation(show: Boolean) {
        _uiState.update { it.copy(showResetConfirmation = show) }
    }
}
