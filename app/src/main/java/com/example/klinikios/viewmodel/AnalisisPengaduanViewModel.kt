package com.example.klinikios.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.R
import com.example.klinikios.modeldata.AnalisisRequest
import com.example.klinikios.modeldata.DataCekSparepart
import com.example.klinikios.modeldata.DataLayanan
import com.example.klinikios.modeldata.DataPengaduan
import com.example.klinikios.modeldata.MAKS_CATATAN_ADMIN
import com.example.klinikios.modeldata.PESAN_SPAREPART_TIDAK_TERSEDIA
import com.example.klinikios.modeldata.StatusPengaduan
import com.example.klinikios.modeldata.ambilPesanError
import com.example.klinikios.repositori.RepositoryLayanan
import com.example.klinikios.repositori.RepositoryPengaduan
import com.example.klinikios.uicontroller.route.DestinasiAnalisisPengaduan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

// Hasil Cek Sparepart untuk perangkat pengaduan dan layanan yang dipilih
sealed interface StatusCek {
    object Idle : StatusCek
    object Loading : StatusCek
    data class Tersedia(val data: DataCekSparepart) : StatusCek
    object TidakTersedia : StatusCek
    data class Error(val pesanServer: String? = null, @StringRes val pesanRes: Int = R.string.terjadi_kesalahan) : StatusCek
    object SesiBerakhir : StatusCek
}

// Mengelola detail pengaduan Admin, Cek Sparepart, dan penetapan hasil analisis
class AnalisisPengaduanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPengaduan: RepositoryPengaduan,
    private val repositoryLayanan: RepositoryLayanan
) : ViewModel() {

    // Id pengaduan yang dikirim lewat route
    private val idPengaduan: Int = checkNotNull(savedStateHandle[DestinasiAnalisisPengaduan.itemIdArg])

    var pengaduan by mutableStateOf(DataPengaduan())
        private set

    var daftarLayanan by mutableStateOf<List<DataLayanan>>(emptyList())
        private set

    var statusMuat: StatusMuat by mutableStateOf(StatusMuat.Loading)
        private set

    var idLayanan by mutableStateOf(0)
        private set

    var errorLayanan by mutableStateOf<Int?>(null)
        private set

    var catatan by mutableStateOf("")
        private set

    var errorCatatan by mutableStateOf<Int?>(null)
        private set

    var statusCek: StatusCek by mutableStateOf(StatusCek.Idle)
        private set

    var statusSimpan: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    // Mengambil detail pengaduan dan daftar layanan untuk pilihan analisis
    fun loadPengaduan() {
        viewModelScope.launch {
            if (statusMuat !is StatusMuat.Selesai) statusMuat = StatusMuat.Loading
            val hasilLayanan = ambilDaftar { repositoryLayanan.daftarLayanan(cari = null) }
            when (hasilLayanan) {
                is StatusDaftar.Success -> daftarLayanan = hasilLayanan.data
                is StatusDaftar.SesiBerakhir -> {
                    statusMuat = StatusMuat.SesiBerakhir
                    return@launch
                }
                is StatusDaftar.Error -> {
                    statusMuat = StatusMuat.Error(hasilLayanan.pesanRes)
                    return@launch
                }
                is StatusDaftar.Loading -> Unit
            }
            statusMuat = ambilPengaduan(idPengaduan, repositoryPengaduan) { data ->
                // Isian analisis diisi dari hasil analisis sebelumnya agar dapat diulang
                if (pengaduan.idPengaduan != data.idPengaduan) {
                    idLayanan = data.idLayanan ?: 0
                    catatan = if (data.status == StatusPengaduan.DIADUKAN) "" else data.catatanAdmin.orEmpty()
                }
                pengaduan = data
            }
        }
    }

    fun pilihLayanan(id: Int) {
        idLayanan = id
        errorLayanan = null
        statusCek = StatusCek.Idle
        if (statusSimpan is StatusProses.Error) statusSimpan = StatusProses.Idle
    }

    // Catatan dibatasi 500 karakter, pesan kesalahan diperiksa ulang jika sebelumnya sudah tampil
    fun updateCatatan(teks: String) {
        catatan = teks.take(MAKS_CATATAN_ADMIN)
        if (errorCatatan != null) errorCatatan = errorCatatanAdmin(catatan)
        if (statusSimpan is StatusProses.Error) statusSimpan = StatusProses.Idle
    }

    // Mencari sparepart untuk perangkat pengaduan dan layanan yang dipilih
    fun cekSparepart() {
        if (statusCek is StatusCek.Loading) return
        if (idLayanan < 1) {
            errorLayanan = R.string.error_pilih_layanan
            return
        }
        viewModelScope.launch {
            statusCek = StatusCek.Loading
            statusCek = try {
                val respon = repositoryPengaduan.cekSparepart(idPengaduan, idLayanan)
                val data = respon.body()?.data
                when {
                    respon.isSuccessful && data != null -> StatusCek.Tersedia(data)
                    respon.code() == 401 -> StatusCek.SesiBerakhir
                    respon.code() == 404 -> {
                        val pesan = ambilPesanError(respon.errorBody()?.string())
                        if (pesan == PESAN_SPAREPART_TIDAK_TERSEDIA) StatusCek.TidakTersedia else StatusCek.Error(pesan)
                    }
                    else -> StatusCek.Error(ambilPesanError(respon.errorBody()?.string()))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                StatusCek.Error(pesanRes = R.string.server_tidak_terhubung)
            } catch (e: Exception) {
                StatusCek.Error()
            }
        }
    }

    // Menetapkan Tidak Bisa Ditangani dengan layanan terpilih, atau Perlu Cek Langsung tanpa layanan
    fun tetapkanStatus(status: String) {
        if (statusSimpan is StatusProses.Loading) return
        val error = errorCatatanAdmin(catatan)
        if (error != null) {
            errorCatatan = error
            return
        }
        val layanan = if (status == StatusPengaduan.TIDAK_BISA_DITANGANI) idLayanan else null
        viewModelScope.launch {
            statusSimpan = StatusProses.Loading
            statusSimpan = jalankanProses {
                repositoryPengaduan.analisisPengaduan(
                    idPengaduan,
                    AnalisisRequest(status = status, idLayanan = layanan, catatanAdmin = catatan.trim().ifBlank { null })
                )
            }
        }
    }
}

// Catatan Admin boleh kosong, jika diisi maksimal 500 karakter dan memuat huruf, sama seperti backend
@StringRes
fun errorCatatanAdmin(catatan: String): Int? {
    val rapi = catatan.trim()
    return when {
        rapi.isEmpty() -> null
        rapi.length > MAKS_CATATAN_ADMIN -> R.string.error_catatan_panjang
        rapi.none { it in 'a'..'z' || it in 'A'..'Z' } -> R.string.error_catatan_huruf
        else -> null
    }
}