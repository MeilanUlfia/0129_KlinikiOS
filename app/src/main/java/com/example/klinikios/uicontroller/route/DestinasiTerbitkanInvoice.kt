package com.example.klinikios.uicontroller.route

import com.example.klinikios.R

// Destinasi form terbitkan invoice dari hasil analisis
object DestinasiTerbitkanInvoice : DestinasiNavigasi {
    override val route = "terbitkan_invoice"
    override val titleRes = R.string.judul_terbitkan_invoice

    // Argumen id pengaduan dan id layanan hasil analisis pada route
    const val idPengaduanArg = "idPengaduan"
    const val idLayananArg = "idLayanan"
    val routeWithArgs = "$route/{$idPengaduanArg}/{$idLayananArg}"
}