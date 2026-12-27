package com.example.klinikios.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.R
import com.example.klinikios.repositori.RepositoryLayanan
import com.example.klinikios.repositori.RepositoryPerangkat
import com.example.klinikios.repositori.RepositorySparepart
import com.example.klinikios.uicontroller.route.DestinasiEditSparepart
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

// Mengelola isian dan proses ubah sparepart
class EditSparepartViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySparepart: RepositorySparepart,
    private val repositoryPerangkat: RepositoryPerangkat,
    private val repositoryLayanan: RepositoryLayanan
) : ViewModel() {

    // Id sparepart yang dikirim lewat route
    private val idSparepart: Int = checkNotNull(savedStateHandle[DestinasiEditSparepart.itemIdArg])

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
        loadSparepart()
    }

    // Mengambil pilihan dropdown lalu mengisi form dengan data lama dari backend
    fun loadSparepart() {
        viewModelScope.launch {
            statusMuat = StatusMuat.Loading
            val (statusPilihan, hasil) = ambilPilihanSparepart(repositoryPerangkat, repositoryLayanan)
            if (statusPilihan !is StatusMuat.Selesai) {
                statusMuat = statusPilihan
                return@launch
            }
            pilihan = hasil
            statusMuat = try {
                val respon = repositorySparepart.detailSparepart(idSparepart)
                val data = respon.body()?.data
                when {
                    respon.isSuccessful && data != null -> {
                        uiStateSparepart = uiStateSparepart.perbarui(data.toDetailSparepart())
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

    // Memperbarui isian, pesan kesalahan diperiksa ulang jika sebelumnya sudah tampil,
    // dan pesan dari server dihapus karena isiannya sudah berubah
    fun updateUiState(detailSparepart: DetailSparepart) {
        uiStateSparepart = uiStateSparepart.perbarui(detailSparepart)
        if (statusSimpan is StatusProses.Error) statusSimpan = StatusProses.Idle
    }

    // Menyimpan perubahan jika isian valid, tombol yang ditekan dua kali tidak mengirim dua kali
    suspend fun ubahSparepart() {
        if (statusSimpan is StatusProses.Loading) return
        val error = validasiSparepart(uiStateSparepart.detailSparepart)
        if (error.adaError) {
            uiStateSparepart = uiStateSparepart.copy(errorSparepart = error)
            return
        }
        statusSimpan = StatusProses.Loading
        statusSimpan = jalankanProses {
            repositorySparepart.ubahSparepart(
                idSparepart,
                uiStateSparepart.detailSparepart.toSparepartRequest()
            )
        }
    }
}