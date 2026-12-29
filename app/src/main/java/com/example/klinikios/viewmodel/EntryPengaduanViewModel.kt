package com.example.klinikios.viewmodel

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.R
import com.example.klinikios.modeldata.DataPengaduan
import com.example.klinikios.modeldata.DataPerangkat
import com.example.klinikios.modeldata.JENIS_FOTO
import com.example.klinikios.modeldata.KategoriPerangkat
import com.example.klinikios.modeldata.PANJANG_KELUHAN
import com.example.klinikios.modeldata.UKURAN_MAKS_FOTO
import com.example.klinikios.repositori.InfoFoto
import com.example.klinikios.repositori.RepositoryPengaduan
import com.example.klinikios.repositori.RepositoryPerangkat
import kotlinx.coroutines.launch

// Mengelola isian dan proses buat pengaduan
class EntryPengaduanViewModel(
    private val repositoryPengaduan: RepositoryPengaduan,
    private val repositoryPerangkat: RepositoryPerangkat
) : ViewModel() {

    var uiStatePengaduan by mutableStateOf(UIStatePengaduan())
        private set

    // Semua perangkat sebagai pilihan model, disaring per kategori di form
    var daftarPerangkat by mutableStateOf<List<DataPerangkat>>(emptyList())
        private set

    var statusMuat: StatusMuat by mutableStateOf(StatusMuat.Loading)
        private set

    var statusSimpan: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    init {
        loadPerangkat()
    }

    // Mengambil daftar perangkat sebelum form ditampilkan
    fun loadPerangkat() {
        viewModelScope.launch {
            statusMuat = StatusMuat.Loading
            val (status, data) = ambilPilihanPerangkat(repositoryPerangkat)
            daftarPerangkat = data
            statusMuat = status
        }
    }

    // Memperbarui isian, pesan dari server dihapus karena isiannya sudah berubah
    fun updateUiState(detailPengaduan: DetailPengaduan) {
        uiStatePengaduan = uiStatePengaduan.perbarui(detailPengaduan, daftarPerangkat)
        if (statusSimpan is StatusProses.Error) statusSimpan = StatusProses.Idle
    }

    // Memeriksa foto dari galeri, foto yang tidak sesuai tidak dipakai
    fun pilihFoto(uri: Uri) {
        val error = errorFoto(repositoryPengaduan.infoFoto(uri))
        val detail = uiStatePengaduan.detailPengaduan
        if (error == null) updateUiState(detail.copy(foto = uri, hapusFoto = false))
        uiStatePengaduan = uiStatePengaduan.copy(errorFoto = error)
    }

    // Membuang foto yang sudah dipilih
    fun hapusFoto() {
        val detail = uiStatePengaduan.detailPengaduan
        updateUiState(detail.copy(foto = null, hapusFoto = detail.fotoUrl != null))
        uiStatePengaduan = uiStatePengaduan.copy(errorFoto = null)
    }

    // Mengirim pengaduan jika isian valid, tombol yang ditekan dua kali tidak mengirim dua kali
    suspend fun simpanPengaduan() {
        if (statusSimpan is StatusProses.Loading) return
        val detail = uiStatePengaduan.detailPengaduan
        val error = validasiPengaduan(detail)
        if (error.adaError) {
            uiStatePengaduan = uiStatePengaduan.copy(errorPengaduan = error)
            return
        }
        statusSimpan = StatusProses.Loading
        statusSimpan = jalankanProses {
            repositoryPengaduan.tambahPengaduan(detail.idPerangkat, detail.keluhan.trim(), detail.foto)
        }
    }
}

// State form pengaduan
data class UIStatePengaduan(
    val detailPengaduan: DetailPengaduan = DetailPengaduan(),
    val errorPengaduan: ErrorPengaduan = ErrorPengaduan(),
    @StringRes val errorFoto: Int? = null,
    val isEntryValid: Boolean = false
)

