package com.example.klinikios.apiservice

import com.example.klinikios.modeldata.AnalisisRequest
import com.example.klinikios.modeldata.DataCekSparepart
import com.example.klinikios.modeldata.DataPengaduan
import com.example.klinikios.modeldata.ResponseApi
import com.example.klinikios.modeldata.RingkasanPengaduan
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint pengaduan, foto dikirim sebagai multipart/form-data
interface ServiceApiPengaduan {

    // Mengambil daftar pengaduan, Pelanggan hanya menerima miliknya
    @GET("pengaduan")
    suspend fun daftarPengaduan(
        @Query("cari") cari: String?,
        @Query("status") status: String?
    ): Response<ResponseApi<List<DataPengaduan>>>

    // Mengambil satu pengaduan
    @GET("pengaduan/{id}")
    suspend fun detailPengaduan(@Path("id") id: Int): Response<ResponseApi<DataPengaduan>>

    // Membuat pengaduan baru, foto boleh tidak dikirim
    @Multipart
    @POST("pengaduan")
    suspend fun tambahPengaduan(
        @Part("id_perangkat") idPerangkat: RequestBody,
        @Part("keluhan") keluhan: RequestBody,
        @Part foto: MultipartBody.Part?
    ): Response<ResponseApi<DataPengaduan>>

    // Mengubah pengaduan berstatus Diadukan
    @Multipart
    @PUT("pengaduan/{id}")
    suspend fun ubahPengaduan(
        @Path("id") id: Int,
        @Part("id_perangkat") idPerangkat: RequestBody,
        @Part("keluhan") keluhan: RequestBody,
        @Part("hapus_foto") hapusFoto: RequestBody,
        @Part foto: MultipartBody.Part?
    ): Response<ResponseApi<DataPengaduan>>

    // Menghapus pengaduan berstatus Diadukan
    @DELETE("pengaduan/{id}")
    suspend fun hapusPengaduan(@Path("id") id: Int): Response<Void>

    // Mengambil jumlah pengaduan per status untuk dashboard Admin
    @GET("pengaduan/ringkasan")
    suspend fun ringkasanPengaduan(): Response<ResponseApi<RingkasanPengaduan>>

    // Mencari sparepart untuk perangkat pengaduan dan layanan yang dipilih Admin
    @GET("pengaduan/{id}/cek-sparepart")
    suspend fun cekSparepart(
        @Path("id") id: Int,
        @Query("id_layanan") idLayanan: Int
    ): Response<ResponseApi<DataCekSparepart>>

    // Menyimpan hasil analisis Tidak Bisa Ditangani atau Perlu Cek Langsung
    @PUT("pengaduan/{id}/analisis")
    suspend fun analisisPengaduan(
        @Path("id") id: Int,
        @Body analisisRequest: AnalisisRequest
    ): Response<ResponseApi<DataPengaduan>>
}