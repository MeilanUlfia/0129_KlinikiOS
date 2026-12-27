package com.example.klinikios.apiservice

import com.example.klinikios.modeldata.DataLayanan
import com.example.klinikios.modeldata.LayananRequest
import com.example.klinikios.modeldata.ResponseApi
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint kelola layanan
interface ServiceApiLayanan {

    // Mengambil daftar layanan, parameter yang null tidak dikirim
    @GET("layanan")
    suspend fun daftarLayanan(@Query("cari") cari: String?): Response<ResponseApi<List<DataLayanan>>>

    // Mengambil satu layanan
    @GET("layanan/{id}")
    suspend fun detailLayanan(@Path("id") id: Int): Response<ResponseApi<DataLayanan>>

    // Menambah layanan baru
    @POST("layanan")
    suspend fun tambahLayanan(
        @Body layananRequest: LayananRequest
    ): Response<ResponseApi<DataLayanan>>

    // Mengubah data layanan
    @PUT("layanan/{id}")
    suspend fun ubahLayanan(
        @Path("id") id: Int,
        @Body layananRequest: LayananRequest
    ): Response<ResponseApi<DataLayanan>>

    // Menghapus layanan
    @DELETE("layanan/{id}")
    suspend fun hapusLayanan(@Path("id") id: Int): Response<Void>
}