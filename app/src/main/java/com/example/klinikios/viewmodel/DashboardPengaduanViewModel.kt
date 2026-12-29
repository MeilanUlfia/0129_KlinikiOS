package com.example.klinikios.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.modeldata.DataPengaduan
import com.example.klinikios.modeldata.MAKS_CARI_PENGADUAN
import com.example.klinikios.modeldata.RingkasanPengaduan
import com.example.klinikios.repositori.RepositoryPengaduan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Mengelola ringkasan per status, pencarian, dan filter pengaduan untuk Admin
class DashboardPengaduanViewModel(private val repositoryPengaduan: RepositoryPengaduan) : ViewModel() {

    var statusUiPengaduan: StatusDaftar<DataPengaduan> by mutableStateOf(StatusDaftar.Loading)
        private set

    var ringkasan by mutableStateOf(RingkasanPengaduan())
        private set

    var kataCari by mutableStateOf("")
        private set

    // Kosong berarti semua status
    var filterStatus by mutableStateOf("")
        private set

    var sedangMemuat by mutableStateOf(false)
        private set

    private var jobMuat: Job? = null

    // Mengambil ringkasan dan daftar pengaduan sesuai kata cari dan filter status
    fun loadPengaduan(jeda: Long = 0L) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            delay(jeda)
            if (statusUiPengaduan !is StatusDaftar.Success) statusUiPengaduan = StatusDaftar.Loading
            sedangMemuat = true
            loadRingkasan()
            statusUiPengaduan = ambilDaftar {
                repositoryPengaduan.daftarPengaduan(
                    cari = rapikanTeks(kataCari).ifBlank { null },
                    status = filterStatus.ifBlank { null }
                )
            }
            sedangMemuat = false
        }
    }

    // Ringkasan tidak menghentikan daftar jika gagal dimuat
    private suspend fun loadRingkasan() {
        try {
            val respon = repositoryPengaduan.ringkasanPengaduan()
            respon.body()?.data?.let { if (respon.isSuccessful) ringkasan = it }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return
        }
    }

    // Pencarian dijalankan setelah pengguna berhenti mengetik sebentar
    fun updateKataCari(kata: String) {
        kataCari = kata.take(MAKS_CARI_PENGADUAN)
        loadPengaduan(jeda = 400L)
    }

    fun pilihStatus(status: String) {
        filterStatus = status
        loadPengaduan()
    }
}