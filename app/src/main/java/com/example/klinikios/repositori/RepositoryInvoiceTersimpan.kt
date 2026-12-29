package com.example.klinikios.repositori

import com.example.klinikios.modeldata.DataInvoice
import com.example.klinikios.modeldata.InvoiceTersimpan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

// Satu berkas invoice tersimpan, isi null jika berkas tidak dapat dibaca
data class BerkasInvoice(val namaBerkas: String, val isi: InvoiceTersimpan?)

// Sumber data Invoice Tersimpan di penyimpanan internal aplikasi
interface RepositoryInvoiceTersimpan {
    suspend fun simpan(invoice: DataInvoice)
    suspend fun daftar(): List<BerkasInvoice>
    suspend fun baca(namaBerkas: String): InvoiceTersimpan?
}

// Menyimpan dan membaca invoice sebagai berkas JSON di folder terpisah untuk setiap akun
class BerkasRepositoryInvoiceTersimpan(
    private val folderAplikasi: File,
    private val sesiLogin: SesiLogin
) : RepositoryInvoiceTersimpan {

    private val json = Json { ignoreUnknownKeys = true }

    // Folder invoice milik akun yang sedang login, misalnya files/invoice/3
    private suspend fun folderAkun(): File {
        val idPengguna = sesiLogin.pengguna.first().idPengguna
        return File(File(folderAplikasi, FOLDER_INVOICE), idPengguna.toString()).apply { mkdirs() }
    }

    // Membaca satu berkas, null jika berkas rusak atau tidak sesuai format
    private fun bacaBerkas(berkas: File): InvoiceTersimpan? = try {
        json.decodeFromString(InvoiceTersimpan.serializer(), berkas.readText())
    } catch (e: Exception) {
        null
    }

    // Menyimpan invoice dengan nama nomor invoice, berkas lama dengan nomor yang sama ditimpa
    override suspend fun simpan(invoice: DataInvoice) = withContext(Dispatchers.IO) {
        val isi = InvoiceTersimpan(invoice = invoice, tanggalDisimpan = System.currentTimeMillis())
        File(folderAkun(), invoice.noInvoice + EKSTENSI).writeText(json.encodeToString(InvoiceTersimpan.serializer(), isi))
    }

    // Mengambil semua berkas invoice milik akun, yang terakhir disimpan berada di atas
    override suspend fun daftar(): List<BerkasInvoice> = withContext(Dispatchers.IO) {
        (folderAkun().listFiles() ?: emptyArray())
            .filter { it.isFile && it.name.endsWith(EKSTENSI) }
            .sortedByDescending { it.lastModified() }
            .map { BerkasInvoice(namaBerkas = it.name, isi = bacaBerkas(it)) }
    }

    // Membaca satu berkas milik akun berdasarkan namanya
    override suspend fun baca(namaBerkas: String): InvoiceTersimpan? = withContext(Dispatchers.IO) {
        val berkas = File(folderAkun(), File(namaBerkas).name)
        if (berkas.isFile) bacaBerkas(berkas) else null
    }

    private companion object {
        const val FOLDER_INVOICE = "invoice"
        const val EKSTENSI = ".json"
    }
}