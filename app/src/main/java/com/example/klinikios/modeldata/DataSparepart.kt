package com.example.klinikios.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Batas nama sparepart dan harga, sama dengan validasi backend dan kolom tabel sparepart
val PANJANG_NAMA_SPAREPART = 3..150
val BATAS_HARGA_SPAREPART = 1..50_000_000

// Data sparepart beserta nama perangkat dan layanan hasil gabungan tabel di backend
@Serializable
data class DataSparepart(
    @SerialName("id_sparepart") val idSparepart: Int = 0,
    @SerialName("id_perangkat") val idPerangkat: Int = 0,
    val kategori: String = "",
    @SerialName("nama_model") val namaModel: String = "",
    @SerialName("id_layanan") val idLayanan: Int = 0,
    @SerialName("nama_layanan") val namaLayanan: String = "",
    @SerialName("nama_sparepart") val namaSparepart: String = "",
    val harga: Int = 0
)

// Data yang dikirim saat menambah dan mengubah sparepart
@Serializable
data class SparepartRequest(
    @SerialName("id_perangkat") val idPerangkat: Int,
    @SerialName("id_layanan") val idLayanan: Int,
    @SerialName("nama_sparepart") val namaSparepart: String,
    val harga: Int
)