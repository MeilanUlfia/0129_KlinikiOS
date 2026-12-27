package com.example.klinikios.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.modeldata.DataPerangkat
import com.example.klinikios.modeldata.PANJANG_NAMA_MODEL
import com.example.klinikios.repositori.RepositoryPerangkat
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Mengelola daftar, pencarian, filter, dan hapus perangkat
class PerangkatViewModel(private val repositoryPerangkat: RepositoryPerangkat) : ViewModel() {

    var statusUiPerangkat: StatusDaftar<DataPerangkat> by mutableStateOf(StatusDaftar.Loading)
        private set

    var kataCari by mutableStateOf("")
        private set

    // null berarti semua kategori
    var filterKategori by mutableStateOf<String?>(null)
        private set

    var statusHapus: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    // true saat daftar sedang dimuat ulang, misalnya ketika mencari atau setelah menghapus
    var sedangMemuat by mutableStateOf(false)
        private set

    private var jobMuat: Job? = null

    // Mengambil daftar perangkat dari backend sesuai kata cari dan filter
    fun loadPerangkat(jeda: Long = 0L) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            delay(jeda)
            if (statusUiPerangkat !is StatusDaftar.Success) statusUiPerangkat = StatusDaftar.Loading
            sedangMemuat = true
            statusUiPerangkat = ambilDaftar {
                repositoryPerangkat.daftarPerangkat(
                    cari = rapikanTeks(kataCari).ifBlank { null },
                    kategori = filterKategori
                )
            }
            sedangMemuat = false
        }
    }

    // Pencarian dijalankan setelah pengguna berhenti mengetik sebentar,
    // panjangnya dibatasi sama dengan batas pencarian di backend
    fun updateKataCari(kata: String) {
        kataCari = kata.take(PANJANG_NAMA_MODEL.last)
        loadPerangkat(jeda = 400L)
    }

    fun pilihKategori(kategori: String?) {
        filterKategori = kategori
        loadPerangkat()
    }

    // Menghapus perangkat lalu memuat ulang daftar jika berhasil
    fun hapusPerangkat(id: Int) {
        if (statusHapus is StatusProses.Loading) return
        viewModelScope.launch {
            statusHapus = StatusProses.Loading
            statusHapus = jalankanProses { repositoryPerangkat.hapusPerangkat(id) }
            if (statusHapus is StatusProses.Success) loadPerangkat()
        }
    }

    // Menutup pesan hasil hapus
    fun selesaiHapus() {
        statusHapus = StatusProses.Idle
    }
}