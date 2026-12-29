package com.example.klinikios.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.modeldata.DataInvoice
import com.example.klinikios.modeldata.MAKS_CARI_INVOICE
import com.example.klinikios.repositori.RepositoryInvoice
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Mengelola daftar dan pencarian invoice untuk Admin
class InvoiceViewModel(private val repositoryInvoice: RepositoryInvoice) : ViewModel() {

    var statusUiInvoice: StatusDaftar<DataInvoice> by mutableStateOf(StatusDaftar.Loading)
        private set

    var kataCari by mutableStateOf("")
        private set

    var sedangMemuat by mutableStateOf(false)
        private set

    private var jobMuat: Job? = null

    // Mengambil daftar invoice berdasarkan nomor invoice atau nama pelanggan
    fun loadInvoice(jeda: Long = 0L) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            delay(jeda)
            if (statusUiInvoice !is StatusDaftar.Success) statusUiInvoice = StatusDaftar.Loading
            sedangMemuat = true
            statusUiInvoice = ambilDaftar {
                repositoryInvoice.daftarInvoice(cari = rapikanTeks(kataCari).ifBlank { null })
            }
            sedangMemuat = false
        }
    }

    // Pencarian dijalankan setelah pengguna berhenti mengetik sebentar
    fun updateKataCari(kata: String) {
        kataCari = kata.take(MAKS_CARI_INVOICE)
        loadInvoice(jeda = 400L)
    }
}