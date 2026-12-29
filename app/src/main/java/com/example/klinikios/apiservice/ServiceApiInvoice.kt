package com.example.klinikios.apiservice

import com.example.klinikios.modeldata.DataInvoice
import com.example.klinikios.modeldata.ResponseApi
import com.example.klinikios.modeldata.TerbitkanInvoiceRequest
import com.example.klinikios.modeldata.UbahInvoiceRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint invoice estimasi
interface ServiceApiInvoice {

    // Mengambil daftar invoice, parameter yang null tidak dikirim
    @GET("invoice")
    suspend fun daftarInvoice(@Query("cari") cari: String?): Response<ResponseApi<List<DataInvoice>>>

    // Mengambil satu invoice, Pelanggan hanya dapat membuka miliknya
    @GET("invoice/{id}")
    suspend fun detailInvoice(@Path("id") id: Int): Response<ResponseApi<DataInvoice>>

    // Menerbitkan invoice dari hasil analisis
    @POST("invoice")
    suspend fun terbitkanInvoice(
        @Body terbitkanInvoiceRequest: TerbitkanInvoiceRequest
    ): Response<ResponseApi<DataInvoice>>

    // Mengubah biaya invoice beserta alasannya
    @PUT("invoice/{id}")
    suspend fun ubahInvoice(
        @Path("id") id: Int,
        @Body ubahInvoiceRequest: UbahInvoiceRequest
    ): Response<ResponseApi<DataInvoice>>

    // Menghapus invoice
    @DELETE("invoice/{id}")
    suspend fun hapusInvoice(@Path("id") id: Int): Response<Void>
}