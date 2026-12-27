package com.example.klinikios.uicontroller.route

import com.example.klinikios.R

// Destinasi halaman ubah sparepart
object DestinasiEditSparepart : DestinasiNavigasi {
    override val route = "edit_sparepart"
    override val titleRes = R.string.judul_ubah_sparepart

    // Argumen id sparepart pada route
    const val itemIdArg = "idSparepart"
    val routeWithArgs = "$route/{$itemIdArg}"
}