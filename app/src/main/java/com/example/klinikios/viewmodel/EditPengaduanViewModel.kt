package com.example.klinikios.viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.R
import com.example.klinikios.modeldata.DataPerangkat
import com.example.klinikios.modeldata.StatusPengaduan
import com.example.klinikios.repositori.RepositoryPengaduan
import com.example.klinikios.repositori.RepositoryPerangkat
import com.example.klinikios.uicontroller.route.DestinasiEditPengaduan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

// Mengelola isian dan proses ubah pengaduan berstatus Diadukan
class EditPengaduanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPengaduan: RepositoryPengaduan,
    private val repositoryPerangkat: RepositoryPerangkat
) : ViewModel() {

    // Id pengaduan yang dikirim lewat route
    private val idPengaduan: Int = checkNotNull(savedStateHandle[DestinasiEditPengaduan.itemIdArg])

    var uiStatePengaduan by mutableStateOf(UIStatePengaduan())
        private set

    var daftarPerangkat by mutableStateOf<List<DataPerangkat>>(emptyList())
        private set

    var statusMuat: StatusMuat by mutableStateOf(StatusMuat.Loading)
        private set

    var statusSimpan: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    init {
        loadPengaduan()
    }

    // Mengambil pilihan perangkat lalu mengisi form dengan data lama dari backend
    fun loadPengaduan() {
        viewModelScope.launch {
            statusMuat = StatusMuat.Loading
            val (statusPerangkat, data) = ambilPilihanPerangkat(repositoryPerangkat)
            if (statusPerangkat !is StatusMuat.Selesai) {
                statusMuat = statusPerangkat
                return@launch
            }
            daftarPerangkat = data
            statusMuat = try {
                val respon = repositoryPengaduan.detailPengaduan(idPengaduan)
                val pengaduan = respon.body()?.data
                when {
                    respon.isSuccessful && pengaduan != null && pengaduan.status != StatusPengaduan.DIADUKAN ->
                        StatusMuat.Error(R.string.pengaduan_tidak_bisa_diubah)
                    respon.isSuccessful && pengaduan != null -> {
                        uiStatePengaduan = UIStatePengaduan(
                            detailPengaduan = pengaduan.toDetailPengaduan(),
                            isEntryValid = true
                        )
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
        }
    }

    // Memperbarui isian, pesan dari server dihapus karena isiannya sudah berubah
    fun updateUiState(detailPengaduan: DetailPengaduan) {
        uiStatePengaduan = uiStatePengaduan.perbarui(detailPengaduan, daftarPerangkat)
        if (statusSimpan is StatusProses.Error) statusSimpan = StatusProses.Idle
    }

    // Memeriksa foto baru dari galeri, foto yang tidak sesuai tidak dipakai
    fun pilihFoto(uri: Uri) {
        val error = errorFoto(repositoryPengaduan.infoFoto(uri))
        val detail = uiStatePengaduan.detailPengaduan
        if (error == null) updateUiState(detail.copy(foto = uri, hapusFoto = false))
        uiStatePengaduan = uiStatePengaduan.copy(errorFoto = error)
    }

    // Membuang foto baru atau menandai foto lama untuk dihapus
    fun hapusFoto() {
        val detail = uiStatePengaduan.detailPengaduan
        updateUiState(detail.copy(foto = null, hapusFoto = detail.fotoUrl != null))
        uiStatePengaduan = uiStatePengaduan.copy(errorFoto = null)
    }

    // Menyimpan perubahan jika isian valid, tombol yang ditekan dua kali tidak mengirim dua kali
    suspend fun ubahPengaduan() {
        if (statusSimpan is StatusProses.Loading) return
        val detail = uiStatePengaduan.detailPengaduan
        val error = validasiPengaduan(detail)
        if (error.adaError) {
            uiStatePengaduan = uiStatePengaduan.copy(errorPengaduan = error)
            return
        }
        statusSimpan = StatusProses.Loading
        statusSimpan = jalankanProses {
            repositoryPengaduan.ubahPengaduan(
                id = idPengaduan,
                idPerangkat = detail.idPerangkat,
                keluhan = detail.keluhan.trim(),
                foto = detail.foto,
                hapusFoto = detail.hapusFoto
            )
        }
    }
}