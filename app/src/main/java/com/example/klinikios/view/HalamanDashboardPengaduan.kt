package com.example.klinikios.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.klinikios.modeldata.RingkasanPengaduan
import com.example.klinikios.modeldata.StatusPengaduan
import com.example.klinikios.uicontroller.route.DestinasiDashboardPengaduan
import com.example.klinikios.viewmodel.DashboardPengaduanViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusDaftar

// Beranda Admin berisi ringkasan per status, pencarian, filter, dan daftar seluruh pengaduan
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardPengaduanScreen(
    navigateToAnalisis: (Int) -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    navigasiBawah: @Composable () -> Unit = {},
    viewModel: DashboardPengaduanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusUi = viewModel.statusUiPengaduan

    // Daftar dan ringkasan dimuat ulang setiap halaman ini tampil, termasuk setelah analisis
    LaunchedEffect(Unit) { viewModel.loadPengaduan() }

    LaunchedEffect(statusUi) {
        if (statusUi is StatusDaftar.SesiBerakhir) navigateToLogin()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiDashboardPengaduan.titleRes),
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
                placeholderRes = R.string.cari_pengaduan,
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium))
            )
            FilterStatus(
                ringkasan = viewModel.ringkasan,
                statusTerpilih = viewModel.filterStatus,
                onPilih = viewModel::pilihStatus
            )
            if (statusUi is StatusDaftar.Success && viewModel.sedangMemuat) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            when (statusUi) {
                is StatusDaftar.Loading, is StatusDaftar.SesiBerakhir -> LoadingScreen()
                is StatusDaftar.Error -> ErrorScreen(
                    pesanRes = statusUi.pesanRes,
                    retryAction = { viewModel.loadPengaduan() }
                )
                is StatusDaftar.Success -> {
                    if (statusUi.data.isEmpty()) {
                        PesanKosong()
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(dimensionResource(R.dimen.padding_medium)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                        ) {
                            items(items = statusUi.data, key = { it.idPengaduan }) { pengaduan ->
                                ItemPengaduan(
                                    pengaduan = pengaduan,
                                    onClick = { navigateToAnalisis(pengaduan.idPengaduan) },
                                    tampilkanPelanggan = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Pilihan filter status sekaligus ringkasan jumlah pengaduan per status
@Composable
fun FilterStatus(
    ringkasan: RingkasanPengaduan,
    statusTerpilih: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val semua = stringResource(R.string.semua)
    val pilihan = listOf(
        "" to (semua to ringkasan.total),
        StatusPengaduan.DIADUKAN to (StatusPengaduan.DIADUKAN to ringkasan.diadukan),
        StatusPengaduan.BISA_DITANGANI to (StatusPengaduan.BISA_DITANGANI to ringkasan.bisaDitangani),
        StatusPengaduan.PERLU_CEK_LANGSUNG to (StatusPengaduan.PERLU_CEK_LANGSUNG to ringkasan.perluCekLangsung),
        StatusPengaduan.TIDAK_BISA_DITANGANI to (StatusPengaduan.TIDAK_BISA_DITANGANI to ringkasan.tidakBisaDitangani)
    )
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(
            horizontal = dimensionResource(R.dimen.padding_medium),
            vertical = dimensionResource(R.dimen.padding_small)
        ),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        items(pilihan, key = { it.first }) { (status, isi) ->
            val (label, jumlah) = isi
            FilterChip(
                selected = statusTerpilih == status,
                onClick = { onPilih(status) },
                label = {
                    Column {
                        Text(text = label, style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = jumlah.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            )
        }
    }
}