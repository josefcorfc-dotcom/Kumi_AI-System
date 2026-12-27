package com.example

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LogEntry(
    val timestamp: String,
    val message: String,
    val tone: LogTone
)

data class DeviceDiagnosticsState(
    val manufacturer: String = Build.MANUFACTURER.orEmpty().ifBlank { "Desconocido" },
    val model: String = Build.MODEL.orEmpty().ifBlank { "Desconocido" },
    val hardware: String = Build.HARDWARE.orEmpty().ifBlank { "N/D" },
    val board: String = Build.BOARD.orEmpty().ifBlank { "N/D" },
    val androidVersion: String = Build.VERSION.RELEASE.orEmpty().ifBlank { "N/D" },
    val sdkInt: Int = Build.VERSION.SDK_INT,
    val kernelVersion: String = System.getProperty("os.version") ?: "N/D",
    val batteryLevel: Int = -1,
    val isCharging: Boolean = false,
    val chargingSource: String = "Batería",
    val batteryTempC: Float? = null,
    val batteryVoltageMv: Int? = null,
    val lastScannedAt: String = "Sin escanear"
)

data class NeuroBinUiState(
    val selectedTab: Int = 0,
    val config: NeuroBINEngineConfig = NeuroBINEngineConfig(),
    val telemetry: NeuroBINBlockTelemetry = NeuroBINBlockTelemetry(),
    val logs: List<LogEntry> = emptyList(),
    val resonanceSamples: List<Float> = emptyList(),
    val latestFrequencyGhz: Float = 97.050f,
    val dynamoKeys: List<Int> = (0..9).toList(),
    val keypadSequence: String = "",
    val autoPermuteEnabled: Boolean = true,
    val vectorLengthM: Int = 1000,
    val recursionDepthN: Int = 4,
    val cantorResult: CantorHammingResult = NeuroBINGenerativeEngine().evaluateCantorBounds(1000, 4),
    val localSha256Digest: String? = null,
    val digestTimestamp: String? = null,
    val diagnostics: DeviceDiagnosticsState = DeviceDiagnosticsState(),
    val diagnosticPassCount: Int = 0
)

class NeuroBinViewModel : ViewModel() {
    val engine = NeuroBINGenerativeEngine()

    private val _uiState = MutableStateFlow(
        NeuroBinUiState(
            config = engine.config,
            telemetry = engine.telemetry,
            resonanceSamples = (0 until 28).map { engine.sampleResonanceGhz(it) },
            latestFrequencyGhz = engine.sampleResonanceGhz(27),
            cantorResult = engine.evaluateCantorBounds(1000, 4)
        )
    )
    val uiState: StateFlow<NeuroBinUiState> = _uiState.asStateFlow()

    private var sampleCounter = 28

    init {
        startBootSequence()
        startResonanceLoop()
    }

    private fun startBootSequence() {
        viewModelScope.launch {
            val bootMessages = engine.buildInitialBootLogs()
            for ((msg, tone) in bootMessages) {
                appendLog(msg, tone)
                delay(180L)
            }
        }
    }

