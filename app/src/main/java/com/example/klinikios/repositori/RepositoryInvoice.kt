package com.example.klinikios.repositori

import com.example.klinikios.apiservice.ServiceApiInvoice
import com.example.klinikios.modeldata.DataInvoice
import com.example.klinikios.modeldata.ResponseApi
import com.example.klinikios.modeldata.TerbitkanInvoiceRequest
import com.example.klinikios.modeldata.UbahInvoiceRequest
import retrofit2.Response

// Sumber data invoice untuk ViewModel
interface RepositoryInvoice {
    suspend fun daftarInvoice(cari: String?): Response<ResponseApi<List<DataInvoice>>>
    suspend fun detailInvoice(id: Int): Response<ResponseApi<DataInvoice>>
    suspend fun terbitkanInvoice(terbitkanInvoiceRequest: TerbitkanInvoiceRequest): Response<ResponseApi<DataInvoice>>
    suspend fun ubahInvoice(id: Int, ubahInvoiceRequest: UbahInvoiceRequest): Response<ResponseApi<DataInvoice>>
    suspend fun hapusInvoice(id: Int): Response<Void>
}

// Repository invoice yang mengambil data dari REST API
class JaringanRepositoryInvoice(
    private val serviceApiInvoice: ServiceApiInvoice
) : RepositoryInvoice {

    // Mengambil daftar invoice sesuai pencarian nomor invoice atau nama pelanggan
    override suspend fun daftarInvoice(cari: String?) =
        serviceApiInvoice.daftarInvoice(cari)

    // Mengambil satu invoice
    override suspend fun detailInvoice(id: Int) =
        serviceApiInvoice.detailInvoice(id)

    // Menerbitkan invoice baru
    override suspend fun terbitkanInvoice(terbitkanInvoiceRequest: TerbitkanInvoiceRequest) =
        serviceApiInvoice.terbitkanInvoice(terbitkanInvoiceRequest)

    // Mengubah biaya invoice
    override suspend fun ubahInvoice(id: Int, ubahInvoiceRequest: UbahInvoiceRequest) =
        serviceApiInvoice.ubahInvoice(id, ubahInvoiceRequest)

    // Menghapus invoice
    override suspend fun hapusInvoice(id: Int) =
        serviceApiInvoice.hapusInvoice(id)
}