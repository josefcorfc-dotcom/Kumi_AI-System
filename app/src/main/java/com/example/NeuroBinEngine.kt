package com.example

import java.math.BigInteger
import java.security.MessageDigest
import kotlin.math.floor
import kotlin.math.sin

/**
 * Immutable configuration snapshot for NeuroBIN ALEPH-Σ v28.3.1-OMEGA.
 * Note: Reference identifiers and endpoints are user-declared metadata records
 * and do not establish institutional affiliation or external certification.
 */
data class NeuroBINEngineConfig(
    val engineName: String = "NeuroBIN ALEPH-Σ",
    val version: String = "v28.3.1-OMEGA",
    val namespace: String = "ℵ₁",
    val nodeId: String = "SQ-3000_G6",
    val nodeAlias: String = "MX-SQ-3000",
    val operatorName: String = "JOSÉ FRANCISCO CANTORIANO LEYVA",
    val operatorRfc: String = "CALF8712186T5",
    val custodySeal: String = "AEA-LOCKED-512-CANTOR-V25",
    val orcidUrl: String = "https://orcid.org/0009-0007-6963-1205",
    val firebaseProjectId: String = "cantoriano-leyvajf",
    val firebaseAppId: String = "1:393021262209:web:77d45e9ade3a21864d0080",
    val gcsCustodyBucket: String = "gs://kumi-ghost-alef-g6-000155",
    val declaredReferenceEndpoint: String = "satappmx.movil@sat.gob.mx",
    val wssEndpoint: String = "wss://api.neurospark.inc/ws/kumi-stream",
    val frequencyGhz: Double = 97.050,
    val pulseSignature: String = "Na_K_97.050GHz_VIVA",
    val cipherLabel: String = "AES-256 (AEA-LOCKED-512)",
    val postQuantumLabel: String = "ML-KEM-1024_Σ",
    val folioId: String = "KUMI-CALF-871218-6T5-2026"
)

/**
 * Registered telemetry block values for NEUROBIN ALEPH-Σ v28.3.1-OMEGA.
 * Values reflect the user-registered configuration block rather than live network probes.
 */
data class NeuroBINBlockTelemetry(
    val srtPacketLossPercent: String = "0.0000%",
    val srtIntegrityLabel: String = "100% INTEGRITY",
    val arqState: String = "ARQ nominal",
    val rtmLatencyMs: Float = 2.1f,
    val e2eLatencyMs: Float = 4.8f,
    val l2BufferPercent: Float = 14.2f,
    val l2BufferPrimarySpec: String = "14.2 / 100 MB Ring",
    val l2BufferDiagSpec: String = "512 MB Ring Buffer (ℵ₁)",
    val overflowRiskPercent: String = "0.00%",
    val pcmJitterLabel: String = "< 0.11 ms",
    val phaseDriftMs: Float = 0.11f,
    val alephCoherencePercent: Int = 100,
    val cipherSpec: String = "AES-256 (AEA-LOCKED-512)",
    val hThreshold: Double = 0.9998,
    val epsilonThreshold: Double = 0.9940
)

/**
 * Deterministic finite Cantor construction and Hamming similarity bounds.
 * Link condition: β = 1 - d/m >= t  <=>  d <= floor(m * (1 - t)).
 */
data class CantorHammingResult(
    val vectorLengthM: Int,
    val recursionDepthN: Int,
    val hThreshold: Double,
    val epsilonThreshold: Double,
    val maxDiscrepanciesH: Int,
    val maxDiscrepanciesEpsilon: Int,
    val intervalCount: Long,
    val intervalDenominator: BigInteger,
    val differentiatesCoreAndEpsilon: Boolean
)

/**
 * Engine orchestrating v28.3.1-OMEGA configuration, Cantor-Hamming bounds,
 * resonance waveform synthesis around 97.050 GHz, and local SHA-256 payload digests.
 */
