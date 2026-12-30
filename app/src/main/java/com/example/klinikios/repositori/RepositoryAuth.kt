package com.example.klinikios.repositori

import com.example.klinikios.apiservice.ServiceApiAuth
import com.example.klinikios.modeldata.DataLogin
import com.example.klinikios.modeldata.DataPengguna
import com.example.klinikios.modeldata.DataRefresh
import com.example.klinikios.modeldata.LoginRequest
import com.example.klinikios.modeldata.RefreshRequest
import com.example.klinikios.modeldata.RegistrasiRequest
import com.example.klinikios.modeldata.ResponseApi
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

// Sumber data autentikasi dan sesi login untuk ViewModel
interface RepositoryAuth {
    val pengguna: Flow<DataPengguna>
    suspend fun sudahLogin(): Boolean
    suspend fun registrasi(
        nama: String,
        email: String,
        noHp: String,
        kataSandi: String,
        konfirmasiKataSandi: String
    ): Response<ResponseApi<DataPengguna>>
    suspend fun login(email: String, kataSandi: String): Response<ResponseApi<DataLogin>>
    suspend fun refresh(): Response<ResponseApi<DataRefresh>>
    suspend fun profil(): Response<ResponseApi<DataPengguna>>
    suspend fun logout()
}

// Repository autentikasi yang memanggil REST API dan menyimpan token di DataStore
class JaringanRepositoryAuth(
    private val serviceApiAuth: ServiceApiAuth,
    private val sesiLogin: SesiLogin
) : RepositoryAuth {

    override val pengguna: Flow<DataPengguna> = sesiLogin.pengguna

    // Mengecek apakah masih ada refresh token yang tersimpan
    override suspend fun sudahLogin(): Boolean =
        sesiLogin.ambilRefreshToken().isNotEmpty()

    // Mendaftarkan akun pelanggan baru
    override suspend fun registrasi(
        nama: String,
        email: String,
        noHp: String,
        kataSandi: String,
        konfirmasiKataSandi: String
    ): Response<ResponseApi<DataPengguna>> =
        serviceApiAuth.registrasi(
            RegistrasiRequest(
                nama = nama,
                email = email,
                noHp = noHp,
                kataSandi = kataSandi,
                konfirmasiKataSandi = konfirmasiKataSandi
            )
        )

    // Login lalu menyimpan token jika berhasil
    override suspend fun login(email: String, kataSandi: String): Response<ResponseApi<DataLogin>> {
        val respon = serviceApiAuth.login(LoginRequest(email = email, kataSandi = kataSandi))
        val dataLogin = respon.body()?.data
        if (respon.isSuccessful && dataLogin != null) {
            sesiLogin.simpanLogin(dataLogin)
        }
        return respon
    }

    // Meminta access token baru, menghapus sesi jika refresh token tidak berlaku
    override suspend fun refresh(): Response<ResponseApi<DataRefresh>> {
        val respon = serviceApiAuth.refresh(RefreshRequest(sesiLogin.ambilRefreshToken()))
        val dataRefresh = respon.body()?.data
        if (respon.isSuccessful && dataRefresh != null) {
            sesiLogin.simpanRefresh(dataRefresh)
        } else if (respon.code() == 401) {
            sesiLogin.hapus()
        }
        return respon
    }

    // Mengambil profil pengguna yang sedang login
    override suspend fun profil(): Response<ResponseApi<DataPengguna>> =
        serviceApiAuth.profil()

    // Logout di server lalu menghapus sesi di perangkat
    override suspend fun logout() {
        try {
            serviceApiAuth.logout(RefreshRequest(sesiLogin.ambilRefreshToken()))
        } finally {
            sesiLogin.hapus()
        }
    }
}