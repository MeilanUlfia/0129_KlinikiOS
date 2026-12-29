package com.example.klinikios.uicontroller.route

import com.example.klinikios.R

// Destinasi halaman detail invoice tersimpan
object DestinasiDetailInvoiceTersimpan : DestinasiNavigasi {
    override val route = "detail_invoice_tersimpan"
    override val titleRes = R.string.judul_detail_invoice_tersimpan

    // Argumen nama berkas JSON pada route
    const val itemIdArg = "namaBerkas"
    val routeWithArgs = "$route/{$itemIdArg}"
}