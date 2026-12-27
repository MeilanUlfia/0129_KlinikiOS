package com.example.klinikios.viewmodel

import androidx.annotation.StringRes
import com.example.klinikios.R
import com.example.klinikios.modeldata.ResponseApi
import com.example.klinikios.modeldata.ambilPesanError
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

// Status tampilan daftar data dari backend
sealed interface StatusDaftar<out T> {
    data class Success<T>(val data: List<T>) : StatusDaftar<T>
    data class Error(@StringRes val pesanRes: Int) : StatusDaftar<Nothing>
    object Loading : StatusDaftar<Nothing>
    object SesiBerakhir : StatusDaftar<Nothing>
}

// Status saat mengambil satu data untuk form ubah
sealed interface StatusMuat {
    object Loading : StatusMuat
    object Selesai : StatusMuat
    data class Error(@StringRes val pesanRes: Int) : StatusMuat
    object SesiBerakhir : StatusMuat
}

// Status proses simpan, ubah, dan hapus data
sealed interface StatusProses {
    object Idle : StatusProses
    object Loading : StatusProses
    object Success : StatusProses
    data class Error(
        val pesanServer: String? = null,
        @StringRes val pesanRes: Int = R.string.terjadi_kesalahan
    ) : StatusProses
    object SesiBerakhir : StatusProses
}

// Mengambil daftar data dari backend lalu mengubahnya menjadi StatusDaftar
suspend fun <T> ambilDaftar(
    request: suspend () -> Response<ResponseApi<List<T>>>
): StatusDaftar<T> = try {
    val respon = request()
    val data = respon.body()?.data
    when {
        respon.isSuccessful && data != null -> StatusDaftar.Success(data)
        respon.code() == 401 -> StatusDaftar.SesiBerakhir
        else -> StatusDaftar.Error(R.string.gagal_memuat)
    }
} catch (e: CancellationException) {
    throw e
} catch (e: IOException) {
    StatusDaftar.Error(R.string.server_tidak_terhubung)
} catch (e: Exception) {
    StatusDaftar.Error(R.string.terjadi_kesalahan)
}

// Menjalankan request simpan, ubah, atau hapus lalu mengubahnya menjadi StatusProses
suspend fun jalankanProses(request: suspend () -> Response<*>): StatusProses = try {
    val respon = request()
    when {
        respon.isSuccessful -> StatusProses.Success
        respon.code() == 401 -> StatusProses.SesiBerakhir
        else -> StatusProses.Error(pesanServer = ambilPesanError(respon.errorBody()?.string()))
    }
} catch (e: CancellationException) {
    throw e
} catch (e: IOException) {
    StatusProses.Error(pesanRes = R.string.server_tidak_terhubung)
} catch (e: Exception) {
    StatusProses.Error()
}

// Merapikan teks: spasi di awal dan akhir dibuang, spasi berlebih dijadikan satu
fun rapikanTeks(teks: String): String = teks.trim().replace(Regex("\\s+"), " ")

// Nama data master diawali huruf atau angka, berisi huruf, angka, spasi, titik, tanda hubung,
// atau tanda kurung, dan memuat minimal satu huruf (sama dengan validasi backend)
fun namaDataValid(nama: String): Boolean =
    Regex("^[A-Za-z0-9][A-Za-z0-9 .()-]*$").matches(nama) &&
        nama.any { it in 'a'..'z' || it in 'A'..'Z' }

// Memeriksa nama data master, mengembalikan pesan kesalahan atau null jika benar
@StringRes
fun errorNamaData(nama: String, panjang: IntRange, @StringRes errorPanjang: Int, @StringRes errorKarakter: Int): Int? {
    val rapi = rapikanTeks(nama)
    return when {
        rapi.length !in panjang -> errorPanjang
        !namaDataValid(rapi) -> errorKarakter
        else -> null
    }
}

// Memeriksa nominal rupiah, mengembalikan pesan kesalahan atau null jika benar
@StringRes
fun errorNominal(nominal: String, batas: IntRange, @StringRes error: Int): Int? {
    val angka = nominal.toIntOrNull()
    return if (angka == null || angka !in batas) error else null
}

// Hanya menyisakan angka 0–9 tanpa nol di depan, maksimal 9 digit agar nilai di atas batas
// tetap terbaca dan ditolak dengan pesan kesalahan, bukan terpotong diam-diam
fun saringAngka(teks: String, maksimal: Int = 9): String =
    teks.filter { it in '0'..'9' }.trimStart('0').take(maksimal)