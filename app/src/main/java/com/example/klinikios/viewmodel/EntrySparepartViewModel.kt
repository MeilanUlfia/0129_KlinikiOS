package com.example.klinikios.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.R
import com.example.klinikios.modeldata.BATAS_HARGA_SPAREPART
import com.example.klinikios.modeldata.DataSparepart
import com.example.klinikios.modeldata.PANJANG_NAMA_SPAREPART
import com.example.klinikios.modeldata.SparepartRequest
import com.example.klinikios.repositori.RepositoryLayanan
import com.example.klinikios.repositori.RepositoryPerangkat
import com.example.klinikios.repositori.RepositorySparepart
import kotlinx.coroutines.launch

// Mengelola isian dan proses tambah sparepart
class EntrySparepartViewModel(
    private val repositorySparepart: RepositorySparepart,
    private val repositoryPerangkat: RepositoryPerangkat,
    private val repositoryLayanan: RepositoryLayanan
) : ViewModel() {

    var uiStateSparepart by mutableStateOf(UIStateSparepart())
        private set

    // Daftar perangkat dan layanan untuk dropdown
    var pilihan by mutableStateOf(PilihanSparepart())
        private set

    var statusMuat: StatusMuat by mutableStateOf(StatusMuat.Loading)
        private set

    var statusSimpan: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    init {
        loadPilihan()
    }

    // Mengambil pilihan perangkat dan layanan sebelum form ditampilkan
    fun loadPilihan() {
        viewModelScope.launch {
            statusMuat = StatusMuat.Loading
            val (status, hasil) = ambilPilihanSparepart(repositoryPerangkat, repositoryLayanan)
            pilihan = hasil
            statusMuat = status
        }
    }

    // Memperbarui isian, pesan kesalahan diperiksa ulang jika sebelumnya sudah tampil,
    // dan pesan dari server dihapus karena isiannya sudah berubah
    fun updateUiState(detailSparepart: DetailSparepart) {
        uiStateSparepart = uiStateSparepart.perbarui(detailSparepart)
        if (statusSimpan is StatusProses.Error) statusSimpan = StatusProses.Idle
    }

    // Menyimpan sparepart baru jika isian valid, tombol yang ditekan dua kali tidak mengirim dua kali
    suspend fun simpanSparepart() {
        if (statusSimpan is StatusProses.Loading) return
        val error = validasiSparepart(uiStateSparepart.detailSparepart)
        if (error.adaError) {
            uiStateSparepart = uiStateSparepart.copy(errorSparepart = error)
            return
        }
        statusSimpan = StatusProses.Loading
        statusSimpan = jalankanProses {
            repositorySparepart.tambahSparepart(uiStateSparepart.detailSparepart.toSparepartRequest())
        }
    }
}

// State form sparepart
data class UIStateSparepart(
    val detailSparepart: DetailSparepart = DetailSparepart(),
    val errorSparepart: ErrorSparepart = ErrorSparepart(),
    val isEntryValid: Boolean = false
)

// Isian form sparepart, id 0 berarti perangkat atau layanan belum dipilih
data class DetailSparepart(
    val idSparepart: Int = 0,
    val idPerangkat: Int = 0,
    val idLayanan: Int = 0,
    val namaSparepart: String = "",
    val harga: String = ""
)

// Pesan kesalahan untuk setiap isian, null jika isian sudah benar
data class ErrorSparepart(
    @StringRes val perangkat: Int? = null,
    @StringRes val layanan: Int? = null,
    @StringRes val namaSparepart: Int? = null,
    @StringRes val harga: Int? = null
) {
    val adaError: Boolean
        get() = listOf(perangkat, layanan, namaSparepart, harga).any { it != null }
}

// Perangkat dan layanan wajib dipilih, nama 3–150 karakter, harga Rp1–Rp50.000.000, sama seperti backend
fun validasiSparepart(detail: DetailSparepart): ErrorSparepart = ErrorSparepart(
    perangkat = if (detail.idPerangkat < 1) R.string.error_pilih_perangkat else null,
    layanan = if (detail.idLayanan < 1) R.string.error_pilih_layanan else null,
    namaSparepart = errorNamaData(
        nama = detail.namaSparepart,
        panjang = PANJANG_NAMA_SPAREPART,
        errorPanjang = R.string.error_nama_sparepart,
        errorKarakter = R.string.error_nama_sparepart_karakter
    ),
    harga = errorNominal(detail.harga, BATAS_HARGA_SPAREPART, R.string.error_harga_sparepart)
)

// Membuat state baru dari isian terbaru, tombol Simpan aktif jika isian teks sudah terisi
// dan pilihan perangkat serta layanan diperiksa saat Simpan ditekan
fun UIStateSparepart.perbarui(detail: DetailSparepart): UIStateSparepart = UIStateSparepart(
    detailSparepart = detail,
    errorSparepart = if (errorSparepart.adaError) validasiSparepart(detail) else ErrorSparepart(),
    isEntryValid = detail.namaSparepart.isNotBlank() && detail.harga.isNotBlank()
)

// Konversi isi form menjadi data yang dikirim ke API
fun DetailSparepart.toSparepartRequest(): SparepartRequest = SparepartRequest(
    idPerangkat = idPerangkat,
    idLayanan = idLayanan,
    namaSparepart = rapikanTeks(namaSparepart),
    harga = harga.toIntOrNull() ?: 0
)

// Konversi data API menjadi isi form
fun DataSparepart.toDetailSparepart(): DetailSparepart = DetailSparepart(
    idSparepart = idSparepart,
    idPerangkat = idPerangkat,
    idLayanan = idLayanan,
    namaSparepart = namaSparepart,
    harga = harga.toString()
)