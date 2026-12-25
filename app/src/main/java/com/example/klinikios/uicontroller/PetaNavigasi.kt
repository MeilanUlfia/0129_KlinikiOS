package com.example.klinikios.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.klinikios.uicontroller.route.DestinasiLogin
import com.example.klinikios.uicontroller.route.DestinasiProfil
import com.example.klinikios.uicontroller.route.DestinasiRegistrasi
import com.example.klinikios.uicontroller.route.DestinasiSplash
import com.example.klinikios.view.LoginScreen
import com.example.klinikios.view.ProfilScreen
import com.example.klinikios.view.RegistrasiScreen
import com.example.klinikios.view.SplashScreen

// Titik awal tampilan aplikasi
@Composable
fun KlinikiOSApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    HostNavigasi(navController = navController, modifier = modifier)
}

// Mengatur perpindahan antar halaman
@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    // Pindah ke Login dan menghapus semua halaman sebelumnya dari riwayat
    val keLogin: () -> Unit = {
        navController.navigate(DestinasiLogin.route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    // Beranda sementara memakai halaman Profil sampai halaman beranda per peran dibuat
    val keBeranda: (String) -> Unit = {
        navController.navigate(DestinasiProfil.route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = DestinasiSplash.route,
        modifier = modifier
    ) {
        // Splash, memeriksa sesi lalu ke Login atau beranda
        composable(DestinasiSplash.route) {
            SplashScreen(
                navigateToLogin = keLogin,
                navigateToBeranda = keBeranda
            )
        }

        // Login, setelah berhasil ke beranda sesuai peran
        composable(DestinasiLogin.route) {
            LoginScreen(
                navigateToBeranda = keBeranda,
                navigateToRegistrasi = {
                    navController.navigate(DestinasiRegistrasi.route) { launchSingleTop = true }
                }
            )
        }

        // Registrasi, kembali ke Login tanpa ikut menutup halaman Login
        composable(DestinasiRegistrasi.route) {
            RegistrasiScreen(
                navigateBack = { navController.popBackStack(DestinasiLogin.route, inclusive = false) }
            )
        }

        // Profil, setelah keluar atau sesi berakhir kembali ke Login
        composable(DestinasiProfil.route) {
            ProfilScreen(navigateToLogin = keLogin)
        }
    }
}