package com.example.klinikios.view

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.klinikios.modeldata.DataPerangkat
import com.example.klinikios.modeldata.KategoriPerangkat
import com.example.klinikios.uicontroller.route.DestinasiPerangkat
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.PerangkatViewModel
import com.example.klinikios.viewmodel.StatusDaftar
import com.example.klinikios.viewmodel.StatusProses

// Halaman daftar perangkat beserta pencarian, filter, ubah, dan hapus
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerangkatScreen(
    navigateToEntry: () -> Unit,
    navigateToEdit: (Int) -> Unit,
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PerangkatViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var perangkatDihapus by remember { mutableStateOf<DataPerangkat?>(null) }
    val statusUi = viewModel.statusUiPerangkat
    val statusHapus = viewModel.statusHapus

    // Daftar dimuat ulang setiap halaman ini tampil, termasuk setelah tambah atau ubah
    LaunchedEffect(Unit) { viewModel.loadPerangkat() }

    LaunchedEffect(statusUi, statusHapus) {
        if (statusUi is StatusDaftar.SesiBerakhir || statusHapus is StatusProses.SesiBerakhir) {
            navigateToLogin()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiPerangkat.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToEntry,
                shape = MaterialTheme.shapes.large
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.btn_tambah)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            FilterPerangkat(
                kataCari = viewModel.kataCari,
                onKataCariChange = viewModel::updateKataCari,
                kategoriTerpilih = viewModel.filterKategori,
                onPilihKategori = viewModel::pilihKategori,
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium))
            )
            if (statusUi is StatusDaftar.Success && (viewModel.sedangMemuat || statusHapus is StatusProses.Loading)) {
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
                    retryAction = { viewModel.loadPerangkat() }
                )
                is StatusDaftar.Success -> {
                    if (statusUi.data.isEmpty()) {
                        PesanKosong()
                    } else {
                        DaftarPerangkat(
                            daftarPerangkat = statusUi.data,
                            onUbah = { navigateToEdit(it.idPerangkat) },
                            onHapus = { perangkatDihapus = it }
                        )
                    }
                }
            }
        }
    }

    perangkatDihapus?.let { perangkat ->
        DialogKonfirmasiHapus(
            pesan = stringResource(R.string.konfirmasi_hapus_perangkat, perangkat.namaModel),
            onKonfirmasi = {
                perangkatDihapus = null
                viewModel.hapusPerangkat(perangkat.idPerangkat)
            },
            onBatal = { perangkatDihapus = null }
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
        DialogPesan(
            judulRes = R.string.berhasil,
            pesan = stringResource(R.string.pesan_perangkat_dihapus),
            onTutup = viewModel::selesaiHapus
        )
    }
}

// Kolom pencarian nama model dan pilihan filter kategori
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterPerangkat(
    kataCari: String,
    onKataCariChange: (String) -> Unit,
    kategoriTerpilih: String?,
    onPilihKategori: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        KolomCari(
            value = kataCari,
            onValueChange = onKataCariChange,
            placeholderRes = R.string.cari_nama_model
        )
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
            FilterChip(
                selected = kategoriTerpilih == null,
                onClick = { onPilihKategori(null) },
                label = { Text(stringResource(R.string.semua)) }
            )
            KategoriPerangkat.semua.forEach { kategori ->
                FilterChip(
                    selected = kategoriTerpilih == kategori,
                    onClick = { onPilihKategori(kategori) },
                    label = { Text(kategori) }
                )
            }
        }
    }
}

// Daftar kartu perangkat
@Composable
fun DaftarPerangkat(
    daftarPerangkat: List<DataPerangkat>,
    onUbah: (DataPerangkat) -> Unit,
    onHapus: (DataPerangkat) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = dimensionResource(R.dimen.padding_medium),
            top = dimensionResource(R.dimen.padding_small),
            end = dimensionResource(R.dimen.padding_medium),
            bottom = dimensionResource(R.dimen.ruang_fab)
        ),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        items(items = daftarPerangkat, key = { it.idPerangkat }) { perangkat ->
            ItemPerangkat(
                perangkat = perangkat,
                onUbah = { onUbah(perangkat) },
                onHapus = { onHapus(perangkat) }
            )
        }
    }
}

// Satu kartu perangkat dengan tombol ubah dan hapus
@Composable
fun ItemPerangkat(
    perangkat: DataPerangkat,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Row(
            modifier = Modifier.padding(
                start = dimensionResource(R.dimen.padding_medium),
                top = dimensionResource(R.dimen.padding_small),
                bottom = dimensionResource(R.dimen.padding_small)
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
            ) {
                Text(
                    text = perangkat.namaModel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                LabelKecil(teks = perangkat.kategori)
            }
            IconButton(onClick = onUbah) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.btn_ubah),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onHapus) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.btn_hapus),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}