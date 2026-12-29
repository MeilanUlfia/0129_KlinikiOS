package com.example.klinikios.uicontroller

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.klinikios.R
import com.example.klinikios.modeldata.Peran
import com.example.klinikios.uicontroller.route.DestinasiAnalisisPengaduan
import com.example.klinikios.uicontroller.route.DestinasiDashboardPengaduan
import com.example.klinikios.uicontroller.route.DestinasiDataMaster
import com.example.klinikios.uicontroller.route.DestinasiDetailInvoice
import com.example.klinikios.uicontroller.route.DestinasiDetailInvoiceTersimpan
import com.example.klinikios.uicontroller.route.DestinasiDetailPengaduan
import com.example.klinikios.uicontroller.route.DestinasiEditLayanan
import com.example.klinikios.uicontroller.route.DestinasiEditPengaduan
import com.example.klinikios.uicontroller.route.DestinasiEditPerangkat
import com.example.klinikios.uicontroller.route.DestinasiEditSparepart
import com.example.klinikios.uicontroller.route.DestinasiEntryLayanan
import com.example.klinikios.uicontroller.route.DestinasiEntryPengaduan
import com.example.klinikios.uicontroller.route.DestinasiEntryPerangkat
import com.example.klinikios.uicontroller.route.DestinasiEntrySparepart
import com.example.klinikios.uicontroller.route.DestinasiInvoice
import com.example.klinikios.uicontroller.route.DestinasiInvoicePelanggan
import com.example.klinikios.uicontroller.route.DestinasiInvoiceTersimpan
import com.example.klinikios.uicontroller.route.DestinasiLayanan
import com.example.klinikios.uicontroller.route.DestinasiLogin
import com.example.klinikios.uicontroller.route.DestinasiPengaduanSaya
import com.example.klinikios.uicontroller.route.DestinasiPerangkat
import com.example.klinikios.uicontroller.route.DestinasiProfil
import com.example.klinikios.uicontroller.route.DestinasiRegistrasi
import com.example.klinikios.uicontroller.route.DestinasiSparepart
import com.example.klinikios.uicontroller.route.DestinasiSplash
import com.example.klinikios.uicontroller.route.DestinasiTerbitkanInvoice
import com.example.klinikios.uicontroller.route.DestinasiUbahInvoice
import com.example.klinikios.view.AnalisisPengaduanScreen
import com.example.klinikios.view.DashboardPengaduanScreen
import com.example.klinikios.view.DataMasterScreen
import com.example.klinikios.view.DetailInvoiceScreen
import com.example.klinikios.view.DetailInvoiceTersimpanScreen
import com.example.klinikios.view.DetailPengaduanScreen
import com.example.klinikios.view.EditLayananScreen
import com.example.klinikios.view.EditPengaduanScreen
import com.example.klinikios.view.EditPerangkatScreen
import com.example.klinikios.view.EditSparepartScreen
import com.example.klinikios.view.EntryLayananScreen
import com.example.klinikios.view.EntryPengaduanScreen
import com.example.klinikios.view.EntryPerangkatScreen
import com.example.klinikios.view.EntrySparepartScreen
import com.example.klinikios.view.InvoicePelangganScreen
import com.example.klinikios.view.InvoiceScreen
import com.example.klinikios.view.InvoiceTersimpanScreen
import com.example.klinikios.view.LayananScreen
import com.example.klinikios.view.LoginScreen
import com.example.klinikios.view.MenuNavigasi
import com.example.klinikios.view.NavigasiBawah
import com.example.klinikios.view.PengaduanSayaScreen
import com.example.klinikios.view.PerangkatScreen
import com.example.klinikios.view.ProfilScreen
import com.example.klinikios.view.RegistrasiScreen
import com.example.klinikios.view.SparepartScreen
import com.example.klinikios.view.SplashScreen
import com.example.klinikios.view.TerbitkanInvoiceScreen
import com.example.klinikios.view.UbahInvoiceScreen

// Menu navigasi bawah Admin
private val menuAdmin = listOf(
    MenuNavigasi(DestinasiDashboardPengaduan.route, R.string.menu_pengaduan, Icons.Default.Home),
    MenuNavigasi(DestinasiDataMaster.route, R.string.menu_data_master, Icons.AutoMirrored.Filled.List),
    MenuNavigasi(DestinasiInvoice.route, R.string.menu_invoice, Icons.Default.ShoppingCart),
    MenuNavigasi(DestinasiProfil.route, R.string.menu_profil, Icons.Default.Person)
)

// Menu navigasi bawah Pelanggan
private val menuPelanggan = listOf(
    MenuNavigasi(DestinasiPengaduanSaya.route, R.string.menu_pengaduan_saya, Icons.Default.Home),
    MenuNavigasi(DestinasiInvoiceTersimpan.route, R.string.menu_invoice_tersimpan, Icons.Default.Star),
    MenuNavigasi(DestinasiProfil.route, R.string.menu_profil, Icons.Default.Person)
)

