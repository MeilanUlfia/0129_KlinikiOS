package com.example.klinikios.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Batas keluhan dan foto pengaduan, sama dengan validasi backend
val PANJANG_KELUHAN = 10..1000
const val UKURAN_MAKS_FOTO = 4L * 1024 * 1024
val JENIS_FOTO = listOf("image/jpeg", "image/png")

// Nilai status pengaduan sesuai kolom status di tabel pengaduan
object StatusPengaduan {
    const val DIADUKAN = "Diadukan"
    const val BISA_DITANGANI = "Bisa Ditangani"
    const val PERLU_CEK_LANGSUNG = "Perlu Cek Langsung"
    const val TIDAK_BISA_DITANGANI = "Tidak Bisa Ditangani"
    val semua = listOf(DIADUKAN, BISA_DITANGANI, PERLU_CEK_LANGSUNG, TIDAK_BISA_DITANGANI)
}

// Data pengaduan beserta nama pelanggan, perangkat, layanan, dan invoice hasil gabungan tabel di backend
@Serializable
data class DataPengaduan(
    @SerialName("id_pengaduan") val idPengaduan: Int = 0,
    @SerialName("id_pengguna") val idPengguna: Int = 0,
    @SerialName("nama_pelanggan") val namaPelanggan: String = "",
    @SerialName("no_hp") val noHp: String = "",
    @SerialName("id_perangkat") val idPerangkat: Int = 0,
    val kategori: String = "",
    @SerialName("nama_model") val namaModel: String = "",
    @SerialName("id_layanan") val idLayanan: Int? = null,
    @SerialName("nama_layanan") val namaLayanan: String? = null,
    val keluhan: String = "",
    val status: String = "",
    @SerialName("catatan_admin") val catatanAdmin: String? = null,
    @SerialName("tanggal_pengaduan") val tanggalPengaduan: String = "",
    @SerialName("id_invoice") val idInvoice: Int? = null,
    @SerialName("invoice_diperbarui") val invoiceDiperbarui: Boolean = false,
    @SerialName("foto_url") val fotoUrl: String? = null
)