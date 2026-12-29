package com.example.klinikios.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Batas panjang alasan perubahan dan kata pencarian invoice, sama dengan validasi backend
val PANJANG_ALASAN = 10..500
const val MAKS_CARI_INVOICE = 100

// Data invoice beserta nama pelanggan, berisi salinan nama dan harga saat diterbitkan
@Serializable
data class DataInvoice(
    @SerialName("id_invoice") val idInvoice: Int = 0,
    @SerialName("id_pengaduan") val idPengaduan: Int = 0,
    @SerialName("id_pengguna") val idPengguna: Int = 0,
    @SerialName("nama_pelanggan") val namaPelanggan: String = "",
    @SerialName("no_hp") val noHp: String = "",
    @SerialName("no_invoice") val noInvoice: String = "",
    @SerialName("nama_perangkat") val namaPerangkat: String = "",
    @SerialName("nama_layanan") val namaLayanan: String = "",
    @SerialName("nama_sparepart") val namaSparepart: String = "",
    @SerialName("biaya_jasa") val biayaJasa: Int = 0,
    @SerialName("harga_sparepart") val hargaSparepart: Int = 0,
    val total: Int = 0,
    @SerialName("alasan_perubahan") val alasanPerubahan: String? = null,
    @SerialName("tanggal_terbit") val tanggalTerbit: String = "",
    @SerialName("tanggal_diperbarui") val tanggalDiperbarui: String? = null
)

// Data yang dikirim saat Admin menerbitkan invoice
@Serializable
data class TerbitkanInvoiceRequest(
    @SerialName("id_pengaduan") val idPengaduan: Int,
    @SerialName("id_layanan") val idLayanan: Int,
    @SerialName("biaya_jasa") val biayaJasa: Int,
    @SerialName("harga_sparepart") val hargaSparepart: Int,
    @SerialName("catatan_admin") val catatanAdmin: String?
)

// Data yang dikirim saat Admin mengubah biaya invoice
@Serializable
data class UbahInvoiceRequest(
    @SerialName("biaya_jasa") val biayaJasa: Int,
    @SerialName("harga_sparepart") val hargaSparepart: Int,
    @SerialName("alasan_perubahan") val alasanPerubahan: String
)

// Isi berkas JSON Invoice Tersimpan: salinan invoice dan waktu penyimpanan dalam milidetik
@Serializable
data class InvoiceTersimpan(
    val invoice: DataInvoice,
    @SerialName("tanggal_disimpan") val tanggalDisimpan: Long
)