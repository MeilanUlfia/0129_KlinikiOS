package com.example.klinikios.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Format umum respons backend: { success, message, data }
@Serializable
data class ResponseApi<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null
)

// Pesan error dari backend: { success, message }
@Serializable
data class PesanError(
    val message: String = ""
)

// Nilai peran pengguna sesuai kolom peran di tabel pengguna
object Peran {
    const val ADMIN = "admin"
    const val PELANGGAN = "pelanggan"
}

// Data pengguna sesuai tabel pengguna
@Serializable
data class DataPengguna(
    @SerialName("id_pengguna") val idPengguna: Int = 0,
    val nama: String = "",
    val email: String = "",
    @SerialName("no_hp") val noHp: String = "",
    val peran: String = ""
)

// Data yang dikirim saat registrasi
@Serializable
data class RegistrasiRequest(
    val nama: String,
    val email: String,
    @SerialName("no_hp") val noHp: String,
    @SerialName("kata_sandi") val kataSandi: String,
    @SerialName("konfirmasi_kata_sandi") val konfirmasiKataSandi: String
)

// Data yang dikirim saat login
@Serializable
data class LoginRequest(
    val email: String,
    @SerialName("kata_sandi") val kataSandi: String
)

// Data yang dikirim saat refresh token dan logout
@Serializable
data class RefreshRequest(
    @SerialName("refresh_token") val refreshToken: String
)

// Isi data saat login berhasil
@Serializable
data class DataLogin(
    @SerialName("access_token") val accessToken: String = "",
    @SerialName("refresh_token") val refreshToken: String = "",
    val pengguna: DataPengguna = DataPengguna()
)

// Isi data saat access token diperbarui
@Serializable
data class DataRefresh(
    @SerialName("access_token") val accessToken: String = "",
    val pengguna: DataPengguna = DataPengguna()
)