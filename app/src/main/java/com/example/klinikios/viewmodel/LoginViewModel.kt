package com.example.klinikios.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.klinikios.R
import com.example.klinikios.modeldata.ambilPesanError
import com.example.klinikios.repositori.RepositoryAuth
import java.io.IOException

// Status proses login
sealed interface StatusLogin {
    object Idle : StatusLogin
    object Loading : StatusLogin
    object Success : StatusLogin
    data class Error(
        val pesanServer: String? = null,
        @StringRes val pesanRes: Int = R.string.login_gagal
    ) : StatusLogin
}

// Mengelola isian dan proses login
class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiStateLogin by mutableStateOf(UIStateLogin())
        private set

    var statusLogin: StatusLogin by mutableStateOf(StatusLogin.Idle)
        private set

    // Email dan kata sandi wajib diisi
    private fun validasiInput(detailLogin: DetailLogin = uiStateLogin.detailLogin): Boolean {
        return with(detailLogin) {
            email.isNotBlank() && kataSandi.isNotBlank()
        }
    }

    // Memperbarui isian form login
    fun updateUiState(detailLogin: DetailLogin) {
        uiStateLogin =
            UIStateLogin(detailLogin = detailLogin, isEntryValid = validasiInput(detailLogin))
    }

    // Mengembalikan peran pengguna jika login berhasil, atau null jika gagal
    suspend fun login(): String? {
        if (!validasiInput()) return null

        statusLogin = StatusLogin.Loading
        var peran: String? = null
        statusLogin = try {
            val respon = repositoryAuth.login(
                email = uiStateLogin.detailLogin.email.trim(),
                kataSandi = uiStateLogin.detailLogin.kataSandi
            )
            val dataLogin = respon.body()?.data
            if (respon.isSuccessful && dataLogin != null) {
                peran = dataLogin.pengguna.peran
                StatusLogin.Success
            } else {
                StatusLogin.Error(pesanServer = ambilPesanError(respon.errorBody()?.string()))
            }
        } catch (e: IOException) {
            StatusLogin.Error(pesanRes = R.string.server_tidak_terhubung)
        } catch (e: Exception) {
            StatusLogin.Error(pesanRes = R.string.terjadi_kesalahan)
        }
        return peran
    }
}

// State form login
data class UIStateLogin(
    val detailLogin: DetailLogin = DetailLogin(),
    val isEntryValid: Boolean = false
)

// Isian form login
data class DetailLogin(
    val email: String = "",
    val kataSandi: String = ""
)