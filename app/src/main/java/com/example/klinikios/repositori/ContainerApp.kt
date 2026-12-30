package com.example.klinikios.repositori

import android.app.Application
import android.content.Context
import com.example.klinikios.BuildConfig
import com.example.klinikios.apiservice.ServiceApiAuth
import com.example.klinikios.apiservice.ServiceApiInvoice
import com.example.klinikios.apiservice.ServiceApiLayanan
import com.example.klinikios.apiservice.ServiceApiPengaduan
import com.example.klinikios.apiservice.ServiceApiPerangkat
import com.example.klinikios.apiservice.ServiceApiSparepart
import com.example.klinikios.modeldata.RefreshRequest
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.io.IOException

// Daftar repository yang disediakan untuk seluruh aplikasi
interface ContainerApp {
    val repositoryAuth: RepositoryAuth
    val repositoryPerangkat: RepositoryPerangkat
    val repositoryLayanan: RepositoryLayanan
    val repositorySparepart: RepositorySparepart
    val repositoryPengaduan: RepositoryPengaduan
    val repositoryInvoice: RepositoryInvoice
    val repositoryInvoiceTersimpan: RepositoryInvoiceTersimpan
}

// Container yang membuat Retrofit, OkHttp, DataStore, dan semua repository
class DefaultContainerApp(context: Context) : ContainerApp {

    // Alamat backend diambil dari build.gradle.kts
    private val baseurl = BuildConfig.BASE_URL

    // Endpoint yang tidak memakai pembaruan token otomatis
    private val endpointTanpaRefresh = listOf("auth/login", "auth/registrasi", "auth/refresh")

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
    }

    // Mencatat request dan response di Logcat
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Satu sesi dipakai bersama oleh semua repository
    private val sesiLogin = SesiLogin(context)

    // Dipakai untuk membaca foto yang dipilih dari galeri
    private val contentResolver = context.contentResolver

    // Folder penyimpanan internal aplikasi untuk Invoice Tersimpan
    private val folderAplikasi = context.filesDir

    // Membuat Retrofit dengan klien OkHttp tertentu
    private fun buatRetrofit(klien: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(baseurl)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .client(klien)
        .build()

    // Service khusus untuk meminta access token baru
    private val serviceApiRefresh: ServiceApiAuth by lazy {
        buatRetrofit(OkHttpClient.Builder().addInterceptor(logging).build())
            .create(ServiceApiAuth::class.java)
    }

    // Menambahkan access token pada header Authorization setiap request
    private val penambahToken = Interceptor { chain ->
        val token = runBlocking { sesiLogin.ambilAccessToken() }
        val request = chain.request().newBuilder()
        if (token.isNotEmpty()) {
            request.header("Authorization", "Bearer $token")
        }
        chain.proceed(request.build())
    }

    // Meminta access token baru saat backend membalas 401, lalu mengulang request
    private val penyegarToken = Authenticator { _, response ->
        val path = response.request.url.encodedPath
        if (endpointTanpaRefresh.any { path.endsWith(it) } || response.priorResponse != null) {
            return@Authenticator null
        }
        runBlocking {
            try {
                val respon = serviceApiRefresh.refresh(RefreshRequest(sesiLogin.ambilRefreshToken()))
                val dataRefresh = respon.body()?.data
                if (respon.isSuccessful && dataRefresh != null) {
                    sesiLogin.simpanRefresh(dataRefresh)
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${dataRefresh.accessToken}")
                        .build()
                } else {
                    if (respon.code() == 401) sesiLogin.hapus()
                    null
                }
            } catch (e: IOException) {
                null
            }
        }
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(penambahToken)
        .addInterceptor(logging)
        .authenticator(penyegarToken)
        .build()

    private val retrofit: Retrofit = buatRetrofit(klien)

    private val serviceApiAuth: ServiceApiAuth by lazy {
        retrofit.create(ServiceApiAuth::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(serviceApiAuth, sesiLogin)
    }

    private val serviceApiPerangkat: ServiceApiPerangkat by lazy {
        retrofit.create(ServiceApiPerangkat::class.java)
    }

    override val repositoryPerangkat: RepositoryPerangkat by lazy {
        JaringanRepositoryPerangkat(serviceApiPerangkat)
    }

    private val serviceApiLayanan: ServiceApiLayanan by lazy {
        retrofit.create(ServiceApiLayanan::class.java)
    }

    override val repositoryLayanan: RepositoryLayanan by lazy {
        JaringanRepositoryLayanan(serviceApiLayanan)
    }

    private val serviceApiSparepart: ServiceApiSparepart by lazy {
        retrofit.create(ServiceApiSparepart::class.java)
    }

    override val repositorySparepart: RepositorySparepart by lazy {
        JaringanRepositorySparepart(serviceApiSparepart)
    }

    private val serviceApiPengaduan: ServiceApiPengaduan by lazy {
        retrofit.create(ServiceApiPengaduan::class.java)
    }

    override val repositoryPengaduan: RepositoryPengaduan by lazy {
        JaringanRepositoryPengaduan(serviceApiPengaduan, contentResolver)
    }

    private val serviceApiInvoice: ServiceApiInvoice by lazy {
        retrofit.create(ServiceApiInvoice::class.java)
    }

    override val repositoryInvoice: RepositoryInvoice by lazy {
        JaringanRepositoryInvoice(serviceApiInvoice)
    }

    override val repositoryInvoiceTersimpan: RepositoryInvoiceTersimpan by lazy {
        BerkasRepositoryInvoiceTersimpan(folderAplikasi, sesiLogin)
    }
}

// Class aplikasi, didaftarkan di AndroidManifest
class AplikasiKlinikiOS : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        this.container = DefaultContainerApp(this)
    }
}