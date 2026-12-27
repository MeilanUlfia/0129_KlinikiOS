package com.example.klinikios.apiservice

import com.example.klinikios.modeldata.DataSparepart
import com.example.klinikios.modeldata.ResponseApi
import com.example.klinikios.modeldata.SparepartRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint kelola sparepart
interface ServiceApiSparepart {

    // Mengambil daftar sparepart, parameter yang null tidak dikirim
    @GET("sparepart")
    suspend fun daftarSparepart(
        @Query("cari") cari: String?,
        @Query("id_perangkat") idPerangkat: Int?,
        @Query("id_layanan") idLayanan: Int?
    ): Response<ResponseApi<List<DataSparepart>>>

    // Mengambil satu sparepart
    @GET("sparepart/{id}")
    suspend fun detailSparepart(@Path("id") id: Int): Response<ResponseApi<DataSparepart>>

    // Menambah sparepart baru
    @POST("sparepart")
    suspend fun tambahSparepart(
        @Body sparepartRequest: SparepartRequest
    ): Response<ResponseApi<DataSparepart>>

    // Mengubah data sparepart
    @PUT("sparepart/{id}")
    suspend fun ubahSparepart(
        @Path("id") id: Int,
        @Body sparepartRequest: SparepartRequest
    ): Response<ResponseApi<DataSparepart>>

    // Menghapus sparepart
    @DELETE("sparepart/{id}")
    suspend fun hapusSparepart(@Path("id") id: Int): Response<Void>
}