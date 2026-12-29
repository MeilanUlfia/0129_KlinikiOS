package com.example.klinikios.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.R
import com.example.klinikios.modeldata.BATAS_BIAYA_JASA
import com.example.klinikios.modeldata.BATAS_HARGA_SPAREPART
import com.example.klinikios.modeldata.DataCekSparepart
import com.example.klinikios.modeldata.MAKS_CATATAN_ADMIN
import com.example.klinikios.modeldata.TerbitkanInvoiceRequest
import com.example.klinikios.repositori.RepositoryInvoice
import com.example.klinikios.repositori.RepositoryPengaduan
import com.example.klinikios.uicontroller.route.DestinasiTerbitkanInvoice
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

// Mengelola form terbitkan invoice yang terisi otomatis dari hasil Cek Sparepart
class TerbitkanInvoiceViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPengaduan: RepositoryPengaduan,
    private val repositoryInvoice: RepositoryInvoice
) : ViewModel() {

    private val idPengaduan: Int = checkNotNull(savedStateHandle[DestinasiTerbitkanInvoice.idPengaduanArg])
    private val idLayanan: Int = checkNotNull(savedStateHandle[DestinasiTerbitkanInvoice.idLayananArg])

    // Nama perangkat, layanan, dan sparepart yang akan disalin ke invoice
    var dataSparepart by mutableStateOf(DataCekSparepart())
        private set

    var uiStateBiaya by mutableStateOf(UIStateBiaya())
        private set

    var catatan by mutableStateOf("")
        private set

    var errorCatatan by mutableStateOf<Int?>(null)
        private set

    var statusMuat: StatusMuat by mutableStateOf(StatusMuat.Loading)
        private set

    var statusSimpan: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    // Id invoice yang baru diterbitkan, dipakai untuk membuka halaman invoice tersebut
    var idInvoiceBaru by mutableStateOf<Int?>(null)
        private set

    init {
        loadSparepart()
    }

    // Mengisi form dengan biaya jasa dan harga sparepart dari data master
    fun loadSparepart() {
        viewModelScope.launch {
            statusMuat = StatusMuat.Loading
            statusMuat = try {
                val respon = repositoryPengaduan.cekSparepart(idPengaduan, idLayanan)
                val data = respon.body()?.data
                when {
                    respon.isSuccessful && data != null -> {
                        dataSparepart = data
                        uiStateBiaya = UIStateBiaya(
                            detailBiaya = DetailBiaya(data.biayaJasa.toString(), data.hargaSparepart.toString()),
                            isEntryValid = true
                        )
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
        }
    }

    fun updateBiaya(detailBiaya: DetailBiaya) {
        uiStateBiaya = uiStateBiaya.perbarui(detailBiaya)
        if (statusSimpan is StatusProses.Error) statusSimpan = StatusProses.Idle
    }

    fun updateCatatan(teks: String) {
        catatan = teks.take(MAKS_CATATAN_ADMIN)
        if (errorCatatan != null) errorCatatan = errorCatatanAdmin(catatan)
        if (statusSimpan is StatusProses.Error) statusSimpan = StatusProses.Idle
    }

    // Menerbitkan invoice jika biaya dan catatan valid, tombol yang ditekan dua kali tidak mengirim dua kali
    suspend fun terbitkanInvoice() {
        if (statusSimpan is StatusProses.Loading) return
        val detail = uiStateBiaya.detailBiaya
        val error = validasiBiaya(detail)
        val salahCatatan = errorCatatanAdmin(catatan)
        if (error.adaError || salahCatatan != null) {
            uiStateBiaya = uiStateBiaya.copy(errorBiaya = error)
            errorCatatan = salahCatatan
            return
        }
        statusSimpan = StatusProses.Loading
        statusSimpan = jalankanProses {
            repositoryInvoice.terbitkanInvoice(
                TerbitkanInvoiceRequest(
                    idPengaduan = idPengaduan,
                    idLayanan = idLayanan,
                    biayaJasa = detail.biayaJasa.toIntOrNull() ?: 0,
                    hargaSparepart = detail.hargaSparepart.toIntOrNull() ?: 0,
                    catatanAdmin = catatan.trim().ifBlank { null }
                )
            ).also { respon -> idInvoiceBaru = respon.body()?.data?.idInvoice }
        }
    }
}

// State isian biaya jasa dan harga sparepart pada form invoice
data class UIStateBiaya(
    val detailBiaya: DetailBiaya = DetailBiaya(),
    val errorBiaya: ErrorBiaya = ErrorBiaya(),
    val isEntryValid: Boolean = false
)

// Isian biaya sebagai teks angka dari kolom input
data class DetailBiaya(
    val biayaJasa: String = "",
    val hargaSparepart: String = ""
) {
    // Total dihitung dari isian yang sudah berupa angka, null jika salah satunya belum diisi
    val total: Int?
        get() {
            val jasa = biayaJasa.toIntOrNull() ?: return null
            val harga = hargaSparepart.toIntOrNull() ?: return null
            return jasa + harga
        }
}

// Pesan kesalahan biaya, null jika isian sudah benar
data class ErrorBiaya(
    @StringRes val biayaJasa: Int? = null,
    @StringRes val hargaSparepart: Int? = null
) {
    val adaError: Boolean
        get() = biayaJasa != null || hargaSparepart != null
}

// Batas biaya invoice sama dengan batas data master Layanan dan Sparepart
fun validasiBiaya(detail: DetailBiaya): ErrorBiaya = ErrorBiaya(
    biayaJasa = errorNominal(detail.biayaJasa, BATAS_BIAYA_JASA, R.string.error_biaya_jasa),
    hargaSparepart = errorNominal(detail.hargaSparepart, BATAS_HARGA_SPAREPART, R.string.error_harga_sparepart)
)

// Membuat state baru dari isian biaya terbaru
fun UIStateBiaya.perbarui(detail: DetailBiaya): UIStateBiaya = UIStateBiaya(
    detailBiaya = detail,
    errorBiaya = if (errorBiaya.adaError) validasiBiaya(detail) else ErrorBiaya(),
    isEntryValid = detail.biayaJasa.isNotBlank() && detail.hargaSparepart.isNotBlank()
)