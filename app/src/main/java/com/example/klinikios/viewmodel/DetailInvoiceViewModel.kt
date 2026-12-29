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
import com.example.klinikios.uicontroller.route.DestinasiDetailInvoice
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

// Mengelola detail dan hapus invoice untuk Admin
class DetailInvoiceViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryInvoice: RepositoryInvoice
) : ViewModel() {

    // Id invoice yang dikirim lewat route
    private val idInvoice: Int = checkNotNull(savedStateHandle[DestinasiDetailInvoice.itemIdArg])

    var invoice by mutableStateOf(DataInvoice())
        private set

    var statusMuat: StatusMuat by mutableStateOf(StatusMuat.Loading)
        private set

    var statusHapus: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    // Mengambil detail invoice terbaru dari backend
    fun loadInvoice() {
        viewModelScope.launch {
            if (statusMuat !is StatusMuat.Selesai) statusMuat = StatusMuat.Loading
            statusMuat = ambilInvoice(idInvoice, repositoryInvoice) { invoice = it }
        }
    }

    // Menghapus invoice, backend mengembalikan status pengaduan menjadi Diadukan
    fun hapusInvoice() {
        if (statusHapus is StatusProses.Loading) return
        viewModelScope.launch {
            statusHapus = StatusProses.Loading
            statusHapus = jalankanProses { repositoryInvoice.hapusInvoice(idInvoice) }
        }
    }

    // Menutup pesan hasil hapus
    fun selesaiHapus() {
        statusHapus = StatusProses.Idle
    }
}

// Mengambil satu invoice, hasilnya diberikan ke simpan dan statusnya dikembalikan
suspend fun ambilInvoice(
    id: Int,
    repositoryInvoice: RepositoryInvoice,
    simpan: (DataInvoice) -> Unit
): StatusMuat = try {
    val respon = repositoryInvoice.detailInvoice(id)
    val data = respon.body()?.data
    when {
        respon.isSuccessful && data != null -> {
            simpan(data)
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