package com.illareklab.demodata.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.illareklab.demodata.ui.screens.GpsScreen
import com.illareklab.demodata.ui.screens.ProfileScreen
import com.illareklab.demodata.ui.viewmodel.GpsViewModel
import com.illareklab.demodata.ui.viewmodel.SessionViewModel

sealed class Ruta(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector
) {
    object Gps : Ruta(
        ruta = "gps",
        etiqueta = "Captura GNSS",
        icono = Icons.Default.Place
    )

    object Perfil : Ruta(
        ruta = "perfil",
        etiqueta = "Mi Perfil",
        icono = Icons.Default.Person
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    gpsViewModel: GpsViewModel,
    sessionViewModel: SessionViewModel
) {
    val navController = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStack?.destination

    val pestanas = listOf(
        Ruta.Gps,
        Ruta.Perfil
    )

    val tituloActual = when (currentDestination?.route) {
        Ruta.Gps.ruta -> "Laboratorio 4: GNSS Dual"
        Ruta.Perfil.ruta -> "Panel de Usuario"
        else -> "DemoData"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(tituloActual)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                pestanas.forEach { pestana ->

                    val seleccionada =
                        currentDestination?.hierarchy?.any {
                            it.route == pestana.ruta
                        } == true

                    NavigationBarItem(
                        selected = seleccionada,
                        onClick = {
                            navController.navigate(pestana.ruta) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }

                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = pestana.icono,
                                contentDescription = pestana.etiqueta
                            )
                        },
                        label = {
                            Text(pestana.etiqueta)
                        }
                    )
                }
            }
        }
    ) { paddingValues ->

        NavHost(
            navController = navController,
            startDestination = Ruta.Gps.ruta,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Ruta.Gps.ruta) {
                GpsScreen(
                    viewModel = gpsViewModel
                )
            }

            composable(Ruta.Perfil.ruta) {
                ProfileScreen(
                    sessionVm = sessionViewModel,
                    gpsViewModel = gpsViewModel,
                    onLogout = {
                        sessionViewModel.logout()
                    }
                )
            }
        }
    }
}