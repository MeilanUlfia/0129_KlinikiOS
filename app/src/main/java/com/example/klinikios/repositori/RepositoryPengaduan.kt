package com.example.klinikios.repositori

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import com.example.klinikios.apiservice.ServiceApiPengaduan
import com.example.klinikios.modeldata.AnalisisRequest
import com.example.klinikios.modeldata.DataCekSparepart
import com.example.klinikios.modeldata.DataPengaduan
import com.example.klinikios.modeldata.ResponseApi
import com.example.klinikios.modeldata.RingkasanPengaduan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

// Jenis dan ukuran foto yang dipilih dari galeri
data class InfoFoto(val jenis: String?, val ukuran: Long?)

// Sumber data pengaduan untuk ViewModel
interface RepositoryPengaduan {
    suspend fun daftarPengaduan(cari: String?, status: String?): Response<ResponseApi<List<DataPengaduan>>>
    suspend fun detailPengaduan(id: Int): Response<ResponseApi<DataPengaduan>>
    suspend fun tambahPengaduan(idPerangkat: Int, keluhan: String, foto: Uri?): Response<ResponseApi<DataPengaduan>>
    suspend fun ubahPengaduan(
        id: Int,
        idPerangkat: Int,
        keluhan: String,
        foto: Uri?,
        hapusFoto: Boolean
    ): Response<ResponseApi<DataPengaduan>>
    suspend fun hapusPengaduan(id: Int): Response<Void>
    suspend fun ringkasanPengaduan(): Response<ResponseApi<RingkasanPengaduan>>
    suspend fun cekSparepart(id: Int, idLayanan: Int): Response<ResponseApi<DataCekSparepart>>
    suspend fun analisisPengaduan(id: Int, analisisRequest: AnalisisRequest): Response<ResponseApi<DataPengaduan>>
    fun infoFoto(uri: Uri): InfoFoto
}

// Repository pengaduan yang mengambil data dari REST API dan membaca foto dari galeri
class JaringanRepositoryPengaduan(
    private val serviceApiPengaduan: ServiceApiPengaduan,
    private val contentResolver: ContentResolver
) : RepositoryPengaduan {

    // Mengubah teks menjadi bagian form multipart
    private fun teksForm(nilai: String): RequestBody = nilai.toRequestBody(JENIS_TEKS.toMediaType())

    // Membaca isi foto dari galeri lalu menjadikannya bagian form bernama foto
    private suspend fun bagianFoto(uri: Uri?): MultipartBody.Part? {
        if (uri == null) return null
        val jenis = contentResolver.getType(uri) ?: return null
        val isi = withContext(Dispatchers.IO) {
            contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } ?: return null
        val ekstensi = if (jenis == JENIS_PNG) EKSTENSI_PNG else EKSTENSI_JPG
        return MultipartBody.Part.createFormData(NAMA_FIELD_FOTO, NAMA_BERKAS_FOTO + ekstensi, isi.toRequestBody(jenis.toMediaType()))
    }

    // Mengambil daftar pengaduan sesuai pencarian dan filter status
    override suspend fun daftarPengaduan(cari: String?, status: String?) =
        serviceApiPengaduan.daftarPengaduan(cari, status)

    // Mengambil satu pengaduan
    override suspend fun detailPengaduan(id: Int) =
        serviceApiPengaduan.detailPengaduan(id)

    // Mengirim pengaduan baru beserta foto opsional
    override suspend fun tambahPengaduan(idPerangkat: Int, keluhan: String, foto: Uri?) =
        serviceApiPengaduan.tambahPengaduan(
            teksForm(idPerangkat.toString()),
            teksForm(keluhan),
            bagianFoto(foto)
        )

    // Mengirim perubahan pengaduan, foto lama diganti jika ada foto baru
    override suspend fun ubahPengaduan(
        id: Int,
        idPerangkat: Int,
        keluhan: String,
        foto: Uri?,
        hapusFoto: Boolean
    ) = serviceApiPengaduan.ubahPengaduan(
        id,
        teksForm(idPerangkat.toString()),
        teksForm(keluhan),
        teksForm(hapusFoto.toString()),
        bagianFoto(foto)
    )

    // Menghapus pengaduan
    override suspend fun hapusPengaduan(id: Int) =
        serviceApiPengaduan.hapusPengaduan(id)

    // Mengambil jumlah pengaduan per status
    override suspend fun ringkasanPengaduan() =
        serviceApiPengaduan.ringkasanPengaduan()

    // Mencari sparepart untuk perangkat pengaduan dan layanan yang dipilih
    override suspend fun cekSparepart(id: Int, idLayanan: Int) =
        serviceApiPengaduan.cekSparepart(id, idLayanan)

    // Menyimpan hasil analisis tanpa invoice
    override suspend fun analisisPengaduan(id: Int, analisisRequest: AnalisisRequest) =
        serviceApiPengaduan.analisisPengaduan(id, analisisRequest)

    // Membaca jenis dan ukuran foto untuk divalidasi sebelum dikirim
    override fun infoFoto(uri: Uri): InfoFoto {
        val jenis = contentResolver.getType(uri)
        val ukuran = contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { kursor ->
            if (kursor.moveToFirst() && !kursor.isNull(0)) kursor.getLong(0) else null
        }
        return InfoFoto(jenis, ukuran)
    }

    private companion object {
        const val JENIS_TEKS = "text/plain"
        const val JENIS_PNG = "image/png"
        const val EKSTENSI_PNG = ".png"
        const val EKSTENSI_JPG = ".jpg"
        const val NAMA_FIELD_FOTO = "foto"
        const val NAMA_BERKAS_FOTO = "foto"
    }
}