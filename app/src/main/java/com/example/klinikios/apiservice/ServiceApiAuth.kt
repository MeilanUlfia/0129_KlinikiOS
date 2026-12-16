package com.example.klinikios.apiservice

import com.example.klinikios.modeldata.DataLogin
import com.example.klinikios.modeldata.DataPengguna
import com.example.klinikios.modeldata.DataRefresh
import com.example.klinikios.modeldata.LoginRequest
import com.example.klinikios.modeldata.RefreshRequest
import com.example.klinikios.modeldata.RegistrasiRequest
import com.example.klinikios.modeldata.ResponseApi
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Endpoint autentikasi
interface ServiceApiAuth {

    // Registrasi akun pelanggan
    @POST("auth/registrasi")
    suspend fun registrasi(
        @Body registrasiRequest: RegistrasiRequest
    ): Response<ResponseApi<DataPengguna>>

    // Login admin atau pelanggan
    @POST("auth/login")
    suspend fun login(
        @Body loginRequest: LoginRequest
    ): Response<ResponseApi<DataLogin>>

    // Meminta access token baru dengan refresh token
    @POST("auth/refresh")
    suspend fun refresh(
        @Body refreshRequest: RefreshRequest
    ): Response<ResponseApi<DataRefresh>>

    // Mengambil profil pengguna yang sedang login
    @GET("auth/profil")
    suspend fun profil(): Response<ResponseApi<DataPengguna>>

    // Logout dan menghapus refresh token di server
    @POST("auth/logout")
    suspend fun logout(
        @Body refreshRequest: RefreshRequest
    ): Response<Void>
}