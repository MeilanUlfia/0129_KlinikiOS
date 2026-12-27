package com.example.klinikios.repositori

import com.example.klinikios.apiservice.ServiceApiPerangkat
import com.example.klinikios.modeldata.DataPerangkat
import com.example.klinikios.modeldata.PerangkatRequest
import com.example.klinikios.modeldata.ResponseApi
import retrofit2.Response

// Sumber data perangkat untuk ViewModel
interface RepositoryPerangkat {
    suspend fun daftarPerangkat(cari: String?, kategori: String?): Response<ResponseApi<List<DataPerangkat>>>
    suspend fun detailPerangkat(id: Int): Response<ResponseApi<DataPerangkat>>
    suspend fun tambahPerangkat(perangkatRequest: PerangkatRequest): Response<ResponseApi<DataPerangkat>>
    suspend fun ubahPerangkat(id: Int, perangkatRequest: PerangkatRequest): Response<ResponseApi<DataPerangkat>>
    suspend fun hapusPerangkat(id: Int): Response<Void>
}

// Repository perangkat yang mengambil data dari REST API
class JaringanRepositoryPerangkat(
    private val serviceApiPerangkat: ServiceApiPerangkat
) : RepositoryPerangkat {

    // Mengambil daftar perangkat sesuai pencarian dan filter kategori
    override suspend fun daftarPerangkat(cari: String?, kategori: String?) =
        serviceApiPerangkat.daftarPerangkat(cari, kategori)

    // Mengambil satu perangkat untuk form ubah
    override suspend fun detailPerangkat(id: Int) =
        serviceApiPerangkat.detailPerangkat(id)

    // Menambah perangkat baru
    override suspend fun tambahPerangkat(perangkatRequest: PerangkatRequest) =
        serviceApiPerangkat.tambahPerangkat(perangkatRequest)

    // Mengubah data perangkat
    override suspend fun ubahPerangkat(id: Int, perangkatRequest: PerangkatRequest) =
        serviceApiPerangkat.ubahPerangkat(id, perangkatRequest)

    // Menghapus perangkat
    override suspend fun hapusPerangkat(id: Int) =
        serviceApiPerangkat.hapusPerangkat(id)
}