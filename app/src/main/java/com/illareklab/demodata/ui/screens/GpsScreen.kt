package com.illareklab.demodata.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.illareklab.demodata.services.GpsCaptureService
import com.illareklab.demodata.ui.viewmodel.ComparativeGpsRecord
import com.illareklab.demodata.ui.viewmodel.GpsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun GpsScreen(viewModel: GpsViewModel) {
    val context = LocalContext.current

    val permisos = buildList {
        add(Manifest.permission.ACCESS_FINE_LOCATION)
        add(Manifest.permission.ACCESS_COARSE_LOCATION)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val estadoPermisos = rememberMultiplePermissionsState(
        permissions = permisos
    )

    var capturando by remember {
        mutableStateOf(false)
    }

    val googlePoints by viewModel.googlePoints.collectAsStateWithLifecycle()
    val sensorsPoints by viewModel.sensorsPoints.collectAsStateWithLifecycle()
    val history by viewModel.comparativeHistory.collectAsStateWithLifecycle()

    val dateFormat = remember {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        if (!estadoPermisos.allPermissionsGranted) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Se requieren permisos de ubicación para este laboratorio.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            estadoPermisos.launchMultiplePermissionRequest()
                        }
                    ) {
                        Text("Conceder permisos")
                    }
                }
            }

            return@Column
        }

        Button(
            onClick = {
                capturando = !capturando

                val intent = Intent(
                    context,
                    GpsCaptureService::class.java
                )

                if (capturando) {
                    context.startForegroundService(intent)
                } else {
                    context.stopService(intent)
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (capturando) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = if (capturando) {
                    Icons.Default.Stop
                } else {
                    Icons.Default.PlayArrow
                },
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = if (capturando) {
                    "Detener captura"
                } else {
                    "Capturar coordenada cada 5 s"
                }
            )
        }

        OutlinedButton(
            onClick = {
                viewModel.clearHistory()
            },
            enabled = googlePoints.isNotEmpty() || sensorsPoints.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Limpiar historial")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Google FLP",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Text(
                        text = "${googlePoints.size}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "registros",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Sensores GNSS",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Text(
                        text = "${sensorsPoints.size}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "registros",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        Text(
            text = "Historial Comparativo",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                items = history,
                key = { it.timestamp }
            ) { record ->
                ComparativeCaptureCard(
                    record = record,
                    dateFormat = dateFormat
                )
            }
        }
    }
}

@Composable
fun ComparativeCaptureCard(
    record: ComparativeGpsRecord,
    dateFormat: SimpleDateFormat
) {
    val diferenciaMetros = calcularDistanciaHaversine(
        lat1 = record.google?.latitude,
        lon1 = record.google?.longitude,
        lat2 = record.sensors?.latitude,
        lon2 = record.sensors?.longitude
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = "Instante: ${dateFormat.format(Date(record.timestamp))}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "GOOGLE FLP",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (record.google != null) {
                        Text(
                            text = "Lat: ${record.google.latitude}",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = "Lon: ${record.google.longitude}",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = "Prec: ±${record.google.accuracy}m",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        Text(
                            text = "Buscando...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "SENSOR GNSS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )

                    if (record.sensors != null) {
                        if (record.sensors.latitude != null) {
                            Text(
                                text = "Lat: ${record.sensors.latitude}",
                                style = MaterialTheme.typography.bodySmall
                            )

                            Text(
                                text = "Lon: ${record.sensors.longitude}",
                                style = MaterialTheme.typography.bodySmall
                            )

                            Text(
                                text = "Alt: ${record.sensors.altitude ?: 0.0}m",
                                style = MaterialTheme.typography.bodySmall
                            )
                        } else {
                            Text(
                                text = "SIN SEÑAL",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )

                            Text(
                                text = "Indoors / Sin Fix",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Text(
                            text = "Satélites: ${record.sensors.satellites ?: "N/D"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        Text(
                            text = "Buscando...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Text(
                text = "Diferencia FLP vs sensor: ${
                    diferenciaMetros?.let {
                        String.format(Locale.getDefault(), "%.2f m", it)
                    } ?: "N/D"
                }",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
private fun calcularDistanciaHaversine(
    lat1: Double?,
    lon1: Double?,
    lat2: Double?,
    lon2: Double?
): Double? {
    if (
        lat1 == null ||
        lon1 == null ||
        lat2 == null ||
        lon2 == null
    ) {
        return null
    }

    val radioTierraMetros = 6_371_000.0

    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)

    val lat1Rad = Math.toRadians(lat1)
    val lat2Rad = Math.toRadians(lat2)

    val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat1Rad) * cos(lat2Rad) *
            sin(dLon / 2) * sin(dLon / 2)

    val c = 2 * atan2(
        sqrt(a),
        sqrt(1 - a)
    )

    return radioTierraMetros * c
}