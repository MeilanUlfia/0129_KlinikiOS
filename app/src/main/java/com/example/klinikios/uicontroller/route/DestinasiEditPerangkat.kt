package com.example.klinikios.uicontroller.route

import com.example.klinikios.R

// Destinasi halaman ubah perangkat
object DestinasiEditPerangkat : DestinasiNavigasi {
    override val route = "edit_perangkat"
    override val titleRes = R.string.judul_ubah_perangkat

    // Argumen id perangkat pada route
    const val itemIdArg = "idPerangkat"
    val routeWithArgs = "$route/{$itemIdArg}"
}