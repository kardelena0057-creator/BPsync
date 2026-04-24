package com.example.finalapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalapp.data.model.PulseDataPoint
import com.example.finalapp.data.repository.PulseRepository
import com.example.finalapp.data.repository.Reading
import com.example.finalapp.data.repository.ReadingRepository
import com.example.finalapp.data.repository.RepositoryResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PulseUiState(
    val currentBpm: Int = 0,
    val restingHr: Int = 0,
    val minHr: Int = 0,
    val avgHr: Int = 0,
    val maxHr: Int = 0,
    val statusLabel: String = "Waiting",
    val pattern24h: List<PulseDataPoint> = emptyList(),
    val ecgWaveformPoints: List<Float> = emptyList(),
    val backendMessage: String? = null,
    val isMonitoring: Boolean = true,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class PulseViewModel(
    private val repository: PulseRepository = PulseRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PulseUiState())
    val uiState: StateFlow<PulseUiState> = _uiState.asStateFlow()

    init {
        startPolling()
        observeNewReadings()
    }

    fun toggleMonitoring() {
        val currentState = _uiState.value.isMonitoring
        _uiState.update { it.copy(isMonitoring = !currentState) }
    }

    private fun startPolling() {
        viewModelScope.launch {
            while (isActive) {
                if (_uiState.value.isMonitoring) {
                    fetchPulseData()
                }
                delay(3000)
            }
        }
    }

    private fun observeNewReadings() {
        viewModelScope.launch {
            var previousSignature: String? = null
            ReadingRepository.readings.collectLatest { readings ->
                val latest = readings.firstOrNull()
                applyReadingFallback(latest)

                val currentSignature = latest?.let {
                    "${it.id}:${it.timestamp}:${it.systolic}:${it.diastolic}:${it.pulse}"
                } ?: "empty:${readings.size}"

                if (previousSignature != null && currentSignature != previousSignature) {
                    fetchPulseData()
                }
                previousSignature = currentSignature
            }
        }
    }

    private fun applyReadingFallback(latest: Reading?) {
        val latestPulse = latest?.pulse?.toIntOrNull()?.takeIf { it > 0 } ?: return
        _uiState.update { current ->
            current.copy(
                currentBpm = current.currentBpm.takeIf { it > 0 } ?: latestPulse,
                restingHr = current.restingHr.takeIf { it > 0 } ?: latestPulse,
                minHr = current.minHr.takeIf { it > 0 } ?: latestPulse,
                avgHr = current.avgHr.takeIf { it > 0 } ?: latestPulse,
                maxHr = current.maxHr.takeIf { it > 0 } ?: latestPulse,
                statusLabel = when {
                    current.statusLabel !in setOf("Waiting", "No Data") -> current.statusLabel
                    latestPulse < 60 -> "Bradycardia"
                    latestPulse > 100 -> "Tachycardia"
                    else -> "Normal"
                }
            )
        }
    }

    private fun fetchPulseData() {
        viewModelScope.launch {
            if (_uiState.value.ecgWaveformPoints.isEmpty()) {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            when (val result = repository.fetchPulseData()) {
                is RepositoryResult.Success -> {
                    _uiState.update {
                        it.copy(
                            currentBpm = result.data.currentBpm,
                            restingHr = result.data.restingHr,
                            minHr = result.data.minHr,
                            avgHr = result.data.avgHr,
                            maxHr = result.data.maxHr,
                            statusLabel = result.data.statusLabel,
                            pattern24h = result.data.pattern24h,
                            ecgWaveformPoints = result.data.ecgWaveformPoints,
                            backendMessage = result.data.message,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                is RepositoryResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = if (it.ecgWaveformPoints.isEmpty()) result.message else it.errorMessage
                        )
                    }
                }
            }
        }
    }
}
