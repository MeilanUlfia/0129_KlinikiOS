package com.example.klinikios.uicontroller.route

import com.example.klinikios.R

// Destinasi halaman invoice milik Pelanggan
object DestinasiInvoicePelanggan : DestinasiNavigasi {
    override val route = "invoice_pelanggan"
    override val titleRes = R.string.judul_detail_invoice

    // Argumen id invoice pada route
    const val itemIdArg = "idInvoice"
    val routeWithArgs = "$route/{$itemIdArg}"
}