// Halaman awal setelah login sesuai peran
private fun ruteBeranda(peran: String): String =
    if (peran == Peran.ADMIN) DestinasiDashboardPengaduan.route else DestinasiPengaduanSaya.route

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
    // Peran pengguna yang sedang login, dipakai untuk memilih menu navigasi bawah
    var peranAktif by rememberSaveable { mutableStateOf("") }
    val entriAktif by navController.currentBackStackEntryAsState()

    // Pindah ke Login dan menghapus semua halaman sebelumnya dari riwayat
    val keLogin: () -> Unit = {
        navController.navigate(DestinasiLogin.route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    // Pindah ke halaman awal sesuai peran dan menghapus Splash atau Login dari riwayat
    val keBeranda: (String) -> Unit = { peran ->
        peranAktif = peran
        navController.navigate(ruteBeranda(peran)) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    // Navigasi bawah yang ditampilkan pada halaman utama setiap peran
    val navigasiBawah: @Composable () -> Unit = {
        NavigasiBawah(
            menu = if (peranAktif == Peran.ADMIN) menuAdmin else menuPelanggan,
            ruteAktif = entriAktif?.destination?.route,
            onPilih = { rute ->
                navController.navigate(rute) {
                    popUpTo(ruteBeranda(peranAktif))
                    launchSingleTop = true
                }
            }
        )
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
            ProfilScreen(
                navigateToLogin = keLogin,
                navigasiBawah = navigasiBawah
            )
        }

        // Data Master Admin berisi menu Perangkat, Layanan, dan Sparepart
        composable(DestinasiDataMaster.route) {
            DataMasterScreen(
                navigateToPerangkat = {
                    navController.navigate(DestinasiPerangkat.route) { launchSingleTop = true }
                },
                navigateToLayanan = {
                    navController.navigate(DestinasiLayanan.route) { launchSingleTop = true }
                },
                navigateToSparepart = {
                    navController.navigate(DestinasiSparepart.route) { launchSingleTop = true }
                },
                navigasiBawah = navigasiBawah
            )
        }

        // Daftar perangkat
        composable(DestinasiPerangkat.route) {
            PerangkatScreen(
                navigateToEntry = {
                    navController.navigate(DestinasiEntryPerangkat.route) { launchSingleTop = true }
                },
                navigateToEdit = { id ->
                    navController.navigate("${DestinasiEditPerangkat.route}/$id") { launchSingleTop = true }
                },
                navigateBack = { navController.popBackStack(DestinasiDataMaster.route, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Tambah perangkat, kembali ke daftar setelah tersimpan
        composable(DestinasiEntryPerangkat.route) {
            EntryPerangkatScreen(
                navigateBack = { navController.popBackStack(DestinasiPerangkat.route, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Ubah perangkat berdasarkan id
        composable(
            route = DestinasiEditPerangkat.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditPerangkat.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditPerangkatScreen(
                navigateBack = { navController.popBackStack(DestinasiPerangkat.route, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Daftar layanan
        composable(DestinasiLayanan.route) {
            LayananScreen(
                navigateToEntry = {
                    navController.navigate(DestinasiEntryLayanan.route) { launchSingleTop = true }
                },
                navigateToEdit = { id ->
                    navController.navigate("${DestinasiEditLayanan.route}/$id") { launchSingleTop = true }
                },
                navigateBack = { navController.popBackStack(DestinasiDataMaster.route, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Tambah layanan, kembali ke daftar setelah tersimpan
        composable(DestinasiEntryLayanan.route) {
            EntryLayananScreen(
                navigateBack = { navController.popBackStack(DestinasiLayanan.route, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Ubah layanan berdasarkan id
        composable(
            route = DestinasiEditLayanan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditLayanan.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditLayananScreen(
                navigateBack = { navController.popBackStack(DestinasiLayanan.route, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Daftar sparepart
        composable(DestinasiSparepart.route) {
            SparepartScreen(
                navigateToEntry = {
                    navController.navigate(DestinasiEntrySparepart.route) { launchSingleTop = true }
                },
                navigateToEdit = { id ->
                    navController.navigate("${DestinasiEditSparepart.route}/$id") { launchSingleTop = true }
                },
                navigateBack = { navController.popBackStack(DestinasiDataMaster.route, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Tambah sparepart, kembali ke daftar setelah tersimpan
        composable(DestinasiEntrySparepart.route) {
            EntrySparepartScreen(
                navigateBack = { navController.popBackStack(DestinasiSparepart.route, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Ubah sparepart berdasarkan id
        composable(
            route = DestinasiEditSparepart.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditSparepart.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditSparepartScreen(
                navigateBack = { navController.popBackStack(DestinasiSparepart.route, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Pengaduan Saya, beranda Pelanggan
        composable(DestinasiPengaduanSaya.route) {
            PengaduanSayaScreen(
                navigateToEntry = {
                    navController.navigate(DestinasiEntryPengaduan.route) { launchSingleTop = true }
                },
                navigateToDetail = { id ->
                    navController.navigate("${DestinasiDetailPengaduan.route}/$id") { launchSingleTop = true }
                },
                navigateToLogin = keLogin,
                navigasiBawah = navigasiBawah
            )
        }

        // Buat pengaduan, kembali ke Pengaduan Saya setelah terkirim
        composable(DestinasiEntryPengaduan.route) {
            EntryPengaduanScreen(
                navigateBack = { navController.popBackStack(DestinasiPengaduanSaya.route, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Detail pengaduan Pelanggan
        composable(
            route = DestinasiDetailPengaduan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailPengaduan.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailPengaduanScreen(
                navigateToEdit = { id ->
                    navController.navigate("${DestinasiEditPengaduan.route}/$id") { launchSingleTop = true }
                },
                navigateToInvoice = { id ->
                    navController.navigate("${DestinasiInvoicePelanggan.route}/$id") { launchSingleTop = true }
                },
                navigateBack = { navController.popBackStack(DestinasiPengaduanSaya.route, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Ubah pengaduan, kembali ke detail setelah tersimpan
        composable(
            route = DestinasiEditPengaduan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditPengaduan.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditPengaduanScreen(
                navigateBack = { navController.popBackStack(DestinasiDetailPengaduan.routeWithArgs, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Dashboard Pengaduan, beranda Admin
        composable(DestinasiDashboardPengaduan.route) {
            DashboardPengaduanScreen(
                navigateToAnalisis = { id ->
                    navController.navigate("${DestinasiAnalisisPengaduan.route}/$id") { launchSingleTop = true }
                },
                navigateToLogin = keLogin,
                navigasiBawah = navigasiBawah
            )
        }

        // Detail dan analisis pengaduan Admin
        composable(
            route = DestinasiAnalisisPengaduan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiAnalisisPengaduan.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            AnalisisPengaduanScreen(
                navigateToTerbitkan = { idPengaduan, idLayanan ->
                    navController.navigate("${DestinasiTerbitkanInvoice.route}/$idPengaduan/$idLayanan") {
                        launchSingleTop = true
                    }
                },
                navigateToInvoice = { id ->
                    navController.navigate("${DestinasiDetailInvoice.route}/$id") { launchSingleTop = true }
                },
                navigateBack = { navController.popBackStack(DestinasiDashboardPengaduan.route, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Terbitkan invoice, setelah terbit membuka invoice yang baru diterbitkan
        composable(
            route = DestinasiTerbitkanInvoice.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiTerbitkanInvoice.idPengaduanArg) { type = NavType.IntType },
                navArgument(DestinasiTerbitkanInvoice.idLayananArg) { type = NavType.IntType }
            )
        ) {
            TerbitkanInvoiceScreen(
                navigateToInvoice = { id ->
                    navController.navigate("${DestinasiDetailInvoice.route}/$id") {
                        popUpTo(DestinasiTerbitkanInvoice.routeWithArgs) { inclusive = true }
                    }
                },
                navigateBack = { navController.popBackStack(DestinasiAnalisisPengaduan.routeWithArgs, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Kelola Invoice Admin
        composable(DestinasiInvoice.route) {
            InvoiceScreen(
                navigateToDetail = { id ->
                    navController.navigate("${DestinasiDetailInvoice.route}/$id") { launchSingleTop = true }
                },
                navigateToLogin = keLogin,
                navigasiBawah = navigasiBawah
            )
        }

        // Detail invoice Admin, kembali ke halaman sebelumnya setelah dihapus
        composable(
            route = DestinasiDetailInvoice.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailInvoice.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailInvoiceScreen(
                navigateToUbah = { id ->
                    navController.navigate("${DestinasiUbahInvoice.route}/$id") { launchSingleTop = true }
                },
                navigateBack = { navController.navigateUp() },
                navigateToLogin = keLogin
            )
        }

        // Ubah biaya invoice, kembali ke detail invoice setelah tersimpan
        composable(
            route = DestinasiUbahInvoice.routeWithArgs,
            arguments = listOf(navArgument(DestinasiUbahInvoice.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            UbahInvoiceScreen(
                navigateBack = { navController.popBackStack(DestinasiDetailInvoice.routeWithArgs, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Invoice milik Pelanggan dari detail pengaduan
        composable(
            route = DestinasiInvoicePelanggan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiInvoicePelanggan.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            InvoicePelangganScreen(
                navigateBack = { navController.popBackStack(DestinasiDetailPengaduan.routeWithArgs, inclusive = false) },
                navigateToLogin = keLogin
            )
        }

        // Invoice Tersimpan, dibaca dari penyimpanan internal tanpa koneksi internet
        composable(DestinasiInvoiceTersimpan.route) {
            InvoiceTersimpanScreen(
                navigateToDetail = { namaBerkas ->
                    navController.navigate("${DestinasiDetailInvoiceTersimpan.route}/$namaBerkas") { launchSingleTop = true }
                },
                navigasiBawah = navigasiBawah
            )
        }

        // Detail invoice tersimpan berdasarkan nama berkas
        composable(
            route = DestinasiDetailInvoiceTersimpan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailInvoiceTersimpan.itemIdArg) {
                type = NavType.StringType
            })
        ) {
            DetailInvoiceTersimpanScreen(
                navigateBack = { navController.popBackStack(DestinasiInvoiceTersimpan.route, inclusive = false) }
            )
        }
    }
}