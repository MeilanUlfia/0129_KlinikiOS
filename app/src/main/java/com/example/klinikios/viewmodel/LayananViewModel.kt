package com.example.klinikios.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.modeldata.DataLayanan
import com.example.klinikios.modeldata.PANJANG_NAMA_LAYANAN
import com.example.klinikios.repositori.RepositoryLayanan
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Mengelola daftar, pencarian, dan hapus layanan
class LayananViewModel(private val repositoryLayanan: RepositoryLayanan) : ViewModel() {

    var statusUiLayanan: StatusDaftar<DataLayanan> by mutableStateOf(StatusDaftar.Loading)
        private set

    var kataCari by mutableStateOf("")
        private set

    var statusHapus: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    // true saat daftar sedang dimuat ulang, misalnya ketika mencari atau setelah menghapus
    var sedangMemuat by mutableStateOf(false)
        private set

    private var jobMuat: Job? = null

    // Mengambil daftar layanan dari backend sesuai kata cari
    fun loadLayanan(jeda: Long = 0L) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            delay(jeda)
            if (statusUiLayanan !is StatusDaftar.Success) statusUiLayanan = StatusDaftar.Loading
            sedangMemuat = true
            statusUiLayanan = ambilDaftar {
                repositoryLayanan.daftarLayanan(cari = rapikanTeks(kataCari).ifBlank { null })
            }
            sedangMemuat = false
        }
    }

    // Pencarian dijalankan setelah pengguna berhenti mengetik sebentar,
    // panjangnya dibatasi sama dengan batas pencarian di backend
    fun updateKataCari(kata: String) {
        kataCari = kata.take(PANJANG_NAMA_LAYANAN.last)
        loadLayanan(jeda = 400L)
    }

    // Menghapus layanan lalu memuat ulang daftar jika berhasil
    fun hapusLayanan(id: Int) {
        if (statusHapus is StatusProses.Loading) return
        viewModelScope.launch {
            statusHapus = StatusProses.Loading
            statusHapus = jalankanProses { repositoryLayanan.hapusLayanan(id) }
            if (statusHapus is StatusProses.Success) loadLayanan()
        }
    }

    // Menutup pesan hasil hapus
    fun selesaiHapus() {
        statusHapus = StatusProses.Idle
    }
}