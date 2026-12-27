package com.example.klinikios.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.klinikios.R
import com.example.klinikios.modeldata.BATAS_BIAYA_JASA
import com.example.klinikios.modeldata.DataLayanan
import com.example.klinikios.modeldata.LayananRequest
import com.example.klinikios.modeldata.PANJANG_NAMA_LAYANAN
import com.example.klinikios.repositori.RepositoryLayanan

// Mengelola isian dan proses tambah layanan
class EntryLayananViewModel(private val repositoryLayanan: RepositoryLayanan) : ViewModel() {

    var uiStateLayanan by mutableStateOf(UIStateLayanan())
        private set

    var statusSimpan: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    // Memperbarui isian, pesan kesalahan diperiksa ulang jika sebelumnya sudah tampil,
    // dan pesan dari server dihapus karena isiannya sudah berubah
    fun updateUiState(detailLayanan: DetailLayanan) {
        uiStateLayanan = uiStateLayanan.perbarui(detailLayanan)
        if (statusSimpan is StatusProses.Error) statusSimpan = StatusProses.Idle
    }

    // Menyimpan layanan baru jika isian valid, tombol yang ditekan dua kali tidak mengirim dua kali
    suspend fun simpanLayanan() {
        if (statusSimpan is StatusProses.Loading) return
        val error = validasiLayanan(uiStateLayanan.detailLayanan)
        if (error.adaError) {
            uiStateLayanan = uiStateLayanan.copy(errorLayanan = error)
            return
        }
        statusSimpan = StatusProses.Loading
        statusSimpan = jalankanProses {
            repositoryLayanan.tambahLayanan(uiStateLayanan.detailLayanan.toLayananRequest())
        }
    }
}

// State form layanan
data class UIStateLayanan(
    val detailLayanan: DetailLayanan = DetailLayanan(),
    val errorLayanan: ErrorLayanan = ErrorLayanan(),
    val isEntryValid: Boolean = false
)

// Isian form layanan, biaya jasa disimpan sebagai teks angka dari kolom input
data class DetailLayanan(
    val idLayanan: Int = 0,
    val namaLayanan: String = "",
    val biayaJasa: String = ""
)

// Pesan kesalahan untuk setiap isian, null jika isian sudah benar
data class ErrorLayanan(
    @StringRes val namaLayanan: Int? = null,
    @StringRes val biayaJasa: Int? = null
) {
    val adaError: Boolean
        get() = namaLayanan != null || biayaJasa != null
}

// Nama layanan 3–100 karakter dan biaya jasa Rp1.000–Rp10.000.000, sama seperti backend
fun validasiLayanan(detail: DetailLayanan): ErrorLayanan = ErrorLayanan(
    namaLayanan = errorNamaData(
        nama = detail.namaLayanan,
        panjang = PANJANG_NAMA_LAYANAN,
        errorPanjang = R.string.error_nama_layanan,
        errorKarakter = R.string.error_nama_layanan_karakter
    ),
    biayaJasa = errorNominal(detail.biayaJasa, BATAS_BIAYA_JASA, R.string.error_biaya_jasa)
)

// Membuat state baru dari isian terbaru
fun UIStateLayanan.perbarui(detail: DetailLayanan): UIStateLayanan = UIStateLayanan(
    detailLayanan = detail,
    errorLayanan = if (errorLayanan.adaError) validasiLayanan(detail) else ErrorLayanan(),
    isEntryValid = detail.namaLayanan.isNotBlank() && detail.biayaJasa.isNotBlank()
)

// Konversi isi form menjadi data yang dikirim ke API
fun DetailLayanan.toLayananRequest(): LayananRequest = LayananRequest(
    namaLayanan = rapikanTeks(namaLayanan),
    biayaJasa = biayaJasa.toIntOrNull() ?: 0
)

// Konversi data API menjadi isi form
fun DataLayanan.toDetailLayanan(): DetailLayanan = DetailLayanan(
    idLayanan = idLayanan,
    namaLayanan = namaLayanan,
    biayaJasa = biayaJasa.toString()
)