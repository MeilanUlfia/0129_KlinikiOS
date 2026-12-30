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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.klinikios.R
import com.example.klinikios.repositori.BerkasInvoice
import com.example.klinikios.uicontroller.route.DestinasiInvoiceTersimpan
import com.example.klinikios.viewmodel.InvoiceTersimpanViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import java.util.Date

// Halaman daftar invoice yang disimpan di perangkat, dapat dibuka tanpa koneksi internet
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceTersimpanScreen(
    navigateToDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    navigasiBawah: @Composable () -> Unit = {},
    viewModel: InvoiceTersimpanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    // Berkas dibaca ulang setiap halaman ini tampil, termasuk setelah menyimpan invoice baru
    LaunchedEffect(Unit) { viewModel.loadBerkas() }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiInvoiceTersimpan.titleRes),
                canNavigateBack = false
            )
        },
        bottomBar = navigasiBawah
    ) { innerPadding ->
        val modifierIsi = Modifier
            .padding(innerPadding)
            .fillMaxSize()
        when {
            viewModel.sedangMemuat -> LoadingScreen(modifier = modifierIsi)
            viewModel.daftarBerkas.isEmpty() -> PesanKosong(modifier = modifierIsi)
            else -> LazyColumn(
                modifier = modifierIsi,
                contentPadding = PaddingValues(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                items(items = viewModel.daftarBerkas, key = { it.namaBerkas }) { berkas ->
                    ItemInvoiceTersimpan(berkas = berkas, onClick = { navigateToDetail(berkas.namaBerkas) })
                }
            }
        }
    }
}

// Satu kartu invoice tersimpan berisi nomor, perangkat, total, dan tanggal disimpan
@Composable
fun ItemInvoiceTersimpan(berkas: BerkasInvoice, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val isi = berkas.isi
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
            IkonKotak(ikon = if (isi == null) Icons.Default.Warning else Icons.Default.Star)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
            ) {
                if (isi == null) {
                    Text(text = berkas.namaBerkas, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(R.string.file_tidak_dapat_dibuka),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Text(
                        text = isi.invoice.noInvoice,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(text = isi.invoice.namaPerangkat, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = teksRupiah(isi.invoice.total),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.disimpan_pada, teksTanggal(Date(isi.tanggalDisimpan))),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}