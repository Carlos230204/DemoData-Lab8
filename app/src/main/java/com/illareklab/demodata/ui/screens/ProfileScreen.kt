package com.illareklab.demodata.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.illareklab.demodata.ui.viewmodel.SessionViewModel
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.illareklab.demodata.data.local.entity.GpsGoogleEntity
import com.illareklab.demodata.data.local.entity.GpsSensorsEntity
import com.illareklab.demodata.ui.viewmodel.GpsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed class ProfileViewState {
    object Menu : ProfileViewState()
    object MyProfile : ProfileViewState()
    object MyActivity : ProfileViewState()
}

data class OpcionPerfil(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector
)

@Composable
fun ProfileScreen(
    sessionVm: SessionViewModel,
    gpsViewModel: GpsViewModel,
    onLogout: () -> Unit
) {
    var viewState by remember {
        mutableStateOf<ProfileViewState>(ProfileViewState.Menu)
    }

    val username by sessionVm.username.collectAsStateWithLifecycle()
    val googlePoints by gpsViewModel.googlePoints.collectAsStateWithLifecycle()
    val sensorsPoints by gpsViewModel.sensorsPoints.collectAsStateWithLifecycle()

    when (viewState) {
        is ProfileViewState.Menu -> ProfileMenu(
            username = username ?: "Estudiante San Marcos",
            onNavigateToProfile = {
                viewState = ProfileViewState.MyProfile
            },
            onNavigateToActivity = {
                viewState = ProfileViewState.MyActivity
            },
            onLogoutClick = onLogout
        )

        is ProfileViewState.MyProfile -> MyProfileScreen(
            sessionVm = sessionVm,
            username = username ?: "N/A",
            onBack = {
                viewState = ProfileViewState.Menu
            }
        )

        is ProfileViewState.MyActivity -> MyActivityScreen(
            googlePoints = googlePoints,
            sensorsPoints = sensorsPoints,
            onBack = {
                viewState = ProfileViewState.Menu
            }
        )
    }
}

@Composable
private fun ProfileMenu(
    username: String,
    onNavigateToProfile: () -> Unit,
    onNavigateToActivity: () -> Unit,
    onLogoutClick: () -> Unit
) {
    var mostrarDialogo by remember {
        mutableStateOf(false)
    }

    val opciones = remember {
        listOf(
            OpcionPerfil(
                id = 1,
                titulo = "Mis datos",
                descripcion = "Información del estudiante y dispositivo",
                icono = Icons.Default.Person
            ),
            OpcionPerfil(
                id = 2,
                titulo = "Historial de Actividad",
                descripcion = "Registros consolidados del sistema",
                icono = Icons.Default.Receipt
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = username,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "9no Ciclo — UNMSM",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        opciones.forEach { opcion ->
            Card(
                onClick = {
                    if (opcion.id == 1) {
                        onNavigateToProfile()
                    } else {
                        onNavigateToActivity()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                ListItem(
                    headlineContent = {
                        Text(
                            text = opcion.titulo,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    supportingContent = {
                        Text(opcion.descripcion)
                    },
                    leadingContent = {
                        Icon(
                            imageVector = opcion.icono,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingContent = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null
                        )
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        OutlinedButton(
            onClick = {
                mostrarDialogo = true
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Cerrar sesión")
        }
    }

    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = {
                mostrarDialogo = false
            },
            title = {
                Text("¿Confirmar cierre de sesión?")
            },
            text = {
                Text("Tus preferencias visuales del dispositivo se conservarán.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarDialogo = false
                        onLogoutClick()
                    }
                ) {
                    Text(
                        text = "Sí, cerrar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarDialogo = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun MyProfileScreen(
    sessionVm: SessionViewModel,
    username: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isDarkModePref by sessionVm.isDarkMode.collectAsStateWithLifecycle()
    val isDark = isDarkModePref ?: isSystemInDarkTheme()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar"
                )
            }

            Text(
                text = "Mis Datos",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        ProfileMetadataItem("Nombre de Usuario", username)
        ProfileMetadataItem("Rol de Acceso", "Estudiante / Evaluador")
        ProfileMetadataItem("Directorio Local Interno", context.filesDir.absolutePath)
        ProfileMetadataItem("Fabricante del Equipo", Build.MANUFACTURER.uppercase())
        ProfileMetadataItem("Modelo del Dispositivo", Build.MODEL)
        ProfileMetadataItem(
            "Versión de Android",
            "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            ListItem(
                headlineContent = {
                    Text(
                        text = "Modo oscuro",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                supportingContent = {
                    Text("Forzar aspecto visual nocturno")
                },
                trailingContent = {
                    Switch(
                        checked = isDark,
                        onCheckedChange = {
                            sessionVm.setDarkMode(it)
                        }
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            )
        }
    }
}

private data class UnifiedGpsHistoryItem(
    val timestamp: Long,
    val fuente: String,
    val latitude: Double?,
    val longitude: Double?,
    val detalle: String
)

@Composable
private fun MyActivityScreen(
    googlePoints: List<GpsGoogleEntity>,
    sensorsPoints: List<GpsSensorsEntity>,
    onBack: () -> Unit
) {
    val dateFormat = remember {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    }

    val unifiedHistory = remember(
        googlePoints,
        sensorsPoints
    ) {
        val googleItems = googlePoints.map { point ->
            UnifiedGpsHistoryItem(
                timestamp = point.timestamp,
                fuente = "Google FLP",
                latitude = point.latitude,
                longitude = point.longitude,
                detalle = "Precisión: ±${point.accuracy ?: "N/D"} m"
            )
        }

        val sensorItems = sensorsPoints.map { point ->
            UnifiedGpsHistoryItem(
                timestamp = point.timestamp,
                fuente = "Sensor GNSS",
                latitude = point.latitude,
                longitude = point.longitude,
                detalle = "Satélites: ${point.satellites ?: "N/D"} | Altitud: ${point.altitude ?: "N/D"} m"
            )
        }

        (googleItems + sensorItems).sortedByDescending {
            it.timestamp
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar"
                )
            }

            Text(
                text = "Historial de Actividad",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (unifiedHistory.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay registros GPS almacenados.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = unifiedHistory,
                    key = {
                        "${it.fuente}-${it.timestamp}"
                    }
                ) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.fuente,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Text(
                                text = "Hora: ${dateFormat.format(Date(item.timestamp))}",
                                style = MaterialTheme.typography.bodySmall
                            )

                            if (item.latitude != null && item.longitude != null) {
                                Text(
                                    text = "Lat: ${item.latitude}",
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Text(
                                    text = "Lon: ${item.longitude}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            } else {
                                Text(
                                    text = "Coordenadas: N/D",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Text(
                                text = item.detalle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMetadataItem(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(4.dp))
    }
}