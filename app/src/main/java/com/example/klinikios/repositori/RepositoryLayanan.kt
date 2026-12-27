package com.example.klinikios.repositori

import com.example.klinikios.apiservice.ServiceApiLayanan
import com.example.klinikios.modeldata.DataLayanan
import com.example.klinikios.modeldata.LayananRequest
import com.example.klinikios.modeldata.ResponseApi
import retrofit2.Response

// Sumber data layanan untuk ViewModel
interface RepositoryLayanan {
    suspend fun daftarLayanan(cari: String?): Response<ResponseApi<List<DataLayanan>>>
    suspend fun detailLayanan(id: Int): Response<ResponseApi<DataLayanan>>
    suspend fun tambahLayanan(layananRequest: LayananRequest): Response<ResponseApi<DataLayanan>>
    suspend fun ubahLayanan(id: Int, layananRequest: LayananRequest): Response<ResponseApi<DataLayanan>>
    suspend fun hapusLayanan(id: Int): Response<Void>
}

// Repository layanan yang mengambil data dari REST API
class JaringanRepositoryLayanan(
    private val serviceApiLayanan: ServiceApiLayanan
) : RepositoryLayanan {

    // Mengambil daftar layanan sesuai pencarian
    override suspend fun daftarLayanan(cari: String?) =
        serviceApiLayanan.daftarLayanan(cari)

    // Mengambil satu layanan untuk form ubah
    override suspend fun detailLayanan(id: Int) =
        serviceApiLayanan.detailLayanan(id)

    // Menambah layanan baru
    override suspend fun tambahLayanan(layananRequest: LayananRequest) =
        serviceApiLayanan.tambahLayanan(layananRequest)

    // Mengubah data layanan
    override suspend fun ubahLayanan(id: Int, layananRequest: LayananRequest) =
        serviceApiLayanan.ubahLayanan(id, layananRequest)

    // Menghapus layanan
    override suspend fun hapusLayanan(id: Int) =
        serviceApiLayanan.hapusLayanan(id)
}