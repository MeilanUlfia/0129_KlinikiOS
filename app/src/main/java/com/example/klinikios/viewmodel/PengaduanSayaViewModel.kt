package com.example.klinikios.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.modeldata.DataPengaduan
import com.example.klinikios.repositori.RepositoryAuth
import com.example.klinikios.repositori.RepositoryPengaduan
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Mengelola daftar pengaduan milik Pelanggan yang sedang login
class PengaduanSayaViewModel(
    private val repositoryPengaduan: RepositoryPengaduan,
    repositoryAuth: RepositoryAuth
) : ViewModel() {

    var statusUiPengaduan: StatusDaftar<DataPengaduan> by mutableStateOf(StatusDaftar.Loading)
        private set

    // Nama dari sesi login untuk sapaan di atas halaman
    val namaPengguna: StateFlow<String> = repositoryAuth.pengguna
        .map { it.nama }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    // Mengambil pengaduan milik Pelanggan, backend mengurutkan dari yang terbaru
    fun loadPengaduan() {
        viewModelScope.launch {
            if (statusUiPengaduan !is StatusDaftar.Success) statusUiPengaduan = StatusDaftar.Loading
            statusUiPengaduan = ambilDaftar { repositoryPengaduan.daftarPengaduan(cari = null, status = null) }
        }
    }
}