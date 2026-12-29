package com.example.klinikios.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.R
import com.example.klinikios.modeldata.DataPengaduan
import com.example.klinikios.repositori.RepositoryPengaduan
import com.example.klinikios.uicontroller.route.DestinasiDetailPengaduan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

// Mengelola detail dan hapus pengaduan milik Pelanggan
class DetailPengaduanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPengaduan: RepositoryPengaduan
) : ViewModel() {

    // Id pengaduan yang dikirim lewat route
    private val idPengaduan: Int = checkNotNull(savedStateHandle[DestinasiDetailPengaduan.itemIdArg])

    var pengaduan by mutableStateOf(DataPengaduan())
        private set

    var statusMuat: StatusMuat by mutableStateOf(StatusMuat.Loading)
        private set

    var statusHapus: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    // Mengambil detail pengaduan terbaru dari backend
    fun loadPengaduan() {
        viewModelScope.launch {
            if (statusMuat !is StatusMuat.Selesai) statusMuat = StatusMuat.Loading
            statusMuat = ambilPengaduan(idPengaduan, repositoryPengaduan) { pengaduan = it }
        }
    }

    // Menghapus pengaduan berstatus Diadukan
    fun hapusPengaduan() {
        if (statusHapus is StatusProses.Loading) return
        viewModelScope.launch {
            statusHapus = StatusProses.Loading
            statusHapus = jalankanProses { repositoryPengaduan.hapusPengaduan(idPengaduan) }
        }
    }

    // Menutup pesan hasil hapus
    fun selesaiHapus() {
        statusHapus = StatusProses.Idle
    }
}

// Mengambil satu pengaduan, hasilnya diberikan ke simpan dan statusnya dikembalikan
suspend fun ambilPengaduan(
    id: Int,
    repositoryPengaduan: RepositoryPengaduan,
    simpan: (DataPengaduan) -> Unit
): StatusMuat = try {
    val respon = repositoryPengaduan.detailPengaduan(id)
    val data = respon.body()?.data
    when {
        respon.isSuccessful && data != null -> {
            simpan(data)
            StatusMuat.Selesai
        }
        respon.code() == 401 -> StatusMuat.SesiBerakhir
        else -> StatusMuat.Error(R.string.gagal_memuat)
    }
} catch (e: CancellationException) {
    throw e
} catch (e: IOException) {
    StatusMuat.Error(R.string.server_tidak_terhubung)
} catch (e: Exception) {
    StatusMuat.Error(R.string.terjadi_kesalahan)
}