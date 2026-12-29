package com.example.klinikios.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.R
import com.example.klinikios.modeldata.DataInvoice
import com.example.klinikios.modeldata.PANJANG_ALASAN
import com.example.klinikios.modeldata.UbahInvoiceRequest
import com.example.klinikios.repositori.RepositoryInvoice
import com.example.klinikios.uicontroller.route.DestinasiUbahInvoice
import kotlinx.coroutines.launch

// Mengelola form ubah biaya invoice beserta alasan perubahan
class UbahInvoiceViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryInvoice: RepositoryInvoice
) : ViewModel() {

    // Id invoice yang dikirim lewat route
    private val idInvoice: Int = checkNotNull(savedStateHandle[DestinasiUbahInvoice.itemIdArg])

    var invoice by mutableStateOf(DataInvoice())
        private set

    var uiStateBiaya by mutableStateOf(UIStateBiaya())
        private set

    var alasan by mutableStateOf("")
        private set

    var errorAlasan by mutableStateOf<Int?>(null)
        private set

    var statusMuat: StatusMuat by mutableStateOf(StatusMuat.Loading)
        private set

    var statusSimpan: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    init {
        loadInvoice()
    }

    // Mengisi form dengan biaya invoice saat ini
    fun loadInvoice() {
        viewModelScope.launch {
            statusMuat = StatusMuat.Loading
            statusMuat = ambilInvoice(idInvoice, repositoryInvoice) { data ->
                invoice = data
                uiStateBiaya = UIStateBiaya(
                    detailBiaya = DetailBiaya(data.biayaJasa.toString(), data.hargaSparepart.toString()),
                    isEntryValid = true
                )
            }
        }
    }

    fun updateBiaya(detailBiaya: DetailBiaya) {
        uiStateBiaya = uiStateBiaya.perbarui(detailBiaya)
        if (statusSimpan is StatusProses.Error) statusSimpan = StatusProses.Idle
    }

    // Alasan dibatasi 500 karakter, pesan kesalahan diperiksa ulang jika sebelumnya sudah tampil
    fun updateAlasan(teks: String) {
        alasan = teks.take(PANJANG_ALASAN.last)
        if (errorAlasan != null) errorAlasan = errorAlasanPerubahan(alasan)
        if (statusSimpan is StatusProses.Error) statusSimpan = StatusProses.Idle
    }

    // Menyimpan perubahan biaya jika isian valid, tombol yang ditekan dua kali tidak mengirim dua kali
    suspend fun ubahInvoice() {
        if (statusSimpan is StatusProses.Loading) return
        val detail = uiStateBiaya.detailBiaya
        val error = validasiBiaya(detail)
        val salahAlasan = errorAlasanPerubahan(alasan)
        if (error.adaError || salahAlasan != null) {
            uiStateBiaya = uiStateBiaya.copy(errorBiaya = error)
            errorAlasan = salahAlasan
            return
        }
        statusSimpan = StatusProses.Loading
        statusSimpan = jalankanProses {
            repositoryInvoice.ubahInvoice(
                idInvoice,
                UbahInvoiceRequest(
                    biayaJasa = detail.biayaJasa.toIntOrNull() ?: 0,
                    hargaSparepart = detail.hargaSparepart.toIntOrNull() ?: 0,
                    alasanPerubahan = alasan.trim()
                )
            )
        }
    }
}

// Alasan perubahan wajib 10–500 karakter dan memuat huruf, sama seperti backend
@StringRes
fun errorAlasanPerubahan(alasan: String): Int? {
    val rapi = alasan.trim()
    return when {
        rapi.length !in PANJANG_ALASAN -> R.string.error_alasan
        rapi.none { it in 'a'..'z' || it in 'A'..'Z' } -> R.string.error_alasan_huruf
        else -> null
    }
}