package com.example.klinikios.uicontroller.route

import com.example.klinikios.R

// Destinasi form ubah biaya invoice
object DestinasiUbahInvoice : DestinasiNavigasi {
    override val route = "ubah_invoice"
    override val titleRes = R.string.judul_ubah_invoice

    // Argumen id invoice pada route
    const val itemIdArg = "idInvoice"
    val routeWithArgs = "$route/{$itemIdArg}"
}