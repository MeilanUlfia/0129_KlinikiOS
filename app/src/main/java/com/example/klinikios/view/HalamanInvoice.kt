package com.example.klinikios.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.klinikios.R
import com.example.klinikios.modeldata.DataInvoice
import com.example.klinikios.uicontroller.route.DestinasiInvoice
import com.example.klinikios.viewmodel.InvoiceViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusDaftar

// Halaman Kelola Invoice Admin berisi pencarian dan daftar invoice
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceScreen(
    navigateToDetail: (Int) -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    navigasiBawah: @Composable () -> Unit = {},
    viewModel: InvoiceViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusUi = viewModel.statusUiInvoice

    // Daftar dimuat ulang setiap halaman ini tampil, termasuk setelah invoice diubah atau dihapus
    LaunchedEffect(Unit) { viewModel.loadInvoice() }

    LaunchedEffect(statusUi) {
        if (statusUi is StatusDaftar.SesiBerakhir) navigateToLogin()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiInvoice.titleRes),
                canNavigateBack = false
            )
        },
        bottomBar = navigasiBawah
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            KolomCari(
                value = viewModel.kataCari,
                onValueChange = viewModel::updateKataCari,
                placeholderRes = R.string.cari_invoice,
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium))
            )
            if (statusUi is StatusDaftar.Success && viewModel.sedangMemuat) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = dimensionResource(R.dimen.padding_small))
                )
            }
            when (statusUi) {
                is StatusDaftar.Loading, is StatusDaftar.SesiBerakhir -> LoadingScreen()
                is StatusDaftar.Error -> ErrorScreen(
                    pesanRes = statusUi.pesanRes,
                    retryAction = { viewModel.loadInvoice() }
                )
                is StatusDaftar.Success -> {
                    if (statusUi.data.isEmpty()) {
                        PesanKosong()
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(dimensionResource(R.dimen.padding_medium)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                        ) {
                            items(items = statusUi.data, key = { it.idInvoice }) { invoice ->
                                ItemInvoice(invoice = invoice, onClick = { navigateToDetail(invoice.idInvoice) })
                            }
                        }
                    }
                }
            }
        }
    }
}

// Satu kartu invoice berisi nomor, pelanggan, perangkat, total, dan tanggal terbit
@Composable
fun ItemInvoice(invoice: DataInvoice, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            IkonKotak(ikon = Icons.Default.ShoppingCart)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
            ) {
                Text(
                    text = invoice.noInvoice,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(text = invoice.namaPelanggan, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = stringResource(R.string.format_perangkat_layanan, invoice.namaPerangkat, invoice.namaLayanan),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = teksRupiah(invoice.total),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    if (invoice.tanggalDiperbarui != null) {
                        LabelKecil(teks = stringResource(R.string.invoice_diperbarui))
                    }
                }
                Text(
                    text = teksTanggal(invoice.tanggalTerbit),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}