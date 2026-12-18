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

// Status proses registrasi
sealed interface StatusRegistrasi {
    object Idle : StatusRegistrasi
    object Loading : StatusRegistrasi
    object Success : StatusRegistrasi
    data class Error(
        val pesanServer: String? = null,
        @StringRes val pesanRes: Int = R.string.registrasi_gagal
    ) : StatusRegistrasi
}

// Mengelola isian, validasi, dan proses registrasi
class RegistrasiViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    private val polaNama = Regex("^[A-Za-z]+(?: [A-Za-z]+)*$")
    private val polaEmail = Regex(
        "^[A-Za-z0-9]+(?:[._%+-][A-Za-z0-9]+)*@[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*" +
            "(?:\\.[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*)*\\.[A-Za-z]{2,}$"
    )
    private val polaNoHp = Regex("^08\\d{8,11}$")

    var uiStateRegistrasi by mutableStateOf(UIStateRegistrasi())
        private set

    var statusRegistrasi: StatusRegistrasi by mutableStateOf(StatusRegistrasi.Idle)
        private set

    // Tombol Daftar aktif jika semua isian sudah terisi
    private fun isianLengkap(detail: DetailRegistrasi): Boolean {
        return with(detail) {
            nama.isNotBlank() && email.isNotBlank() && noHp.isNotBlank() &&
                kataSandi.isNotBlank() && konfirmasiKataSandi.isNotBlank()
        }
    }

    // Merapikan nama: spasi di awal dan akhir dibuang, spasi berlebih dijadikan satu
    private fun rapikanNama(nama: String): String = nama.trim().replace(Regex("\\s+"), " ")

    // Nama 3–100 karakter dan hanya berisi huruf serta spasi
    @StringRes
    private fun errorNama(nama: String): Int? {
        return when {
            nama.length !in 3..100 -> R.string.error_nama
            !polaNama.matches(nama) -> R.string.error_nama_huruf
            else -> null
        }
    }

    // Email maksimal 100 karakter dengan format yang sama seperti backend
    private fun emailValid(email: String): Boolean {
        return email.length <= 100 && polaEmail.matches(email)
    }

    // Kata sandi minimal 8 karakter dan berisi huruf serta angka
    private fun kataSandiValid(kataSandi: String): Boolean {
        return kataSandi.length >= 8 &&
            kataSandi.any { it in 'a'..'z' || it in 'A'..'Z' } &&
            kataSandi.any { it in '0'..'9' }
    }

    // Memeriksa aturan setiap isian registrasi
    private fun validasiIsian(detail: DetailRegistrasi): ErrorRegistrasi {
        return with(detail) {
            ErrorRegistrasi(
                nama = errorNama(rapikanNama(nama)),
                email = if (!emailValid(email.trim())) R.string.error_email else null,
                noHp = if (!polaNoHp.matches(noHp.trim())) R.string.error_no_hp else null,
                kataSandi = if (!kataSandiValid(kataSandi)) R.string.error_kata_sandi else null,
                konfirmasiKataSandi = if (konfirmasiKataSandi != kataSandi) R.string.error_konfirmasi else null
            )
        }
    }

    // Memperbarui isian, pesan kesalahan diperiksa ulang jika sebelumnya sudah tampil
    fun updateUiState(detailRegistrasi: DetailRegistrasi) {
        val errorSebelumnya = uiStateRegistrasi.errorRegistrasi
        uiStateRegistrasi = UIStateRegistrasi(
            detailRegistrasi = detailRegistrasi,
            errorRegistrasi = if (errorSebelumnya.adaError) validasiIsian(detailRegistrasi) else ErrorRegistrasi(),
            isEntryValid = isianLengkap(detailRegistrasi)
        )
    }

    // Mengirim data registrasi jika semua isian valid
    suspend fun registrasi() {
        val detail = uiStateRegistrasi.detailRegistrasi
        val error = validasiIsian(detail)
        if (error.adaError) {
            uiStateRegistrasi = uiStateRegistrasi.copy(errorRegistrasi = error)
            return
        }

        statusRegistrasi = StatusRegistrasi.Loading
        statusRegistrasi = try {
            val respon = repositoryAuth.registrasi(
                nama = rapikanNama(detail.nama),
                email = detail.email.trim(),
                noHp = detail.noHp.trim(),
                kataSandi = detail.kataSandi,
                konfirmasiKataSandi = detail.konfirmasiKataSandi
            )
            if (respon.isSuccessful) {
                StatusRegistrasi.Success
            } else {
                StatusRegistrasi.Error(pesanServer = ambilPesanError(respon.errorBody()?.string()))
            }
        } catch (e: IOException) {
            StatusRegistrasi.Error(pesanRes = R.string.server_tidak_terhubung)
        } catch (e: Exception) {
            StatusRegistrasi.Error(pesanRes = R.string.terjadi_kesalahan)
        }
    }
}

// State form registrasi
data class UIStateRegistrasi(
    val detailRegistrasi: DetailRegistrasi = DetailRegistrasi(),
    val errorRegistrasi: ErrorRegistrasi = ErrorRegistrasi(),
    val isEntryValid: Boolean = false
)

// Isian form registrasi
data class DetailRegistrasi(
    val nama: String = "",
    val email: String = "",
    val noHp: String = "",
    val kataSandi: String = "",
    val konfirmasiKataSandi: String = ""
)

// Pesan kesalahan untuk setiap isian, null jika isian sudah benar
data class ErrorRegistrasi(
    @StringRes val nama: Int? = null,
    @StringRes val email: Int? = null,
    @StringRes val noHp: Int? = null,
    @StringRes val kataSandi: Int? = null,
    @StringRes val konfirmasiKataSandi: Int? = null
) {
    val adaError: Boolean
        get() = listOf(nama, email, noHp, kataSandi, konfirmasiKataSandi).any { it != null }
}