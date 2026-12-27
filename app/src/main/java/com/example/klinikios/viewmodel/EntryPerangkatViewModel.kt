package com.example.klinikios.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.klinikios.R
import com.example.klinikios.modeldata.DataPerangkat
import com.example.klinikios.modeldata.KategoriPerangkat
import com.example.klinikios.modeldata.PANJANG_NAMA_MODEL
import com.example.klinikios.modeldata.PerangkatRequest
import com.example.klinikios.repositori.RepositoryPerangkat

// Mengelola isian dan proses tambah perangkat
class EntryPerangkatViewModel(private val repositoryPerangkat: RepositoryPerangkat) : ViewModel() {

    var uiStatePerangkat by mutableStateOf(UIStatePerangkat())
        private set

    var statusSimpan: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    // Memperbarui isian, pesan kesalahan diperiksa ulang jika sebelumnya sudah tampil,
    // dan pesan dari server dihapus karena isiannya sudah berubah
    fun updateUiState(detailPerangkat: DetailPerangkat) {
        uiStatePerangkat = uiStatePerangkat.perbarui(detailPerangkat)
        if (statusSimpan is StatusProses.Error) statusSimpan = StatusProses.Idle
    }

    // Menyimpan perangkat baru jika isian valid, tombol yang ditekan dua kali tidak mengirim dua kali
    suspend fun simpanPerangkat() {
        if (statusSimpan is StatusProses.Loading) return
        val error = validasiPerangkat(uiStatePerangkat.detailPerangkat)
        if (error != null) {
            uiStatePerangkat = uiStatePerangkat.copy(errorNamaModel = error)
            return
        }
        statusSimpan = StatusProses.Loading
        statusSimpan = jalankanProses {
            repositoryPerangkat.tambahPerangkat(uiStatePerangkat.detailPerangkat.toPerangkatRequest())
        }
    }
}

// State form perangkat
data class UIStatePerangkat(
    val detailPerangkat: DetailPerangkat = DetailPerangkat(),
    @StringRes val errorNamaModel: Int? = null,
    val isEntryValid: Boolean = false
)

// Isian form perangkat
data class DetailPerangkat(
    val idPerangkat: Int = 0,
    val kategori: String = KategoriPerangkat.IPHONE,
    val namaModel: String = ""
)

// Nama model 2–100 karakter dengan aturan karakter yang sama seperti backend
@StringRes
fun validasiPerangkat(detail: DetailPerangkat): Int? =
    errorNamaData(
        nama = detail.namaModel,
        panjang = PANJANG_NAMA_MODEL,
        errorPanjang = R.string.error_nama_model,
        errorKarakter = R.string.error_nama_model_karakter
    )

// Membuat state baru dari isian terbaru
fun UIStatePerangkat.perbarui(detail: DetailPerangkat): UIStatePerangkat = UIStatePerangkat(
    detailPerangkat = detail,
    errorNamaModel = if (errorNamaModel != null) validasiPerangkat(detail) else null,
    isEntryValid = detail.namaModel.isNotBlank() && detail.kategori in KategoriPerangkat.semua
)

// Konversi isi form menjadi data yang dikirim ke API
fun DetailPerangkat.toPerangkatRequest(): PerangkatRequest = PerangkatRequest(
    kategori = kategori,
    namaModel = rapikanTeks(namaModel)
)

// Konversi data API menjadi isi form
fun DataPerangkat.toDetailPerangkat(): DetailPerangkat = DetailPerangkat(
    idPerangkat = idPerangkat,
    kategori = kategori,
    namaModel = namaModel
)