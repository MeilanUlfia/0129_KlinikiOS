package com.example.klinikios.uicontroller.route

import com.example.klinikios.R

// Destinasi halaman ubah pengaduan
object DestinasiEditPengaduan : DestinasiNavigasi {
    override val route = "edit_pengaduan"
    override val titleRes = R.string.judul_ubah_pengaduan

    // Argumen id pengaduan pada route
    const val itemIdArg = "idPengaduan"
    val routeWithArgs = "$route/{$itemIdArg}"
}