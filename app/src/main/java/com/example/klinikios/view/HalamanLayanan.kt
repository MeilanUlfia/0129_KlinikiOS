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
import com.example.klinikios.modeldata.DataLayanan
import com.example.klinikios.uicontroller.route.DestinasiLayanan
import com.example.klinikios.viewmodel.LayananViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusDaftar
import com.example.klinikios.viewmodel.StatusProses

// Halaman daftar layanan beserta pencarian, ubah, dan hapus
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayananScreen(
    navigateToEntry: () -> Unit,
    navigateToEdit: (Int) -> Unit,
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LayananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var layananDihapus by remember { mutableStateOf<DataLayanan?>(null) }
    val statusUi = viewModel.statusUiLayanan
    val statusHapus = viewModel.statusHapus

    // Daftar dimuat ulang setiap halaman ini tampil, termasuk setelah tambah atau ubah
    LaunchedEffect(Unit) { viewModel.loadLayanan() }

    LaunchedEffect(statusUi, statusHapus) {
        if (statusUi is StatusDaftar.SesiBerakhir || statusHapus is StatusProses.SesiBerakhir) {
            navigateToLogin()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiLayanan.titleRes),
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
            KolomCari(
                value = viewModel.kataCari,
                onValueChange = viewModel::updateKataCari,
                placeholderRes = R.string.cari_nama_layanan,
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
                    retryAction = { viewModel.loadLayanan() }
                )
                is StatusDaftar.Success -> {
                    if (statusUi.data.isEmpty()) {
                        PesanKosong()
                    } else {
                        DaftarLayanan(
                            daftarLayanan = statusUi.data,
                            onUbah = { navigateToEdit(it.idLayanan) },
                            onHapus = { layananDihapus = it }
                        )
                    }
                }
            }
        }
    }

    layananDihapus?.let { layanan ->
        DialogKonfirmasiHapus(
            pesan = stringResource(R.string.konfirmasi_hapus_layanan, layanan.namaLayanan),
            onKonfirmasi = {
                layananDihapus = null
                viewModel.hapusLayanan(layanan.idLayanan)
            },
            onBatal = { layananDihapus = null }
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
            pesan = stringResource(R.string.pesan_layanan_dihapus),
            onTutup = viewModel::selesaiHapus
        )
    }
}

// Daftar kartu layanan
@Composable
fun DaftarLayanan(
    daftarLayanan: List<DataLayanan>,
    onUbah: (DataLayanan) -> Unit,
    onHapus: (DataLayanan) -> Unit,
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
        items(items = daftarLayanan, key = { it.idLayanan }) { layanan ->
            ItemLayanan(
                layanan = layanan,
                onUbah = { onUbah(layanan) },
                onHapus = { onHapus(layanan) }
            )
        }
    }
}

// Satu kartu layanan berisi nama dan biaya jasa dalam rupiah
@Composable
fun ItemLayanan(
    layanan: DataLayanan,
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
                    text = layanan.namaLayanan,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = teksRupiah(layanan.biayaJasa),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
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