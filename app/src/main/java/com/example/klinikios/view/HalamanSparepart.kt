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
import com.example.klinikios.modeldata.DataPerangkat
import com.example.klinikios.modeldata.DataSparepart
import com.example.klinikios.uicontroller.route.DestinasiSparepart
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.PilihanSparepart
import com.example.klinikios.viewmodel.SparepartViewModel
import com.example.klinikios.viewmodel.StatusDaftar
import com.example.klinikios.viewmodel.StatusProses

// Halaman daftar sparepart beserta pencarian, filter perangkat dan layanan, ubah, dan hapus
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SparepartScreen(
    navigateToEntry: () -> Unit,
    navigateToEdit: (Int) -> Unit,
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SparepartViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var sparepartDihapus by remember { mutableStateOf<DataSparepart?>(null) }
    val statusUi = viewModel.statusUiSparepart
    val statusHapus = viewModel.statusHapus

    // Daftar dimuat ulang setiap halaman ini tampil, termasuk setelah tambah atau ubah
    LaunchedEffect(Unit) {
        viewModel.loadPilihan()
        viewModel.loadSparepart()
    }

    LaunchedEffect(statusUi, statusHapus) {
        if (statusUi is StatusDaftar.SesiBerakhir || statusHapus is StatusProses.SesiBerakhir) {
            navigateToLogin()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiSparepart.titleRes),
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
            FilterSparepart(
                kataCari = viewModel.kataCari,
                onKataCariChange = viewModel::updateKataCari,
                pilihan = viewModel.pilihan,
                filterPerangkat = viewModel.filterPerangkat,
                onPilihPerangkat = viewModel::pilihPerangkat,
                filterLayanan = viewModel.filterLayanan,
                onPilihLayanan = viewModel::pilihLayanan,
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
                    retryAction = { viewModel.loadSparepart() }
                )
                is StatusDaftar.Success -> {
                    if (statusUi.data.isEmpty()) {
                        PesanKosong()
                    } else {
                        DaftarSparepart(
                            daftarSparepart = statusUi.data,
                            onUbah = { navigateToEdit(it.idSparepart) },
                            onHapus = { sparepartDihapus = it }
                        )
                    }
                }
            }
        }
    }

    sparepartDihapus?.let { sparepart ->
        DialogKonfirmasiHapus(
            pesan = stringResource(R.string.konfirmasi_hapus_sparepart, sparepart.namaSparepart),
            onKonfirmasi = {
                sparepartDihapus = null
                viewModel.hapusSparepart(sparepart.idSparepart)
            },
            onBatal = { sparepartDihapus = null }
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
            pesan = stringResource(R.string.pesan_sparepart_dihapus),
            onTutup = viewModel::selesaiHapus
        )
    }
}

// Kolom pencarian nama sparepart serta pilihan filter perangkat dan layanan
@Composable
fun FilterSparepart(
    kataCari: String,
    onKataCariChange: (String) -> Unit,
    pilihan: PilihanSparepart,
    filterPerangkat: Int,
    onPilihPerangkat: (Int) -> Unit,
    filterLayanan: Int,
    onPilihLayanan: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        KolomCari(
            value = kataCari,
            onValueChange = onKataCariChange,
            placeholderRes = R.string.cari_nama_sparepart
        )
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
            PilihanDropdown(
                labelRes = R.string.perangkat,
                opsi = opsiPerangkat(pilihan.daftarPerangkat),
                idTerpilih = filterPerangkat,
                onPilih = onPilihPerangkat,
                opsiSemuaRes = R.string.semua,
                modifier = Modifier.weight(1f)
            )
            PilihanDropdown(
                labelRes = R.string.layanan,
                opsi = opsiLayanan(pilihan.daftarLayanan),
                idTerpilih = filterLayanan,
                onPilih = onPilihLayanan,
                opsiSemuaRes = R.string.semua,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// Mengubah daftar perangkat menjadi pilihan dropdown, misalnya iPhone 13 Pro (iPhone)
@Composable
fun opsiPerangkat(daftarPerangkat: List<DataPerangkat>): List<OpsiPilihan> =
    daftarPerangkat.map {
        OpsiPilihan(it.idPerangkat, stringResource(R.string.format_perangkat, it.namaModel, it.kategori))
    }

// Mengubah daftar layanan menjadi pilihan dropdown
fun opsiLayanan(daftarLayanan: List<DataLayanan>): List<OpsiPilihan> =
    daftarLayanan.map { OpsiPilihan(it.idLayanan, it.namaLayanan) }

// Daftar kartu sparepart
@Composable
fun DaftarSparepart(
    daftarSparepart: List<DataSparepart>,
    onUbah: (DataSparepart) -> Unit,
    onHapus: (DataSparepart) -> Unit,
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
        items(items = daftarSparepart, key = { it.idSparepart }) { sparepart ->
            ItemSparepart(
                sparepart = sparepart,
                onUbah = { onUbah(sparepart) },
                onHapus = { onHapus(sparepart) }
            )
        }
    }
}

// Satu kartu sparepart berisi nama, perangkat, layanan, dan harga dalam rupiah
@Composable
fun ItemSparepart(
    sparepart: DataSparepart,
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
                    text = sparepart.namaSparepart,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(R.string.format_perangkat_layanan, sparepart.namaModel, sparepart.namaLayanan),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = teksRupiah(sparepart.harga),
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