package com.example.klinikios.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.klinikios.modeldata.DataLogin
import com.example.klinikios.modeldata.DataPengguna
import com.example.klinikios.modeldata.DataRefresh
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// File DataStore untuk menyimpan sesi login
private val Context.dataStoreSesi: DataStore<Preferences> by preferencesDataStore(name = "sesi_login")

// Menyimpan token dan data pengguna di DataStore agar sesi tetap ada saat aplikasi dibuka lagi
class SesiLogin(private val context: Context) {

    private companion object {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val ID_PENGGUNA = intPreferencesKey("id_pengguna")
        val NAMA = stringPreferencesKey("nama")
        val PERAN = stringPreferencesKey("peran")
    }

    // Data pengguna yang sedang login
    val pengguna: Flow<DataPengguna> = context.dataStoreSesi.data.map { pref ->
        DataPengguna(
            idPengguna = pref[ID_PENGGUNA] ?: 0,
            nama = pref[NAMA] ?: "",
            peran = pref[PERAN] ?: ""
        )
    }

    // Mengambil access token yang tersimpan
    suspend fun ambilAccessToken(): String =
        context.dataStoreSesi.data.first()[ACCESS_TOKEN] ?: ""

    // Mengambil refresh token yang tersimpan
    suspend fun ambilRefreshToken(): String =
        context.dataStoreSesi.data.first()[REFRESH_TOKEN] ?: ""

    // Menyimpan token dan data pengguna setelah login berhasil
    suspend fun simpanLogin(dataLogin: DataLogin) {
        context.dataStoreSesi.edit { pref ->
            pref[ACCESS_TOKEN] = dataLogin.accessToken
            pref[REFRESH_TOKEN] = dataLogin.refreshToken
            pref[ID_PENGGUNA] = dataLogin.pengguna.idPengguna
            pref[NAMA] = dataLogin.pengguna.nama
            pref[PERAN] = dataLogin.pengguna.peran
        }
    }

    // Memperbarui access token dan data pengguna setelah refresh berhasil
    suspend fun simpanRefresh(dataRefresh: DataRefresh) {
        context.dataStoreSesi.edit { pref ->
            pref[ACCESS_TOKEN] = dataRefresh.accessToken
            pref[ID_PENGGUNA] = dataRefresh.pengguna.idPengguna
            pref[NAMA] = dataRefresh.pengguna.nama
            pref[PERAN] = dataRefresh.pengguna.peran
        }
    }

    // Menghapus seluruh sesi saat logout atau sesi berakhir
    suspend fun hapus() {
        context.dataStoreSesi.edit { pref -> pref.clear() }
    }
}