    private fun startResonanceLoop() {
        viewModelScope.launch {
            var tick = 0
            while (true) {
                delay(1500L)
                tick++
                val nextVal = engine.sampleResonanceGhz(sampleCounter++)
                _uiState.update { state ->
                    val updatedSeries = (state.resonanceSamples.drop(1) + nextVal)
                    val nextKeys = if (state.autoPermuteEnabled && tick % 4 == 0) {
                        engine.permuteDynamoKeypad()
                    } else {
                        state.dynamoKeys
                    }
                    state.copy(
                        resonanceSamples = updatedSeries,
                        latestFrequencyGhz = nextVal,
                        dynamoKeys = nextKeys
                    )
                }
            }
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index.coerceIn(0, 4)) }
    }

    fun appendLog(message: String, tone: LogTone = LogTone.NEUTRAL) {
        val entry = LogEntry(
            timestamp = formatCurrentTime(),
            message = message,
            tone = tone
        )
        _uiState.update { state ->
            state.copy(logs = (state.logs + entry).takeLast(80))
        }
    }

    fun clearLogs() {
        _uiState.update { it.copy(logs = emptyList()) }
        appendLog("Log reiniciado · ${engine.config.nodeId} (${engine.config.version})", LogTone.CYAN)
    }

    fun scrambleKeypad() {
        val shuffled = engine.permuteDynamoKeypad()
        _uiState.update { it.copy(dynamoKeys = shuffled) }
        appendLog("Teclado Dinamo permutado: [${shuffled.joinToString(",")}]", LogTone.VIOLET)
    }

    fun toggleAutoPermute(enabled: Boolean) {
        _uiState.update { it.copy(autoPermuteEnabled = enabled) }
    }

    fun pressDynamoDigit(digit: Int) {
        _uiState.update { state ->
            if (state.keypadSequence.length >= 12) return@update state
            state.copy(keypadSequence = state.keypadSequence + digit.toString())
        }
    }

    fun clearKeypadSequence() {
        _uiState.update { it.copy(keypadSequence = "") }
    }

    fun updateCantorParams(vectorLengthM: Int, recursionDepthN: Int) {
        val result = engine.evaluateCantorBounds(vectorLengthM, recursionDepthN)
        _uiState.update {
            it.copy(
                vectorLengthM = result.vectorLengthM,
                recursionDepthN = result.recursionDepthN,
                cantorResult = result
            )
        }
    }

    fun generateLocalDigest() {
        val hash = engine.computeLocalConfigDigest()
        val time = formatCurrentTime()
        _uiState.update {
            it.copy(
                localSha256Digest = hash,
                digestTimestamp = time
            )
        }
        appendLog("SHA-256 local del bloque ${engine.config.version}: ${hash.take(16)}…", LogTone.EMERALD)
    }

    fun refreshDiagnostics(context: Context) {
        val appContext = context.applicationContext
        val batteryManager = appContext.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val intent = appContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

        val capacityFromManager = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val computedBattery = when {
            capacityFromManager in 0..100 -> capacityFromManager
            level >= 0 && scale > 0 -> ((level * 100f) / scale).toInt()
            else -> -1
        }

        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val source = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "Adaptador AC"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Inalámbrica"
            else -> "Batería interna"
        }
        val rawTemp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE) ?: Int.MIN_VALUE
        val tempC = if (rawTemp != Int.MIN_VALUE && rawTemp > 0) rawTemp / 10f else null
        val rawVoltage = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
        val voltageMv = if (rawVoltage > 0) rawVoltage else null

        val scanTime = formatCurrentTime()
        _uiState.update { state ->
            state.copy(
                diagnostics = DeviceDiagnosticsState(
                    manufacturer = Build.MANUFACTURER.orEmpty().ifBlank { "Desconocido" },
                    model = Build.MODEL.orEmpty().ifBlank { "Desconocido" },
                    hardware = Build.HARDWARE.orEmpty().ifBlank { "N/D" },
                    board = Build.BOARD.orEmpty().ifBlank { "N/D" },
                    androidVersion = Build.VERSION.RELEASE.orEmpty().ifBlank { "N/D" },
                    sdkInt = Build.VERSION.SDK_INT,
                    kernelVersion = System.getProperty("os.version") ?: "N/D",
                    batteryLevel = computedBattery,
                    isCharging = isCharging,
                    chargingSource = source,
                    batteryTempC = tempC,
                    batteryVoltageMv = voltageMv,
                    lastScannedAt = scanTime
                ),
                diagnosticPassCount = state.diagnosticPassCount + 1
            )
        }
        appendLog(
            "Diagnóstico local: ${Build.MODEL} | Android ${Build.VERSION.RELEASE} | Batería ${if (computedBattery >= 0) "$computedBattery%" else "N/D"}",
            LogTone.CYAN
        )
    }

    private fun formatCurrentTime(): String =
        SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(Date())
}
