package com.example.klinikios.view

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.klinikios.R
import com.example.klinikios.modeldata.DataPengaduan
import com.example.klinikios.modeldata.StatusPengaduan
import com.example.klinikios.uicontroller.route.DestinasiDetailPengaduan
import com.example.klinikios.viewmodel.DetailPengaduanViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusMuat
import com.example.klinikios.viewmodel.StatusProses

// Halaman detail pengaduan Pelanggan beserta ubah dan hapus saat masih Diadukan, atau Lihat Invoice saat Bisa Ditangani
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPengaduanScreen(
    navigateToEdit: (Int) -> Unit,
    navigateToInvoice: (Int) -> Unit,
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailPengaduanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var konfirmasiHapus by remember { mutableStateOf(false) }
    val statusMuat = viewModel.statusMuat
    val statusHapus = viewModel.statusHapus
    val pengaduan = viewModel.pengaduan

    // Detail dimuat ulang setiap halaman ini tampil, termasuk setelah pengaduan diubah
    LaunchedEffect(Unit) { viewModel.loadPengaduan() }

    LaunchedEffect(statusMuat, statusHapus) {
        when {
            statusHapus is StatusProses.SesiBerakhir || statusMuat is StatusMuat.SesiBerakhir -> navigateToLogin()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiDetailPengaduan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        when (statusMuat) {
            is StatusMuat.Loading, is StatusMuat.SesiBerakhir -> LoadingScreen(
                modifier = Modifier.padding(innerPadding)
            )
            is StatusMuat.Error -> ErrorScreen(
                pesanRes = statusMuat.pesanRes,
                retryAction = viewModel::loadPengaduan,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusMuat.Selesai -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                if (statusHapus is StatusProses.Loading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                InfoPengaduan(pengaduan = pengaduan)
                KotakCatatan(pengaduan = pengaduan)
                val idInvoice = pengaduan.idInvoice
                if (pengaduan.status == StatusPengaduan.BISA_DITANGANI && idInvoice != null) {
                    Button(onClick = { navigateToInvoice(idInvoice) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.btn_lihat_invoice))
                    }
                }
                if (pengaduan.status == StatusPengaduan.DIADUKAN) {
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                        OutlinedButton(
                            onClick = { navigateToEdit(pengaduan.idPengaduan) },
                            enabled = statusHapus !is StatusProses.Loading,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.btn_ubah))
                        }
                        OutlinedButton(
                            onClick = { konfirmasiHapus = true },
                            enabled = statusHapus !is StatusProses.Loading,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.btn_hapus))
                        }
                    }
                }
            }
        }
    }

    if (konfirmasiHapus) {
        DialogKonfirmasiHapus(
            pesan = stringResource(R.string.konfirmasi_hapus_pengaduan),
            onKonfirmasi = {
                konfirmasiHapus = false
                viewModel.hapusPengaduan()
            },
            onBatal = { konfirmasiHapus = false }
        )
    }

    if (statusHapus is StatusProses.Error) {
        DialogPesan(
            judulRes = R.string.gagal_hapus,
            pesan = statusHapus.pesanServer ?: stringResource(statusHapus.pesanRes),
            onTutup = viewModel::selesaiHapus
        )
    }

    if (statusHapus is StatusProses.Success) {
        DialogBerhasil(pesan = stringResource(R.string.pesan_pengaduan_dihapus), onSelesai = navigateBack)
    }
}

// Kartu berisi perangkat, status, tanggal, keluhan, dan foto pengaduan
@Composable
fun InfoPengaduan(
    pengaduan: DataPengaduan,
    modifier: Modifier = Modifier,
    tampilkanPelanggan: Boolean = false
) {
    var fotoDibuka by remember { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pengaduan.namaModel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = pengaduan.kategori,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LabelStatus(status = pengaduan.status)
            }
            if (tampilkanPelanggan) {
                BarisInfo(labelRes = R.string.nama_lengkap, isi = pengaduan.namaPelanggan)
                BarisInfo(labelRes = R.string.no_hp, isi = pengaduan.noHp)
            }
            BarisInfo(labelRes = R.string.tanggal_pengaduan, isi = teksTanggal(pengaduan.tanggalPengaduan))
            BarisInfo(labelRes = R.string.keluhan, isi = pengaduan.keluhan)
            pengaduan.fotoUrl?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = stringResource(R.string.deskripsi_foto),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.tinggi_foto))
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { fotoDibuka = true }
                )
                Text(
                    text = stringResource(R.string.ketuk_perbesar),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (fotoDibuka) DialogFoto(url = url, onTutup = { fotoDibuka = false })
            }
        }
    }
}

// Satu baris label dan isi pada detail
@Composable
fun BarisInfo(@StringRes labelRes: Int, isi: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = isi, style = MaterialTheme.typography.bodyMedium)
    }
}

// Kotak keterangan status dan catatan Admin untuk Pelanggan, teks bawaan dipakai jika catatan kosong
@Composable
fun KotakCatatan(pengaduan: DataPengaduan, modifier: Modifier = Modifier) {
    val catatan = pengaduan.catatanAdmin?.takeIf { it.isNotBlank() }
    val keterangan = when (pengaduan.status) {
        StatusPengaduan.DIADUKAN -> stringResource(R.string.keterangan_diadukan)
        StatusPengaduan.PERLU_CEK_LANGSUNG -> catatan ?: stringResource(R.string.catatan_bawaan_perlu_cek)
        StatusPengaduan.TIDAK_BISA_DITANGANI -> catatan ?: stringResource(R.string.catatan_bawaan_tidak_bisa)
        else -> catatan
    }
    // Pada status Diadukan, catatan otomatis dari invoice yang dibatalkan tetap ditampilkan
    val catatanTambahan = if (pengaduan.status == StatusPengaduan.DIADUKAN) catatan else null
    if (keterangan == null && catatanTambahan == null) return

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            keterangan?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            catatanTambahan?.let {
                BarisInfo(labelRes = R.string.catatan_admin, isi = it)
            }
        }
    }
}

// Foto layar penuh yang dapat diperbesar dengan dua jari dan digeser
@Composable
fun DialogFoto(url: String, onTutup: () -> Unit) {
    var skala by remember { mutableFloatStateOf(1f) }
    var geser by remember { mutableStateOf(Offset.Zero) }
    Dialog(onDismissRequest = onTutup, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim)
        ) {
            AsyncImage(
                model = url,
                contentDescription = stringResource(R.string.deskripsi_foto),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            skala = (skala * zoom).coerceIn(SKALA_MIN, SKALA_MAKS)
                            geser = if (skala == SKALA_MIN) Offset.Zero else geser + pan
                        }
                    }
                    .graphicsLayer(
                        scaleX = skala,
                        scaleY = skala,
                        translationX = geser.x,
                        translationY = geser.y
                    )
            )
            FilledIconButton(
                onClick = onTutup,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(dimensionResource(R.dimen.padding_medium))
            ) {
                Icon(imageVector = Icons.Default.Close, contentDescription = stringResource(R.string.btn_tutup))
            }
        }
    }
}

private const val SKALA_MIN = 1f
private const val SKALA_MAKS = 4f