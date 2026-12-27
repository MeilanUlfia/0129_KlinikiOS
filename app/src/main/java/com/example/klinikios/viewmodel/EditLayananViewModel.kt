package com.example.klinikios.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.R
import com.example.klinikios.repositori.RepositoryLayanan
import com.example.klinikios.uicontroller.route.DestinasiEditLayanan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

// Mengelola isian dan proses ubah layanan
class EditLayananViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryLayanan: RepositoryLayanan
) : ViewModel() {

    // Id layanan yang dikirim lewat route
    private val idLayanan: Int = checkNotNull(savedStateHandle[DestinasiEditLayanan.itemIdArg])

    var uiStateLayanan by mutableStateOf(UIStateLayanan())
        private set

    var statusMuat: StatusMuat by mutableStateOf(StatusMuat.Loading)
        private set

    var statusSimpan: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    init {
        loadLayanan()
    }

    // Mengisi form dengan data lama dari backend
    fun loadLayanan() {
        viewModelScope.launch {
            statusMuat = StatusMuat.Loading
            statusMuat = try {
                val respon = repositoryLayanan.detailLayanan(idLayanan)
                val data = respon.body()?.data
                when {
                    respon.isSuccessful && data != null -> {
                        uiStateLayanan = uiStateLayanan.perbarui(data.toDetailLayanan())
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
    fun updateUiState(detailLayanan: DetailLayanan) {
        uiStateLayanan = uiStateLayanan.perbarui(detailLayanan)
        if (statusSimpan is StatusProses.Error) statusSimpan = StatusProses.Idle
    }

    // Menyimpan perubahan jika isian valid, tombol yang ditekan dua kali tidak mengirim dua kali
    suspend fun ubahLayanan() {
        if (statusSimpan is StatusProses.Loading) return
        val error = validasiLayanan(uiStateLayanan.detailLayanan)
        if (error.adaError) {
            uiStateLayanan = uiStateLayanan.copy(errorLayanan = error)
            return
        }
        statusSimpan = StatusProses.Loading
        statusSimpan = jalankanProses {
            repositoryLayanan.ubahLayanan(
                idLayanan,
                uiStateLayanan.detailLayanan.toLayananRequest()
            )
        }
    }
}