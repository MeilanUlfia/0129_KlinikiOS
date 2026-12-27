package com.example.klinikios.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.R
import com.example.klinikios.repositori.RepositoryPerangkat
import com.example.klinikios.uicontroller.route.DestinasiEditPerangkat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

// Mengelola isian dan proses ubah perangkat
class EditPerangkatViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPerangkat: RepositoryPerangkat
) : ViewModel() {

    // Id perangkat yang dikirim lewat route
    private val idPerangkat: Int = checkNotNull(savedStateHandle[DestinasiEditPerangkat.itemIdArg])

    var uiStatePerangkat by mutableStateOf(UIStatePerangkat())
        private set

    var statusMuat: StatusMuat by mutableStateOf(StatusMuat.Loading)
        private set

    var statusSimpan: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    init {
        loadPerangkat()
    }

    // Mengisi form dengan data lama dari backend
    fun loadPerangkat() {
        viewModelScope.launch {
            statusMuat = StatusMuat.Loading
            statusMuat = try {
                val respon = repositoryPerangkat.detailPerangkat(idPerangkat)
                val data = respon.body()?.data
                when {
                    respon.isSuccessful && data != null -> {
                        uiStatePerangkat = uiStatePerangkat.perbarui(data.toDetailPerangkat())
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
    fun updateUiState(detailPerangkat: DetailPerangkat) {
        uiStatePerangkat = uiStatePerangkat.perbarui(detailPerangkat)
        if (statusSimpan is StatusProses.Error) statusSimpan = StatusProses.Idle
    }

    // Menyimpan perubahan jika isian valid, tombol yang ditekan dua kali tidak mengirim dua kali
    suspend fun ubahPerangkat() {
        if (statusSimpan is StatusProses.Loading) return
        val error = validasiPerangkat(uiStatePerangkat.detailPerangkat)
        if (error != null) {
            uiStatePerangkat = uiStatePerangkat.copy(errorNamaModel = error)
            return
        }
        statusSimpan = StatusProses.Loading
        statusSimpan = jalankanProses {
            repositoryPerangkat.ubahPerangkat(
                idPerangkat,
                uiStatePerangkat.detailPerangkat.toPerangkatRequest()
            )
        }
    }
}