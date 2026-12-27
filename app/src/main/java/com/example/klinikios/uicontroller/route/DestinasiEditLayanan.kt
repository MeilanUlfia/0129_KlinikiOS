package com.example.klinikios.uicontroller.route

import com.example.klinikios.R

// Destinasi halaman ubah layanan
object DestinasiEditLayanan : DestinasiNavigasi {
    override val route = "edit_layanan"
    override val titleRes = R.string.judul_ubah_layanan

    // Argumen id layanan pada route
    const val itemIdArg = "idLayanan"
    val routeWithArgs = "$route/{$itemIdArg}"
}