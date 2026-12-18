package com.example.klinikios.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.R
import com.example.klinikios.modeldata.DataPengguna
import com.example.klinikios.repositori.RepositoryAuth
import kotlinx.coroutines.launch
import java.io.IOException

// Status tampilan halaman Profil
sealed interface StatusUiProfil {
    data class Success(val pengguna: DataPengguna) : StatusUiProfil
    data class Error(@StringRes val pesanRes: Int) : StatusUiProfil
    object Loading : StatusUiProfil
    object SesiBerakhir : StatusUiProfil
}

// Mengelola data profil dan proses keluar
class ProfilViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var statusUiProfil: StatusUiProfil by mutableStateOf(StatusUiProfil.Loading)
        private set

    var sedangKeluar by mutableStateOf(false)
        private set

    init {
        loadProfil()
    }

    // Mengambil nama, email, dan nomor HP dari backend
    fun loadProfil() {
        viewModelScope.launch {
            statusUiProfil = StatusUiProfil.Loading
            statusUiProfil = try {
                val respon = repositoryAuth.profil()
                val pengguna = respon.body()?.data
                when {
                    respon.isSuccessful && pengguna != null -> StatusUiProfil.Success(pengguna)
                    respon.code() == 401 -> StatusUiProfil.SesiBerakhir
                    else -> StatusUiProfil.Error(R.string.gagal_memuat)
                }
            } catch (e: IOException) {
                StatusUiProfil.Error(R.string.server_tidak_terhubung)
            } catch (e: Exception) {
                StatusUiProfil.Error(R.string.terjadi_kesalahan)
            }
        }
    }

    // Logout di server lalu menghapus sesi di perangkat
    suspend fun keluar() {
        sedangKeluar = true
        runCatching { repositoryAuth.logout() }
        sedangKeluar = false
    }
}