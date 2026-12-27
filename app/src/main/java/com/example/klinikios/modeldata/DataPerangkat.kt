package com.example.klinikios.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Nilai kategori sesuai kolom kategori di tabel perangkat
object KategoriPerangkat {
    const val IPHONE = "iPhone"
    const val IPAD = "iPad"
    val semua = listOf(IPHONE, IPAD)
}

// Batas panjang nama model, sama dengan validasi backend dan kolom VARCHAR(100)
val PANJANG_NAMA_MODEL = 2..100

// Data perangkat sesuai tabel perangkat
@Serializable
data class DataPerangkat(
    @SerialName("id_perangkat") val idPerangkat: Int = 0,
    val kategori: String = "",
    @SerialName("nama_model") val namaModel: String = ""
)

// Data yang dikirim saat menambah dan mengubah perangkat
@Serializable
data class PerangkatRequest(
    val kategori: String,
    @SerialName("nama_model") val namaModel: String
)