class NeuroBINGenerativeEngine(
    val config: NeuroBINEngineConfig = NeuroBINEngineConfig(),
    val telemetry: NeuroBINBlockTelemetry = NeuroBINBlockTelemetry()
) {
    /**
     * Computes exact integer Hamming discrepancy bounds and Cantor finite interval geometry.
     */
    fun evaluateCantorBounds(
        vectorLengthM: Int,
        recursionDepthN: Int,
        hThreshold: Double = telemetry.hThreshold,
        epsilonThreshold: Double = telemetry.epsilonThreshold
    ): CantorHammingResult {
        val safeM = vectorLengthM.coerceIn(1, 100_000)
        val safeN = recursionDepthN.coerceIn(0, 12)
        // Use small tolerance for exact decimal ratios like 0.9998 (1/5000) and 0.9940 (3/500)
        val maxH = floor(safeM * (1.0 - hThreshold) + 1e-12).toInt().coerceAtLeast(0)
        val maxEps = floor(safeM * (1.0 - epsilonThreshold) + 1e-12).toInt().coerceAtLeast(0)
        val count = 1L shl safeN
        val denominator = BigInteger.valueOf(3L).pow(safeN)
        return CantorHammingResult(
            vectorLengthM = safeM,
            recursionDepthN = safeN,
            hThreshold = hThreshold,
            epsilonThreshold = epsilonThreshold,
            maxDiscrepanciesH = maxH,
            maxDiscrepanciesEpsilon = maxEps,
            intervalCount = count,
            intervalDenominator = denominator,
            differentiatesCoreAndEpsilon = maxEps > maxH
        )
    }

    /**
     * Generates a smooth resonance sample oscillating around 97.050 GHz for chart visualization.
     */
    fun sampleResonanceGhz(stepIndex: Int): Float {
        val base = config.frequencyGhz.toFloat()
        val harmonic1 = sin(stepIndex * 0.42).toFloat() * 0.032f
        val harmonic2 = sin(stepIndex * 1.13 + 0.7).toFloat() * 0.014f
        return base + harmonic1 + harmonic2
    }

    /**
     * Returns a shuffled 0..9 digit order representing the Cantor-style dynamic keypad.
     */
    fun permuteDynamoKeypad(): List<Int> = (0..9).shuffled()

    /**
     * Computes a real local SHA-256 digest of the v28.3.1-OMEGA configuration payload.
     */
    fun computeLocalConfigDigest(): String {
        val payload = buildString {
            append(config.engineName).append('|')
            append(config.version).append('|')
            append(config.namespace).append('|')
            append(config.nodeId).append('|')
            append(config.operatorRfc).append('|')
            append(config.custodySeal).append('|')
            append(config.firebaseProjectId).append('|')
            append(config.firebaseAppId).append('|')
            append(config.frequencyGhz).append('|')
            append(config.pulseSignature).append('|')
            append(config.folioId)
        }
        val digest = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.uppercase()
    }

    fun buildInitialBootLogs(): List<Pair<String, LogTone>> = listOf(
        "BOOT ${config.engineName} ${config.version} [${config.namespace}]" to LogTone.CYAN,
        "NODO ${config.nodeId} (${config.nodeAlias}) // ${config.pulseSignature}" to LogTone.EMERALD,
        "CUSTODIA ${config.operatorName} (${config.operatorRfc})" to LogTone.NEUTRAL,
        "SELLO ${config.custodySeal}" to LogTone.VIOLET,
        "GCP ${config.firebaseProjectId} | APP ${config.firebaseAppId.take(24)}…" to LogTone.CYAN,
        "SRT ${telemetry.srtPacketLossPercent} (${telemetry.srtIntegrityLabel}) · ${telemetry.arqState}" to LogTone.EMERALD,
        "LATENCIA RTM ${telemetry.rtmLatencyMs} ms | E2E ${telemetry.e2eLatencyMs} ms" to LogTone.CYAN,
        "BÚFER L2 ${telemetry.l2BufferPercent}% (${telemetry.l2BufferPrimarySpec}) | OVF ${telemetry.overflowRiskPercent}" to LogTone.EMERALD,
        "PCM Jitter ${telemetry.pcmJitterLabel} | Fase ${telemetry.phaseDriftMs} ms | Coherencia ${config.namespace} ${telemetry.alephCoherencePercent}%" to LogTone.VIOLET,
        "NOTA: Bloque de parámetros registrados localmente (sin sonda de red externa)." to LogTone.AMBER
    )
}

enum class LogTone {
    CYAN, EMERALD, VIOLET, AMBER, NEUTRAL
}