// Isian form pengaduan, foto baru berasal dari galeri dan fotoUrl adalah foto lama di server
data class DetailPengaduan(
    val idPengaduan: Int = 0,
    val kategori: String = KategoriPerangkat.IPHONE,
    val idPerangkat: Int = 0,
    val kataModel: String = "",
    val keluhan: String = "",
    val foto: Uri? = null,
    val fotoUrl: String? = null,
    val hapusFoto: Boolean = false
)

// Pesan kesalahan untuk setiap isian, null jika isian sudah benar
data class ErrorPengaduan(
    @StringRes val model: Int? = null,
    @StringRes val keluhan: Int? = null
) {
    val adaError: Boolean
        get() = model != null || keluhan != null
}

// Model wajib dipilih dari daftar, keluhan 10–1000 karakter dan memuat huruf, sama seperti backend
fun validasiPengaduan(detail: DetailPengaduan): ErrorPengaduan {
    val keluhan = detail.keluhan.trim()
    return ErrorPengaduan(
        model = if (detail.idPerangkat < 1) R.string.error_pilih_model else null,
        keluhan = when {
            keluhan.length !in PANJANG_KELUHAN -> R.string.error_keluhan
            keluhan.none { it in 'a'..'z' || it in 'A'..'Z' } -> R.string.error_keluhan_huruf
            else -> null
        }
    )
}

// Foto harus JPG atau PNG dan maksimal 4 MB
@StringRes
fun errorFoto(info: InfoFoto): Int? = when {
    info.jenis !in JENIS_FOTO -> R.string.error_jenis_foto
    info.ukuran == null || info.ukuran > UKURAN_MAKS_FOTO -> R.string.error_ukuran_foto
    else -> null
}

// Membuat state baru dari isian terbaru. Model yang diketik persis sama dengan nama di daftar
// langsung dianggap terpilih, dan pilihan model dikosongkan saat kategori diganti
fun UIStatePengaduan.perbarui(detail: DetailPengaduan, daftarPerangkat: List<DataPerangkat>): UIStatePengaduan {
    val lama = detailPengaduan
    val rapi = when {
        detail.kategori != lama.kategori -> detail.copy(idPerangkat = 0, kataModel = "")
        detail.kataModel != lama.kataModel -> detail.copy(
            idPerangkat = daftarPerangkat.firstOrNull {
                it.kategori == detail.kategori && it.namaModel.equals(detail.kataModel.trim(), ignoreCase = true)
            }?.idPerangkat ?: 0
        )
        else -> detail
    }
    return copy(
        detailPengaduan = rapi,
        errorPengaduan = if (errorPengaduan.adaError) validasiPengaduan(rapi) else ErrorPengaduan(),
        isEntryValid = rapi.kataModel.isNotBlank() && rapi.keluhan.isNotBlank()
    )
}

// Konversi data API menjadi isi form ubah pengaduan
fun DataPengaduan.toDetailPengaduan(): DetailPengaduan = DetailPengaduan(
    idPengaduan = idPengaduan,
    kategori = kategori,
    idPerangkat = idPerangkat,
    kataModel = namaModel,
    keluhan = keluhan,
    fotoUrl = fotoUrl
)

// Mengambil semua perangkat untuk pilihan model, hasilnya berupa status muat dan daftar perangkat
suspend fun ambilPilihanPerangkat(repositoryPerangkat: RepositoryPerangkat): Pair<StatusMuat, List<DataPerangkat>> =
    when (val hasil = ambilDaftar { repositoryPerangkat.daftarPerangkat(cari = null, kategori = null) }) {
        is StatusDaftar.Success -> StatusMuat.Selesai to hasil.data
        is StatusDaftar.Error -> StatusMuat.Error(hasil.pesanRes) to emptyList()
        is StatusDaftar.SesiBerakhir -> StatusMuat.SesiBerakhir to emptyList()
        is StatusDaftar.Loading -> StatusMuat.Loading to emptyList()
    }