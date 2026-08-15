package softwarescobedo.com.mx.app_tecnico.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import softwarescobedo.com.mx.app_tecnico.ui.navigation.Screen
import softwarescobedo.com.mx.app_tecnico.ui.screens.AjustesScreen
import softwarescobedo.com.mx.app_tecnico.ui.screens.CrearContratoScreen
import softwarescobedo.com.mx.app_tecnico.ui.screens.DetalleTicketScreen
import softwarescobedo.com.mx.app_tecnico.ui.screens.HomeScreen
import softwarescobedo.com.mx.app_tecnico.ui.screens.ListaScreen
import softwarescobedo.com.mx.app_tecnico.ui.screens.ResolverTicketScreen
import softwarescobedo.com.mx.app_tecnico.ui.settings.SettingsViewModel
import softwarescobedo.com.mx.app_tecnico.ui.theme.App_TecnicoTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val ticketIdArg = navBackStackEntry?.arguments?.getInt("ticketId")
    val currentTitle = Screen.getTitleForRoute(currentRoute, ticketIdArg)
    val isBackableScreen = currentRoute == Screen.DetalleTicket.route || 
                           currentRoute == Screen.ResolverTicket.route || 
                           currentRoute?.startsWith("detalle_ticket/") == true || 
                           currentRoute?.startsWith("resolver_ticket/") == true

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        // --- TOPTITLE (BARRA SUPERIOR) DINÁMICA DE LA PANTALLA ---
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = currentTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (isBackableScreen) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Regresar"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        // --- NAVBAR INFERIOR (BOTTOM NAVIGATION BAR) ---
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Screen.items.forEach { screen ->
                    val isSelected = currentRoute == screen.route

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title
                            )
                        },
                        label = {
                            Text(
                                text = when (screen) {
                                    Screen.Home -> "Home"
                                    Screen.Lista -> "Lista"
                                    Screen.Contratos -> "Contratos"
                                    Screen.Ajustes -> "Ajustes"
                                    else -> screen.title
                                },
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToAjustes = { navController.navigate(Screen.Ajustes.route) }
                )
            }
            composable(Screen.Lista.route) {
                ListaScreen(
                    onTicketClick = { ticketId ->
                        navController.navigate(Screen.DetalleTicket.createRoute(ticketId))
                    },
                    onNavigateToAjustes = { navController.navigate(Screen.Ajustes.route) }
                )
            }
            composable(Screen.Contratos.route) {
                CrearContratoScreen(
                    snackbarHostState = snackbarHostState
                )
            }
            composable(Screen.Ajustes.route) {
                AjustesScreen(
                    viewModel = settingsViewModel,
                    snackbarHostState = snackbarHostState
                )
            }
            composable(
                route = Screen.DetalleTicket.route,
                arguments = listOf(navArgument("ticketId") { type = NavType.IntType })
            ) { backStackEntry ->
                val ticketId = backStackEntry.arguments?.getInt("ticketId") ?: 0
                DetalleTicketScreen(
                    ticketId = ticketId,
                    onNavigateToAjustes = { navController.navigate(Screen.Ajustes.route) },
                    onNavigateToResolver = { id ->
                        navController.navigate(Screen.ResolverTicket.createRoute(id))
                    }
                )
            }
            composable(
                route = Screen.ResolverTicket.route,
                arguments = listOf(navArgument("ticketId") { type = NavType.IntType })
            ) { backStackEntry ->
                val ticketId = backStackEntry.arguments?.getInt("ticketId") ?: 0
                ResolverTicketScreen(
                    ticketId = ticketId,
                    onSuccessResolved = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    App_TecnicoTheme {
        MainScreen()
    }
}
