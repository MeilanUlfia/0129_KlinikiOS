package com.example.klinikios.repositori

import com.example.klinikios.apiservice.ServiceApiSparepart
import com.example.klinikios.modeldata.DataSparepart
import com.example.klinikios.modeldata.ResponseApi
import com.example.klinikios.modeldata.SparepartRequest
import retrofit2.Response

// Sumber data sparepart untuk ViewModel
interface RepositorySparepart {
    suspend fun daftarSparepart(cari: String?, idPerangkat: Int?, idLayanan: Int?): Response<ResponseApi<List<DataSparepart>>>
    suspend fun detailSparepart(id: Int): Response<ResponseApi<DataSparepart>>
    suspend fun tambahSparepart(sparepartRequest: SparepartRequest): Response<ResponseApi<DataSparepart>>
    suspend fun ubahSparepart(id: Int, sparepartRequest: SparepartRequest): Response<ResponseApi<DataSparepart>>
    suspend fun hapusSparepart(id: Int): Response<Void>
}

// Repository sparepart yang mengambil data dari REST API
class JaringanRepositorySparepart(
    private val serviceApiSparepart: ServiceApiSparepart
) : RepositorySparepart {

    // Mengambil daftar sparepart sesuai pencarian serta filter perangkat dan layanan
    override suspend fun daftarSparepart(cari: String?, idPerangkat: Int?, idLayanan: Int?) =
        serviceApiSparepart.daftarSparepart(cari, idPerangkat, idLayanan)

    // Mengambil satu sparepart untuk form ubah
    override suspend fun detailSparepart(id: Int) =
        serviceApiSparepart.detailSparepart(id)

    // Menambah sparepart baru
    override suspend fun tambahSparepart(sparepartRequest: SparepartRequest) =
        serviceApiSparepart.tambahSparepart(sparepartRequest)

    // Mengubah data sparepart
    override suspend fun ubahSparepart(id: Int, sparepartRequest: SparepartRequest) =
        serviceApiSparepart.ubahSparepart(id, sparepartRequest)

    // Menghapus sparepart
    override suspend fun hapusSparepart(id: Int) =
        serviceApiSparepart.hapusSparepart(id)
}