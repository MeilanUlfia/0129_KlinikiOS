package com.example.klinikios.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Batas nama layanan dan biaya jasa, sama dengan validasi backend dan kolom tabel layanan
val PANJANG_NAMA_LAYANAN = 3..100
val BATAS_BIAYA_JASA = 1_000..10_000_000

// Data layanan sesuai tabel layanan
@Serializable
data class DataLayanan(
    @SerialName("id_layanan") val idLayanan: Int = 0,
    @SerialName("nama_layanan") val namaLayanan: String = "",
    @SerialName("biaya_jasa") val biayaJasa: Int = 0
)

// Data yang dikirim saat menambah dan mengubah layanan
@Serializable
data class LayananRequest(
    @SerialName("nama_layanan") val namaLayanan: String,
    @SerialName("biaya_jasa") val biayaJasa: Int
)