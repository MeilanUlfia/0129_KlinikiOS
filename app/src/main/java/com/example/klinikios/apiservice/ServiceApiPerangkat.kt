package com.example.klinikios.apiservice

import com.example.klinikios.modeldata.DataPerangkat
import com.example.klinikios.modeldata.PerangkatRequest
import com.example.klinikios.modeldata.ResponseApi
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint kelola perangkat
interface ServiceApiPerangkat {

    // Mengambil daftar perangkat, parameter yang null tidak dikirim
    @GET("perangkat")
    suspend fun daftarPerangkat(
        @Query("cari") cari: String?,
        @Query("kategori") kategori: String?
    ): Response<ResponseApi<List<DataPerangkat>>>

    // Mengambil satu perangkat
    @GET("perangkat/{id}")
    suspend fun detailPerangkat(@Path("id") id: Int): Response<ResponseApi<DataPerangkat>>

    // Menambah perangkat baru
    @POST("perangkat")
    suspend fun tambahPerangkat(
        @Body perangkatRequest: PerangkatRequest
    ): Response<ResponseApi<DataPerangkat>>

    // Mengubah data perangkat
    @PUT("perangkat/{id}")
    suspend fun ubahPerangkat(
        @Path("id") id: Int,
        @Body perangkatRequest: PerangkatRequest
    ): Response<ResponseApi<DataPerangkat>>

    // Menghapus perangkat
    @DELETE("perangkat/{id}")
    suspend fun hapusPerangkat(@Path("id") id: Int): Response<Void>
}