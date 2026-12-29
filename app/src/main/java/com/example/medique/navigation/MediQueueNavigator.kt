package com.example.medique.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.medique.ui.admin.AdminPoliManagementScreen
import com.example.medique.ui.admin.AdminQueueDashboardScreen
import com.example.medique.ui.auth.LoginScreen
import com.example.medique.ui.auth.RegisterScreen
import com.example.medique.ui.auth.SplashScreen
import com.example.medique.ui.patient.PatientHomeScreen
import com.example.medique.ui.poli.PoliListScreen
import com.example.medique.ui.profile.ProfileScreen
import com.example.medique.ui.registration.MyRegistrationsScreen
import com.example.medique.ui.ticket.OfflineTicketsScreen
import com.example.medique.utils.UiState
import com.example.medique.viewmodel.AdminViewModel
import com.example.medique.viewmodel.AuthViewModel
import com.example.medique.viewmodel.OfflineTicketViewModel
import com.example.medique.viewmodel.PatientViewModel

sealed class MediQueueRoute(val route: String) {
    data object Splash : MediQueueRoute("splash")
    data object Login : MediQueueRoute("login")
    data object Register : MediQueueRoute("register")
    data object PatientMain : MediQueueRoute("patient_main")
    data object AdminMain : MediQueueRoute("admin_main")
}

@Composable
fun MediQueueNavigator(
    authViewModel: AuthViewModel = viewModel()
) {
    val navController = rememberNavController()
    val session by authViewModel.sessionState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = MediQueueRoute.Splash.route
    ) {
        composable(MediQueueRoute.Splash.route) {
            SplashScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate(MediQueueRoute.Login.route) {
                        popUpTo(MediQueueRoute.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToPatient = {
                    navController.navigate(MediQueueRoute.PatientMain.route) {
                        popUpTo(MediQueueRoute.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToAdmin = {
                    navController.navigate(MediQueueRoute.AdminMain.route) {
                        popUpTo(MediQueueRoute.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(MediQueueRoute.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(MediQueueRoute.Register.route)
                },
                onLoginSuccessPatient = {
                    navController.navigate(MediQueueRoute.PatientMain.route) {
                        popUpTo(MediQueueRoute.Login.route) { inclusive = true }
                    }
                },
                onLoginSuccessAdmin = {
                    navController.navigate(MediQueueRoute.AdminMain.route) {
                        popUpTo(MediQueueRoute.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(MediQueueRoute.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Role-Based UI: PASIEN (REQ-6)
        composable(MediQueueRoute.PatientMain.route) {
            PatientMainShell(
                authViewModel = authViewModel,
                onLoggedOut = {
                    navController.navigate(MediQueueRoute.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Role-Based UI: ADMIN (REQ-6)
        composable(MediQueueRoute.AdminMain.route) {
            if (session.second == "ADMIN") {
                AdminMainShell(
                    authViewModel = authViewModel,
                    onLoggedOut = {
                        navController.navigate(MediQueueRoute.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            } else {
                LoginScreen(
                    authViewModel = authViewModel,
                    onNavigateToRegister = { navController.navigate(MediQueueRoute.Register.route) },
                    onLoginSuccessPatient = { navController.navigate(MediQueueRoute.PatientMain.route) },
                    onLoginSuccessAdmin = { navController.navigate(MediQueueRoute.AdminMain.route) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PatientMainShell(
    authViewModel: AuthViewModel,
    patientViewModel: PatientViewModel = viewModel(),
    offlineTicketViewModel: OfflineTicketViewModel = viewModel(),
    onLoggedOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val titles = listOf("Beranda", "Layanan Poli", "Pendaftaran Saya", "Tiket Offline", "Profil")
    val snackbarHostState = remember { SnackbarHostState() }
    val offlineActionState by offlineTicketViewModel.actionState.collectAsState()

    LaunchedEffect(offlineActionState) {
        when (val state = offlineActionState) {
            is UiState.Success -> {
                if (selectedTab != 3) {
                    snackbarHostState.showSnackbar(state.data)
                    offlineTicketViewModel.resetActionState()
                }
            }
            is UiState.Error -> {
                if (selectedTab != 3) {
                    snackbarHostState.showSnackbar(state.message)
                    offlineTicketViewModel.resetActionState()
                }
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(titles[selectedTab]) }) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Beranda") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    label = { Text("Poli") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                    label = { Text("Antrean") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Info, contentDescription = null) },
                    label = { Text("Tiket") }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Profil") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> PatientHomeScreen(
                    patientViewModel = patientViewModel,
                    onGoToPoli = { selectedTab = 1 },
                    onGoToRegistrations = { selectedTab = 2 },
                    onGoToOfflineTickets = { selectedTab = 3 }
                )
                1 -> PoliListScreen(
                    patientViewModel = patientViewModel,
                    onRegistrationCreated = { selectedTab = 2 }
                )
                2 -> MyRegistrationsScreen(
                    patientViewModel = patientViewModel,
                    onSaveOfflineTicket = { pendaftaran ->
                        offlineTicketViewModel.saveFromPendaftaran(pendaftaran)
                    }
                )
                3 -> OfflineTicketsScreen(
                    offlineTicketViewModel = offlineTicketViewModel
                )
                4 -> ProfileScreen(authViewModel = authViewModel, onLoggedOut = onLoggedOut)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminMainShell(
    authViewModel: AuthViewModel,
    adminViewModel: AdminViewModel = viewModel(),
    onLoggedOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val titles = listOf("Dashboard Antrean", "Kelola Layanan Poli", "Profil Admin")

    Scaffold(
        topBar = { TopAppBar(title = { Text(titles[selectedTab]) }) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                    label = { Text("Antrean") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    label = { Text("Poli") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Profil") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> AdminQueueDashboardScreen(adminViewModel = adminViewModel)
                1 -> AdminPoliManagementScreen(adminViewModel = adminViewModel)
                2 -> ProfileScreen(authViewModel = authViewModel, onLoggedOut = onLoggedOut)
            }
        }
    }
}