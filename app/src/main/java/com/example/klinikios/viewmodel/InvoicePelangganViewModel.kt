package com.example.klinikios.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.R
import com.example.klinikios.modeldata.DataInvoice
import com.example.klinikios.repositori.RepositoryInvoice
import com.example.klinikios.repositori.RepositoryInvoiceTersimpan
import com.example.klinikios.uicontroller.route.DestinasiInvoicePelanggan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Mengelola invoice milik Pelanggan dan penyimpanannya ke perangkat
class InvoicePelangganViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryInvoice: RepositoryInvoice,
    private val repositoryInvoiceTersimpan: RepositoryInvoiceTersimpan
) : ViewModel() {

    // Id invoice yang dikirim lewat route
    private val idInvoice: Int = checkNotNull(savedStateHandle[DestinasiInvoicePelanggan.itemIdArg])

    var invoice by mutableStateOf(DataInvoice())
        private set

    var statusMuat: StatusMuat by mutableStateOf(StatusMuat.Loading)
        private set

    var statusSimpan: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    init {
        loadInvoice()
    }

    // Mengambil invoice dari backend, backend memastikan invoice ini milik Pelanggan yang login
    fun loadInvoice() {
        viewModelScope.launch {
            statusMuat = StatusMuat.Loading
            statusMuat = ambilInvoice(idInvoice, repositoryInvoice) { invoice = it }
        }
    }

    // Menyimpan invoice sebagai berkas JSON di folder akun, berkas lama ditimpa
    fun simpanKePerangkat() {
        if (statusSimpan is StatusProses.Loading) return
        viewModelScope.launch {
            statusSimpan = StatusProses.Loading
            statusSimpan = try {
                repositoryInvoiceTersimpan.simpan(invoice)
                StatusProses.Success
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StatusProses.Error(pesanRes = R.string.gagal_simpan_berkas)
            }
        }
    }

    // Menutup pesan hasil simpan
    fun selesaiSimpan() {
        statusSimpan = StatusProses.Idle
    }
}