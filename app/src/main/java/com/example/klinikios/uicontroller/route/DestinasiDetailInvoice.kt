package com.example.klinikios.uicontroller.route

import com.example.klinikios.R

// Destinasi halaman detail invoice
object DestinasiDetailInvoice : DestinasiNavigasi {
    override val route = "detail_invoice"
    override val titleRes = R.string.judul_detail_invoice

    // Argumen id invoice pada route
    const val itemIdArg = "idInvoice"
    val routeWithArgs = "$route/{$itemIdArg}"
}