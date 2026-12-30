package com.example.klinikios.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.klinikios.R
import com.example.klinikios.modeldata.DataPengaduan
import com.example.klinikios.uicontroller.route.DestinasiPengaduanSaya
import com.example.klinikios.viewmodel.PengaduanSayaViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusDaftar

// Beranda Pelanggan berisi sapaan, ajakan membuat pengaduan, dan riwayat pengaduan
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengaduanSayaScreen(
    navigateToEntry: () -> Unit,
    navigateToDetail: (Int) -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    navigasiBawah: @Composable () -> Unit = {},
    viewModel: PengaduanSayaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusUi = viewModel.statusUiPengaduan
    val nama by viewModel.namaPengguna.collectAsState()

    // Daftar dimuat ulang setiap halaman ini tampil, termasuk setelah membuat atau menghapus pengaduan
    LaunchedEffect(Unit) { viewModel.loadPengaduan() }

    LaunchedEffect(statusUi) {
        if (statusUi is StatusDaftar.SesiBerakhir) navigateToLogin()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiPengaduanSaya.titleRes),
                canNavigateBack = false
            )
        },
        bottomBar = navigasiBawah
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            item {
                Text(
                    text = stringResource(R.string.sapaan, nama),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            item { KartuBuatPengaduan(onClick = navigateToEntry) }
            item {
                Text(
                    text = stringResource(R.string.riwayat_pengaduan),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_small))
                )
            }
            when (statusUi) {
                is StatusDaftar.Loading, is StatusDaftar.SesiBerakhir -> item { LoadingScreen() }
                is StatusDaftar.Error -> item {
                    ErrorScreen(pesanRes = statusUi.pesanRes, retryAction = viewModel::loadPengaduan)
                }
                is StatusDaftar.Success -> {
                    if (statusUi.data.isEmpty()) {
                        item { PesanKosong() }
                    } else {
                        items(items = statusUi.data, key = { it.idPengaduan }) { pengaduan ->
                            ItemPengaduan(
                                pengaduan = pengaduan,
                                onClick = { navigateToDetail(pengaduan.idPengaduan) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Kartu berisi ikon servis, ajakan, dan tombol Buat Pengaduan
@Composable
fun KartuBuatPengaduan(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.ikon_kotak))
                        .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.small),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(dimensionResource(R.dimen.ikon_kotak_isi))
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.judul_kartu_buat_pengaduan),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.deskripsi_pengaduan_saya),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Text(
                    text = stringResource(R.string.judul_buat_pengaduan),
                    modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_small))
                )
            }
        }
    }
}

// Satu kartu riwayat pengaduan berisi perangkat, potongan keluhan, tanggal, dan status
@Composable
fun ItemPengaduan(
    pengaduan: DataPengaduan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tampilkanPelanggan: Boolean = false
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = pengaduan.namaModel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                LabelStatus(status = pengaduan.status)
            }
            if (tampilkanPelanggan) {
                Text(
                    text = pengaduan.namaPelanggan,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = pengaduan.keluhan,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = teksTanggal(pengaduan.tanggalPengaduan),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (pengaduan.invoiceDiperbarui) {
                    LabelKecil(teks = stringResource(R.string.invoice_diperbarui))
                }
            }
        }
    }
}