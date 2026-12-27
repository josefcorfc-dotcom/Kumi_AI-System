package com.example

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Amber400
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun OmegaEngineScreen(
    uiState: NeuroBinUiState,
    onScrambleKeypad: () -> Unit,
    onToggleAutoPermute: (Boolean) -> Unit,
    onPressDigit: (Int) -> Unit,
    onClearSequence: () -> Unit,
    onUpdateCantorParams: (Int, Int) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val config = uiState.config
    val telemetry = uiState.telemetry

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HeaderSection(config = config)
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionOverline(text = "TELEMETRÍA OMEGA · ${config.version}")
                StatusPill(label = "BLOQUE REGISTRADO", accentColor = Amber400)
            }
        }

        // Registered Block Telemetry Bento (SRT, RTM/E2E, L2 Buffer, PCM Jitter)
        item {
            GlassCard(
                modifier = Modifier.testTag("omega_telemetry_card"),
                borderColor = cs.primary.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${config.engineName} ${config.version}",
                            color = cs.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Namespace ${config.namespace} · Nodo ${config.nodeId} (${config.nodeAlias})",
                            color = cs.onSurfaceVariant,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    StatusPill(label = config.namespace, accentColor = cs.tertiary)
                }

                HorizontalDivider(color = cs.outline.copy(alpha = 0.5f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TelemetryMiniTile(
                        modifier = Modifier.weight(1f),
                        label = "SRT / PÉRDIDA",
                        value = telemetry.srtPacketLossPercent,
                        footnote = "${telemetry.srtIntegrityLabel} · ${telemetry.arqState}",
                        accentColor = cs.secondary
                    )
                    TelemetryMiniTile(
                        modifier = Modifier.weight(1f),
                        label = "LATENCIA RTM / E2E",
                        value = "${telemetry.rtmLatencyMs} / ${telemetry.e2eLatencyMs} ms",
                        footnote = "RTM nominal · E2E bloque",
                        accentColor = cs.primary
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Búfer L2 (${telemetry.l2BufferPrimarySpec})",
                            color = cs.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "${telemetry.l2BufferPercent}%",
                            color = cs.secondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    LinearProgressIndicator(
                        progress = { telemetry.l2BufferPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = cs.secondary,
                        trackColor = cs.surfaceContainerHighest
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Diag: ${telemetry.l2BufferDiagSpec}",
                            color = cs.onSurfaceVariant,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Overflow ${telemetry.overflowRiskPercent}",
                            color = cs.secondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                HorizontalDivider(color = cs.outline.copy(alpha = 0.5f))

                KeyValueRow(
                    label = "PCM Jitter & Fase",
                    value = "${telemetry.pcmJitterLabel} / ${telemetry.phaseDriftMs} ms",
                    valueColor = cs.tertiary
                )
                KeyValueRow(
                    label = "Coherencia ${config.namespace}",
                    value = "${telemetry.alephCoherencePercent}% · ${telemetry.cipherSpec}",
                    valueColor = cs.onSurface
                )
                KeyValueRow(
                    label = "Sello de custodia",
                    value = config.custodySeal,
                    valueColor = cs.primary
                )
            }
        }

        // Resonance Monitor (97.050 GHz)
        item {
            GlassCard(modifier = Modifier.testTag("resonance_monitor_card")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Waves,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Monitor de Resonancia AEA-97.050",
                                color = cs.onSurface,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = config.pulseSignature,
                                color = cs.onSurfaceVariant,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Text(
                        text = String.format(Locale.US, "%.3f GHz", uiState.latestFrequencyGhz),
                        color = cs.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                ResonanceWaveformCanvas(
                    samples = uiState.resonanceSamples,
                    lineColor = cs.primary,
                    gridColor = cs.outline.copy(alpha = 0.35f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(cs.surfaceContainerLowest)
                        .border(1.dp, cs.outline.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
                )

                Text(
                    text = "Síntesis oscilatoria local alrededor de 97.050 GHz (representación visual del bloque).",
                    color = cs.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
        }

        // Interactive Teclado Dinamo (Cantor-Style)
        item {
            GlassCard(
                modifier = Modifier.testTag("dynamo_keypad_card"),
                borderColor = cs.secondary.copy(alpha = 0.4f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = cs.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Teclado Dinamo (Cantor-Style)",
                            color = cs.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onScrambleKeypad,
                        modifier = Modifier.testTag("scramble_keypad_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shuffle,
                            contentDescription = stringResource(R.string.cd_scramble_keypad),
                            tint = cs.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(cs.surfaceContainerLowest)
                        .border(1.dp, cs.outline.copy(alpha = 0.5f), MaterialTheme.shapes.small)
                        .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.keypadSequence.isEmpty()) "Secuencia local…" else "•".repeat(uiState.keypadSequence.length) + "  (${uiState.keypadSequence.length})",
                        color = if (uiState.keypadSequence.isEmpty()) cs.onSurfaceVariant else cs.secondary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    IconButton(
                        onClick = onClearSequence,
                        modifier = Modifier.testTag("clear_keypad_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Backspace,
                            contentDescription = stringResource(R.string.cd_clear_pin),
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // 2 rows x 5 columns, every key >= 48.dp touch target
                val firstRow = uiState.dynamoKeys.take(5)
                val secondRow = uiState.dynamoKeys.drop(5).take(5)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        firstRow.forEach { digit ->
                            DynamoDigitButton(
                                digit = digit,
                                onClick = { onPressDigit(digit) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        secondRow.forEach { digit ->
                            DynamoDigitButton(
                                digit = digit,
                                onClick = { onPressDigit(digit) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Permutación automática (cada ~6 s)",
                        color = cs.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                    Switch(
                        checked = uiState.autoPermuteEnabled,
                        onCheckedChange = onToggleAutoPermute,
                        modifier = Modifier.testTag("auto_permute_switch")
                    )
                }
            }
        }

        // Interactive Cantor & Hamming Bounds Calculator
        item {
            CantorHammingCard(
                vectorLengthM = uiState.vectorLengthM,
                recursionDepthN = uiState.recursionDepthN,
                result = uiState.cantorResult,
                onUpdateParams = onUpdateCantorParams
            )
        }

        item { Spacer(modifier = Modifier.height(6.dp)) }
    }
}

@Composable
private fun TelemetryMiniTile(
    label: String,
    value: String,
    footnote: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(cs.surfaceContainerLowest.copy(alpha = 0.78f))
            .border(1.dp, accentColor.copy(alpha = 0.3f), MaterialTheme.shapes.medium)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            color = cs.onSurfaceVariant,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = value,
            color = accentColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = footnote,
            color = cs.onSurfaceVariant,
            fontSize = 9.sp
        )
    }
}

@Composable
private fun DynamoDigitButton(
    digit: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(cs.surfaceContainerLowest)
            .border(1.dp, cs.outline, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("dynamo_key_$digit"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit.toString(),
            color = cs.onSurface,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun ResonanceWaveformCanvas(
    samples: List<Float>,
    lineColor: Color,
    gridColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.padding(12.dp)) {
        val w = size.width
        val h = size.height
        if (samples.size < 2 || w <= 0f || h <= 0f) return@Canvas

        // Horizontal reference grid lines
        for (i in 0..3) {
            val y = h * (i / 3f)
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val minVal = 96.98f
        val maxVal = 97.12f
        val span = (maxVal - minVal).coerceAtLeast(0.01f)
        val stepX = w / (samples.size - 1).coerceAtLeast(1)

        val linePath = Path()
        val fillPath = Path()
        samples.forEachIndexed { idx, value ->
            val x = idx * stepX
            val normalized = ((value - minVal) / span).coerceIn(0f, 1f)
            val y = h - (normalized * h)
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        val lastX = (samples.size - 1) * stepX
        fillPath.lineTo(lastX, h)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val lastNorm = ((samples.last() - minVal) / span).coerceIn(0f, 1f)
        val lastY = h - (lastNorm * h)
        drawCircle(color = lineColor.copy(alpha = 0.35f), radius = 7.dp.toPx(), center = Offset(lastX, lastY))
        drawCircle(color = lineColor, radius = 3.5.dp.toPx(), center = Offset(lastX, lastY))
    }
}

@Composable
private fun CantorHammingCard(
    vectorLengthM: Int,
    recursionDepthN: Int,
    result: CantorHammingResult,
    onUpdateParams: (Int, Int) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    GlassCard(
        modifier = Modifier.testTag("cantor_calculator_card"),
        borderColor = cs.tertiary.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Functions,
                    contentDescription = null,
                    tint = cs.tertiary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Límites Hamming & Cantor",
                    color = cs.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            StatusPill(
                label = if (result.differentiatesCoreAndEpsilon) "DIFERENCIA H/ε" else "IDÉNTICOS",
                accentColor = if (result.differentiatesCoreAndEpsilon) cs.secondary else Amber400
            )
        }

        Text(
            text = "d ≤ ⌊m(1 − t)⌋  con  H = 0.9998  y  ε = 0.9940",
            color = cs.onSurfaceVariant,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(167, 1000, 5000).forEach { preset ->
                FilterChip(
                    selected = vectorLengthM == preset,
                    onClick = { onUpdateParams(preset, recursionDepthN) },
                    label = {
                        Text(
                            text = "m=$preset",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    },
                    modifier = Modifier.testTag("cantor_preset_$preset")
                )
            }
        }

        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Profundidad Cantor (n)", color = cs.onSurfaceVariant, fontSize = 11.sp)
                Text(
                    text = "n = $recursionDepthN",
                    color = cs.tertiary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Slider(
                value = recursionDepthN.toFloat(),
                onValueChange = { onUpdateParams(vectorLengthM, it.roundToInt()) },
                valueRange = 1f..8f,
                steps = 6,
                modifier = Modifier.testTag("cantor_depth_slider")
            )
        }

        HorizontalDivider(color = cs.outline.copy(alpha = 0.5f))

        KeyValueRow(
            label = "Discrepancias máx. (H)",
            value = "${result.maxDiscrepanciesH} bits  (⌊m/5000⌋)",
            valueColor = cs.primary
        )
        KeyValueRow(
            label = "Discrepancias máx. (ε)",
            value = "${result.maxDiscrepanciesEpsilon} bits  (⌊3m/500⌋)",
            valueColor = cs.secondary
        )
        KeyValueRow(
            label = "Intervalos de Cantor",
            value = "${result.intervalCount}  de longitud 1 / ${result.intervalDenominator}",
            valueColor = cs.tertiary
        )
        Spacer(modifier = Modifier.width(0.dp))
    }
}
