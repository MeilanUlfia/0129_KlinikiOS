package com.example.klinikios.uicontroller.route

import com.example.klinikios.R

// Destinasi halaman detail dan analisis pengaduan Admin
object DestinasiAnalisisPengaduan : DestinasiNavigasi {
    override val route = "analisis_pengaduan"
    override val titleRes = R.string.judul_analisis_pengaduan

    // Argumen id pengaduan pada route
    const val itemIdArg = "idPengaduan"
    val routeWithArgs = "$route/{$itemIdArg}"
}