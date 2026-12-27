package com.example

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Amber400

@Composable
fun OperatorNodeAndVaultTab(
    uiState: NeuroBinUiState,
    onGenerateDigest: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val config = uiState.config

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { HeaderSection(config = config) }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionOverline(text = "REGISTRO DE NODO · ${config.nodeId}")
                StatusPill(label = config.version, accentColor = cs.primary)
            }
        }

        // Clickable ORCID Verification Banner
        item {
            OrcidLinkBanner(orcidUrl = config.orcidUrl)
        }

        // Identity & Custody Card
        item {
            GlassCard(modifier = Modifier.testTag("node_identity_card")) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Identidad y Custodia",
                        color = cs.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider(color = cs.outline.copy(alpha = 0.5f))
                KeyValueRow(label = "Operador", value = config.operatorName)
                KeyValueRow(label = "RFC declarado", value = config.operatorRfc, valueColor = cs.primary)
                KeyValueRow(label = "Nodo / Alias", value = "${config.nodeId} (${config.nodeAlias})")
                KeyValueRow(label = "Sello de custodia", value = config.custodySeal, valueColor = cs.tertiary)
                KeyValueRow(label = "Folio borrador", value = config.folioId)
            }
        }

        // Infrastructure Metadata Card
        item {
            GlassCard(modifier = Modifier.testTag("node_infra_card")) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudQueue,
                        contentDescription = null,
                        tint = cs.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Infraestructura Declarada",
                        color = cs.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider(color = cs.outline.copy(alpha = 0.5f))
                KeyValueRow(label = "Proyecto GCP/Firebase", value = config.firebaseProjectId, valueColor = cs.secondary)
                KeyValueRow(label = "App ID", value = config.firebaseAppId)
                KeyValueRow(label = "Bucket custodia", value = config.gcsCustodyBucket)
                KeyValueRow(label = "Frecuencia y pulso", value = "${config.frequencyGhz} GHz (${config.pulseSignature})")
                KeyValueRow(
                    label = "Endpoint ref. (sin afiliación)",
                    value = config.declaredReferenceEndpoint,
                    valueColor = Amber400
                )
                Text(
                    text = "Nota: Los datos anteriores son metadatos de configuración declarados localmente. Esta app no mantiene afiliación ni realiza envíos a organismos públicos.",
                    color = cs.onSurfaceVariant,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }
        }

        // Acta Draft & Real Local SHA-256 Digest + CSV Export
        item {
            GlassCard(
                modifier = Modifier.testTag("acta_digest_card"),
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
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = null,
                            tint = cs.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Borrador Acta & Resumen SHA-256",
                            color = cs.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StatusPill(label = "LOCAL", accentColor = cs.tertiary)
                }

                if (uiState.localSha256Digest != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .background(cs.surfaceContainerLowest)
                            .border(1.dp, cs.tertiary.copy(alpha = 0.4f), MaterialTheme.shapes.small)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "SHA-256 generado (${uiState.digestTimestamp})",
                            color = cs.tertiary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = uiState.localSha256Digest,
                            color = cs.onSurface,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 14.sp
                        )
                    }
                } else {
                    Text(
                        text = "Calcula un resumen SHA-256 real sobre los parámetros locales de ${config.version} (no constituye firma legal ni acreditación externa).",
                        color = cs.onSurfaceVariant,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }

                Button(
                    onClick = {
                        onGenerateDigest()
                        Toast.makeText(context, "SHA-256 local calculado", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.tertiaryContainer,
                        contentColor = cs.onTertiaryContainer
                    ),
                    border = BorderStroke(1.dp, cs.tertiary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("generate_digest_button")
                ) {
                    Icon(imageVector = Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "CALCULAR SHA-256 DEL BLOQUE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { exportLogsToCsv(context, uiState.logs) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("vault_export_csv_button")
                ) {
                    Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "EXPORTAR REGISTROS CSV", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DiagnosticDashboardScreen(
    uiState: NeuroBinUiState,
    onRefreshDiagnostics: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val diag = uiState.diagnostics
    val config = uiState.config

    LaunchedEffect(Unit) {
        if (uiState.diagnosticPassCount == 0) {
            onRefreshDiagnostics()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { HeaderSection(config = config) }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionOverline(text = "DIAGNÓSTICO DEL DISPOSITIVO")
                    Text(
                        text = "Lectura real del sistema · ${diag.lastScannedAt}",
                        color = cs.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Button(
                    onClick = {
                        onRefreshDiagnostics()
                        Toast.makeText(context, "Diagnóstico del sistema actualizado", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("run_diagnostics_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh_diagnostics),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "SCAN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Hardware & Kernel Card (Live Build & System Properties)
        item {
            GlassCard(modifier = Modifier.testTag("hardware_card")) {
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
                            imageVector = Icons.Default.Memory,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Hardware & Kernel",
                            color = cs.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StatusPill(label = "SDK ${diag.sdkInt}", accentColor = cs.secondary)
                }
                HorizontalDivider(color = cs.outline.copy(alpha = 0.5f))
                KeyValueRow(label = "Fabricante / Modelo", value = "${diag.manufacturer} ${diag.model}")
                KeyValueRow(label = "Hardware / Placa", value = "${diag.hardware} (${diag.board})")
                KeyValueRow(label = "Versión de Kernel", value = diag.kernelVersion)
                KeyValueRow(label = "Versión Android", value = "Android ${diag.androidVersion} (API ${diag.sdkInt})")
            }
        }

        // Battery Telemetry Card (Real BatteryManager / ACTION_BATTERY_CHANGED)
        item {
            GlassCard(modifier = Modifier.testTag("battery_card")) {
                val batteryPercent = diag.batteryLevel.coerceIn(0, 100)
                val barColor = if (batteryPercent > 20 || diag.batteryLevel < 0) cs.secondary else cs.error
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
                            imageVector = Icons.Default.BatteryChargingFull,
                            contentDescription = null,
                            tint = if (diag.isCharging) cs.secondary else cs.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Telemetría de Batería",
                            color = cs.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StatusPill(
                        label = if (diag.isCharging) "CARGANDO" else "EN USO",
                        accentColor = if (diag.isCharging) cs.secondary else cs.onSurfaceVariant
                    )
                }
                HorizontalDivider(color = cs.outline.copy(alpha = 0.5f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Capacidad actual", color = cs.onSurfaceVariant, fontSize = 12.sp)
                    Text(
                        text = if (diag.batteryLevel >= 0) "${diag.batteryLevel}%" else "N/D",
                        color = cs.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                LinearProgressIndicator(
                    progress = { if (diag.batteryLevel >= 0) batteryPercent / 100f else 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = barColor,
                    trackColor = cs.surfaceContainerHighest
                )

                KeyValueRow(label = "Fuente de energía", value = diag.chargingSource)
                KeyValueRow(
                    label = "Temperatura",
                    value = diag.batteryTempC?.let { "$it °C" } ?: "No reportada"
                )
                KeyValueRow(
                    label = "Voltaje",
                    value = diag.batteryVoltageMv?.let { "$it mV" } ?: "No reportado"
                )
            }
        }

        // Declared Hardware Identifiers & ORCID Reference
        item {
            GlassCard(
                modifier = Modifier.testTag("security_card"),
                borderColor = cs.tertiary.copy(alpha = 0.4f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Referencias del Nodo Piloto",
                        color = cs.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    StatusPill(label = "DECLARADO", accentColor = Amber400)
                }
                HorizontalDivider(color = cs.outline.copy(alpha = 0.5f))
                KeyValueRow(label = "IMEI (restringido en OS)", value = "866276073146473 (ref. declarada)")
                KeyValueRow(label = "Serial (ref. piloto)", value = "291ba76f (SV: 66)")
                KeyValueRow(label = "Operador / RFC", value = config.operatorRfc)
                KeyValueRow(label = "Escaneos realizados", value = "${uiState.diagnosticPassCount}")
                Spacer(modifier = Modifier.height(2.dp))
                OrcidLinkBanner(orcidUrl = config.orcidUrl)
            }
        }
    }
}
