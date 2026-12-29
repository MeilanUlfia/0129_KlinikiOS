package com.example.klinikios.uicontroller.route

import com.example.klinikios.R

// Destinasi halaman detail pengaduan Pelanggan
object DestinasiDetailPengaduan : DestinasiNavigasi {
    override val route = "detail_pengaduan"
    override val titleRes = R.string.judul_detail_pengaduan

    // Argumen id pengaduan pada route
    const val itemIdArg = "idPengaduan"
    val routeWithArgs = "$route/{$itemIdArg}"
}