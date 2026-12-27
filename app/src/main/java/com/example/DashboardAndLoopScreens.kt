package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Amber400
import com.example.ui.theme.TerminalBg
import java.io.File

@Composable
fun DashboardTab(
    uiState: NeuroBinUiState,
    onClearLogs: () -> Unit,
    onOpenOmega: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val config = uiState.config
    val telemetry = uiState.telemetry

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HeaderSection(config = config)

        // Compact Terminal Log Console
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(MaterialTheme.shapes.large)
                .background(TerminalBg)
                .border(1.dp, cs.outline.copy(alpha = 0.65f), MaterialTheme.shapes.large)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "~/ ${config.nodeId.lowercase()} · ${config.version}",
                    color = cs.onSurfaceVariant,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onClearLogs,
                        modifier = Modifier.testTag("clear_logs_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clear terminal logs",
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { exportLogsToCsv(context, uiState.logs) },
                        modifier = Modifier.testTag("export_csv_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = stringResource(R.string.cd_export_csv),
                            tint = cs.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            HorizontalDivider(
                color = cs.outline.copy(alpha = 0.4f),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                items(uiState.logs) { log ->
                    val logColor = when (log.tone) {
                        LogTone.CYAN -> cs.primary
                        LogTone.EMERALD -> cs.secondary
                        LogTone.VIOLET -> cs.tertiary
                        LogTone.AMBER -> Amber400
                        LogTone.NEUTRAL -> cs.onSurface
                    }
                    Text(
                        text = "[${log.timestamp}] ${log.message}",
                        color = logColor,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
                item {
                    val infiniteTransition = rememberInfiniteTransition(label = "cursorBlink")
                    val cursorAlpha by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 0.1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 550, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "cursorAlpha"
                    )
                    Row(modifier = Modifier.padding(top = 4.dp)) {
                        Text(
                            text = "${config.nodeId} $ ",
                            color = cs.onBackground,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        )
                        Text(
                            text = "_",
                            color = cs.primary.copy(alpha = cursorAlpha),
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // Key Metrics Bento Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardMetricCard(
                modifier = Modifier.weight(1f),
                overline = "SRT INTEGRIDAD",
                value = telemetry.srtPacketLossPercent,
                subtitle = "${telemetry.rtmLatencyMs} ms RTM · ${telemetry.e2eLatencyMs} ms E2E",
                accent = cs.secondary
            )
            DashboardMetricCard(
                modifier = Modifier.weight(1f),
                overline = "BÚFER L2 · ℵ₁",
                value = "${telemetry.l2BufferPercent}%",
                subtitle = "PCM ${telemetry.pcmJitterLabel} · ${config.frequencyGhz} GHz",
                accent = cs.primary
            )
        }

        // Actionable Banner to Open Omega Engine Screen
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(MaterialTheme.shapes.large)
                .background(cs.primaryContainer.copy(alpha = 0.55f))
                .border(1.dp, cs.primary.copy(alpha = 0.45f), MaterialTheme.shapes.large)
                .clickable(onClick = onOpenOmega)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("open_omega_banner"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${config.engineName} ${config.version}",
                    color = cs.onPrimaryContainer,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Resonancia 97.050 GHz · Teclado Dinamo · Cantor",
                    color = cs.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open Omega telemetry screen",
                tint = cs.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun DashboardMetricCard(
    overline: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(cs.surfaceContainer)
            .border(1.dp, cs.outline.copy(alpha = 0.6f), MaterialTheme.shapes.medium)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = overline,
            color = cs.onSurfaceVariant,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.8.sp
        )
        Text(
            text = value,
            color = accent,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = subtitle,
            color = cs.onSurfaceVariant,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun TrinitaryAndTermuxTab(uiState: NeuroBinUiState) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val config = uiState.config
    val telemetry = uiState.telemetry

    val termuxSnippet = """
        #!/data/data/com.termux/files/usr/bin/bash
        # NEUROBIN ALEPH-Σ ${config.version} | ${config.nodeId}
        PROJECT="${config.firebaseProjectId}"
        BUCKET="${config.gcsCustodyBucket}"
        WSS="${config.wssEndpoint}"
        PULSE="${config.pulseSignature}"
        # SRT loss: ${telemetry.srtPacketLossPercent} | L2: ${telemetry.l2BufferPrimarySpec}
        # Reemplace placeholders antes de ejecutar en entorno aislado.
    """.trimIndent()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { HeaderSection(config = config) }

        item { SectionOverline(text = "BUCLE TRINITARIO · ${config.namespace}") }

        item {
            TrinitaryCard(
                icon = Icons.Default.Security,
                title = "CryptAI · ${config.postQuantumLabel}",
                subtitle = "Cifrado bloque: ${config.cipherLabel} · ε = 0.9940",
                description = "Sello de custodia ${config.custodySeal} registrado en el perfil local del nodo ${config.nodeId}.",
                badge = "CONFIG",
                badgeColor = cs.primary
            )
        }
        item {
            TrinitaryCard(
                icon = Icons.Default.Memory,
                title = "GenAI · NeuroBINGenerativeEngine",
                subtitle = "Proyecto: ${config.firebaseProjectId} · ${config.version}",
                description = "Motor conceptual con evaluación determinista de límites Hamming-Cantor y síntesis de resonancia local.",
                badge = config.namespace,
                badgeColor = cs.secondary
            )
        }
        item {
            TrinitaryCard(
                icon = Icons.Default.Sensors,
                title = "TestAI · Telemetría SRT / PCM",
                subtitle = "Endpoint ref: ${config.wssEndpoint}",
                description = "Parámetros registrados: SRT ${telemetry.srtPacketLossPercent}, RTM ${telemetry.rtmLatencyMs} ms, E2E ${telemetry.e2eLatencyMs} ms, PCM ${telemetry.pcmJitterLabel}.",
                badge = "REGISTRO",
                badgeColor = cs.tertiary
            )
        }

        item {
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionOverline(text = "CLIENTE TERMUX (PLANTILLA)")
                StatusPill(label = "GCS SYNC REF", accentColor = cs.secondary)
            }
        }

        item {
            GlassCard(modifier = Modifier.testTag("termux_script_card")) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "kumi-termux-client.sh",
                        color = cs.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(TerminalBg)
                        .border(1.dp, cs.outline.copy(alpha = 0.6f), MaterialTheme.shapes.small)
                        .padding(12.dp)
                ) {
                    Text(
                        text = termuxSnippet,
                        color = cs.primary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 15.sp
                    )
                }

                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("kumi-termux-client.sh", termuxSnippet))
                        Toast.makeText(context, "Plantilla copiada al portapapeles", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer
                    ),
                    border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("copy_termux_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_script),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "COPIAR SCRIPT TERMUX", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TrinitaryCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    description: String,
    badge: String,
    badgeColor: Color
) {
    val cs = MaterialTheme.colorScheme
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(18.dp))
                Text(
                    text = title,
                    color = cs.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            StatusPill(label = badge, accentColor = badgeColor)
        }
        Text(
            text = subtitle,
            color = cs.primary,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = description,
            color = cs.onSurfaceVariant,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    }
}

fun exportLogsToCsv(context: Context, logs: List<LogEntry>) {
    try {
        val fileName = "neurobin_omega_logs_${System.currentTimeMillis()}.csv"
        val file = File(context.cacheDir, fileName)
        val csv = buildString {
            appendLine("Timestamp,Tone,Message")
            logs.forEach { log ->
                val escaped = log.message.replace("\"", "\"\"")
                appendLine("${log.timestamp},${log.tone},\"$escaped\"")
            }
        }
        file.writeText(csv)
        Toast.makeText(context, "CSV guardado en caché: ${file.name}", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Error exportando CSV: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
