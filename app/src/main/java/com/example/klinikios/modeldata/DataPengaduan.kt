package com.example.klinikios.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Batas keluhan dan foto pengaduan, sama dengan validasi backend
val PANJANG_KELUHAN = 10..1000
const val UKURAN_MAKS_FOTO = 4L * 1024 * 1024
val JENIS_FOTO = listOf("image/jpeg", "image/png")

// Batas panjang catatan Admin dan kata pencarian pengaduan, sama dengan validasi backend
const val MAKS_CATATAN_ADMIN = 500
const val MAKS_CARI_PENGADUAN = 100

// Pesan dari backend saat kombinasi perangkat dan layanan belum memiliki sparepart
const val PESAN_SPAREPART_TIDAK_TERSEDIA = "Sparepart tidak tersedia"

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

// Jumlah pengaduan per status untuk dashboard Admin
@Serializable
data class RingkasanPengaduan(
    val total: Int = 0,
    @SerialName(StatusPengaduan.DIADUKAN) val diadukan: Int = 0,
    @SerialName(StatusPengaduan.BISA_DITANGANI) val bisaDitangani: Int = 0,
    @SerialName(StatusPengaduan.PERLU_CEK_LANGSUNG) val perluCekLangsung: Int = 0,
    @SerialName(StatusPengaduan.TIDAK_BISA_DITANGANI) val tidakBisaDitangani: Int = 0
)

// Hasil pencarian sparepart untuk perangkat pengaduan dan layanan yang dipilih Admin
@Serializable
data class DataCekSparepart(
    @SerialName("id_pengaduan") val idPengaduan: Int = 0,
    @SerialName("nama_perangkat") val namaPerangkat: String = "",
    @SerialName("id_layanan") val idLayanan: Int = 0,
    @SerialName("nama_layanan") val namaLayanan: String = "",
    @SerialName("nama_sparepart") val namaSparepart: String = "",
    @SerialName("biaya_jasa") val biayaJasa: Int = 0,
    @SerialName("harga_sparepart") val hargaSparepart: Int = 0,
    val total: Int = 0
)

// Data yang dikirim saat Admin menetapkan Tidak Bisa Ditangani atau Perlu Cek Langsung
@Serializable
data class AnalisisRequest(
    val status: String,
    @SerialName("id_layanan") val idLayanan: Int?,
    @SerialName("catatan_admin") val catatanAdmin: String?
)