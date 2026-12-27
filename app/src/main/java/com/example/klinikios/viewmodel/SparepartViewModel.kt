package com.example.klinikios.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.R
import com.example.klinikios.modeldata.DataLayanan
import com.example.klinikios.modeldata.DataPerangkat
import com.example.klinikios.modeldata.DataSparepart
import com.example.klinikios.modeldata.PANJANG_NAMA_SPAREPART
import com.example.klinikios.repositori.RepositoryLayanan
import com.example.klinikios.repositori.RepositoryPerangkat
import com.example.klinikios.repositori.RepositorySparepart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Mengelola daftar, pencarian, filter, dan hapus sparepart
class SparepartViewModel(
    private val repositorySparepart: RepositorySparepart,
    private val repositoryPerangkat: RepositoryPerangkat,
    private val repositoryLayanan: RepositoryLayanan
) : ViewModel() {

    var statusUiSparepart: StatusDaftar<DataSparepart> by mutableStateOf(StatusDaftar.Loading)
        private set

    var kataCari by mutableStateOf("")
        private set

    // 0 berarti semua perangkat atau semua layanan
    var filterPerangkat by mutableStateOf(0)
        private set

    var filterLayanan by mutableStateOf(0)
        private set

    // Daftar perangkat dan layanan untuk pilihan filter
    var pilihan by mutableStateOf(PilihanSparepart())
        private set

    var statusHapus: StatusProses by mutableStateOf(StatusProses.Idle)
        private set

    // true saat daftar sedang dimuat ulang, misalnya ketika mencari atau setelah menghapus
    var sedangMemuat by mutableStateOf(false)
        private set

    private var jobMuat: Job? = null

    // Mengambil daftar sparepart dari backend sesuai kata cari dan filter
    fun loadSparepart(jeda: Long = 0L) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            delay(jeda)
            if (statusUiSparepart !is StatusDaftar.Success) statusUiSparepart = StatusDaftar.Loading
            sedangMemuat = true
            statusUiSparepart = ambilDaftar {
                repositorySparepart.daftarSparepart(
                    cari = rapikanTeks(kataCari).ifBlank { null },
                    idPerangkat = filterPerangkat.takeIf { it > 0 },
                    idLayanan = filterLayanan.takeIf { it > 0 }
                )
            }
            sedangMemuat = false
        }
    }

    // Mengambil pilihan filter, jika gagal filter tetap dapat dipakai dengan pilihan Semua
    fun loadPilihan() {
        viewModelScope.launch {
            val (status, hasil) = ambilPilihanSparepart(repositoryPerangkat, repositoryLayanan)
            if (status is StatusMuat.Selesai) pilihan = hasil
        }
    }

    // Pencarian dijalankan setelah pengguna berhenti mengetik sebentar,
    // panjangnya dibatasi sama dengan batas pencarian di backend
    fun updateKataCari(kata: String) {
        kataCari = kata.take(PANJANG_NAMA_SPAREPART.last)
        loadSparepart(jeda = 400L)
    }

    fun pilihPerangkat(idPerangkat: Int) {
        filterPerangkat = idPerangkat
        loadSparepart()
    }

    fun pilihLayanan(idLayanan: Int) {
        filterLayanan = idLayanan
        loadSparepart()
    }

    // Menghapus sparepart lalu memuat ulang daftar jika berhasil
    fun hapusSparepart(id: Int) {
        if (statusHapus is StatusProses.Loading) return
        viewModelScope.launch {
            statusHapus = StatusProses.Loading
            statusHapus = jalankanProses { repositorySparepart.hapusSparepart(id) }
            if (statusHapus is StatusProses.Success) loadSparepart()
        }
    }

    // Menutup pesan hasil hapus
    fun selesaiHapus() {
        statusHapus = StatusProses.Idle
    }
}

// Daftar perangkat dan layanan yang dipakai sebagai pilihan pada filter dan form sparepart
data class PilihanSparepart(
    val daftarPerangkat: List<DataPerangkat> = emptyList(),
    val daftarLayanan: List<DataLayanan> = emptyList()
)

// Mengambil semua perangkat dan layanan, hasilnya berupa status muat dan pilihan yang didapat
suspend fun ambilPilihanSparepart(
    repositoryPerangkat: RepositoryPerangkat,
    repositoryLayanan: RepositoryLayanan
): Pair<StatusMuat, PilihanSparepart> {
    val perangkat = ambilDaftar { repositoryPerangkat.daftarPerangkat(cari = null, kategori = null) }
    val layanan = ambilDaftar { repositoryLayanan.daftarLayanan(cari = null) }
    return when {
        perangkat is StatusDaftar.SesiBerakhir || layanan is StatusDaftar.SesiBerakhir ->
            StatusMuat.SesiBerakhir to PilihanSparepart()
        perangkat is StatusDaftar.Error -> StatusMuat.Error(perangkat.pesanRes) to PilihanSparepart()
        layanan is StatusDaftar.Error -> StatusMuat.Error(layanan.pesanRes) to PilihanSparepart()
        perangkat is StatusDaftar.Success && layanan is StatusDaftar.Success ->
            StatusMuat.Selesai to PilihanSparepart(perangkat.data, layanan.data)
        else -> StatusMuat.Error(R.string.terjadi_kesalahan) to PilihanSparepart()
    }
}