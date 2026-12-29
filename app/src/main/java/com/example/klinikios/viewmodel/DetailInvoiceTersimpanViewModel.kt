package com.example.klinikios.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.R
import com.example.klinikios.modeldata.InvoiceTersimpan
import com.example.klinikios.repositori.RepositoryInvoiceTersimpan
import com.example.klinikios.uicontroller.route.DestinasiDetailInvoiceTersimpan
import kotlinx.coroutines.launch

// Mengelola isi satu berkas invoice tersimpan
class DetailInvoiceTersimpanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryInvoiceTersimpan: RepositoryInvoiceTersimpan
) : ViewModel() {

    // Nama berkas yang dikirim lewat route
    private val namaBerkas: String = checkNotNull(savedStateHandle[DestinasiDetailInvoiceTersimpan.itemIdArg])

    var isi by mutableStateOf<InvoiceTersimpan?>(null)
        private set

    var statusMuat: StatusMuat by mutableStateOf(StatusMuat.Loading)
        private set

    init {
        loadBerkas()
    }

    // Membaca berkas, jika rusak atau tidak ada ditampilkan pesan File tidak dapat dibuka
    fun loadBerkas() {
        viewModelScope.launch {
            statusMuat = StatusMuat.Loading
            val hasil = runCatching { repositoryInvoiceTersimpan.baca(namaBerkas) }.getOrNull()
            isi = hasil
            statusMuat = if (hasil != null) StatusMuat.Selesai else StatusMuat.Error(R.string.file_tidak_dapat_dibuka)
        }
    }
}