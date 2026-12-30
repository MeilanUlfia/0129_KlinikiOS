package com.example.klinikios.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.klinikios.R
import com.example.klinikios.modeldata.DataInvoice
import com.example.klinikios.uicontroller.route.DestinasiDetailInvoice
import com.example.klinikios.viewmodel.DetailInvoiceViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusMuat
import com.example.klinikios.viewmodel.StatusProses

// Halaman detail invoice Admin beserta ubah biaya dan hapus invoice
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailInvoiceScreen(
    navigateToUbah: (Int) -> Unit,
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailInvoiceViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var konfirmasiHapus by remember { mutableStateOf(false) }
    val statusMuat = viewModel.statusMuat
    val statusHapus = viewModel.statusHapus
    val invoice = viewModel.invoice

    // Detail dimuat ulang setiap halaman ini tampil, termasuk setelah biaya diubah
    LaunchedEffect(Unit) { viewModel.loadInvoice() }

    LaunchedEffect(statusMuat, statusHapus) {
        when {
            statusHapus is StatusProses.SesiBerakhir || statusMuat is StatusMuat.SesiBerakhir -> navigateToLogin()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiDetailInvoice.titleRes),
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
                retryAction = viewModel::loadInvoice,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusMuat.Selesai -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                if (statusHapus is StatusProses.Loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                IsiInvoice(invoice = invoice)
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    OutlinedButton(
                        onClick = { navigateToUbah(invoice.idInvoice) },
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

    if (konfirmasiHapus) {
        DialogKonfirmasiHapus(
            pesan = stringResource(R.string.konfirmasi_hapus_invoice, invoice.noInvoice),
            onKonfirmasi = {
                konfirmasiHapus = false
                viewModel.hapusInvoice()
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
        DialogBerhasil(pesan = stringResource(R.string.pesan_invoice_dihapus), onSelesai = navigateBack)
    }
}

// Isi invoice: nomor, tanggal, pelanggan, perangkat, rincian biaya, keterangan, dan kotak perubahan
@Composable
fun IsiInvoice(invoice: DataInvoice, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
        ) {
            Column(
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                Text(
                    text = invoice.noInvoice,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                BarisInfo(labelRes = R.string.tanggal_terbit, isi = teksTanggal(invoice.tanggalTerbit))
                BarisInfo(labelRes = R.string.pelanggan, isi = invoice.namaPelanggan)
                BarisInfo(labelRes = R.string.perangkat, isi = invoice.namaPerangkat)
                BarisInfo(labelRes = R.string.layanan, isi = invoice.namaLayanan)
                BarisInfo(labelRes = R.string.judul_sparepart, isi = invoice.namaSparepart)
                HorizontalDivider()
                Text(
                    text = stringResource(R.string.rincian_biaya),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                BarisBiaya(labelRes = R.string.biaya_jasa, nominal = invoice.biayaJasa)
                BarisBiaya(labelRes = R.string.harga_sparepart, nominal = invoice.hargaSparepart)
                HorizontalDivider()
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.total),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = teksRupiah(invoice.total),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        val tanggalDiperbarui = invoice.tanggalDiperbarui
        if (tanggalDiperbarui != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    Text(
                        text = stringResource(R.string.invoice_diubah_pada, teksTanggal(tanggalDiperbarui)),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    invoice.alasanPerubahan?.let { BarisInfo(labelRes = R.string.alasan_perubahan, isi = it) }
                }
            }
        }
        Text(
            text = stringResource(R.string.keterangan_bukan_bukti),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}