package com.example.klinikios.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.repositori.BerkasInvoice
import com.example.klinikios.repositori.RepositoryInvoiceTersimpan
import kotlinx.coroutines.launch

// Mengelola daftar invoice tersimpan milik akun yang login, dibaca tanpa koneksi internet
class InvoiceTersimpanViewModel(
    private val repositoryInvoiceTersimpan: RepositoryInvoiceTersimpan
) : ViewModel() {

    var daftarBerkas by mutableStateOf<List<BerkasInvoice>>(emptyList())
        private set

    var sedangMemuat by mutableStateOf(true)
        private set

    // Membaca ulang semua berkas di folder akun
    fun loadBerkas() {
        viewModelScope.launch {
            sedangMemuat = true
            daftarBerkas = runCatching { repositoryInvoiceTersimpan.daftar() }.getOrDefault(emptyList())
            sedangMemuat = false
        }
    }
}