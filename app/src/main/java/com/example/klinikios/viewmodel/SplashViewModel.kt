package com.example.klinikios.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.klinikios.repositori.RepositoryAuth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

// Hasil pemeriksaan sesi di halaman Splash
sealed interface StatusSplash {
    object Memeriksa : StatusSplash
    object KeLogin : StatusSplash
    data class KeBeranda(val peran: String) : StatusSplash
}

// Menentukan halaman pertama saat aplikasi dibuka
class SplashViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var statusSplash: StatusSplash by mutableStateOf(StatusSplash.Memeriksa)
        private set

    init {
        periksaSesi()
    }

    // Memeriksa refresh token untuk menentukan halaman pertama
    private fun periksaSesi() {
        viewModelScope.launch {
            if (!repositoryAuth.sudahLogin()) {
                statusSplash = StatusSplash.KeLogin
                return@launch
            }
            statusSplash = try {
                val respon = repositoryAuth.refresh()
                val dataRefresh = respon.body()?.data
                when {
                    respon.isSuccessful && dataRefresh != null ->
                        StatusSplash.KeBeranda(dataRefresh.pengguna.peran)
                    respon.code() == 401 -> StatusSplash.KeLogin
                    else -> berandaDariSesi()
                }
            } catch (e: IOException) {
                berandaDariSesi()
            } catch (e: Exception) {
                StatusSplash.KeLogin
            }
        }
    }

    // Saat server tidak dapat dihubungi, peran diambil dari sesi yang tersimpan
    private suspend fun berandaDariSesi(): StatusSplash {
        val peran = repositoryAuth.pengguna.first().peran
        return if (peran.isBlank()) StatusSplash.KeLogin else StatusSplash.KeBeranda(peran)
    }
}