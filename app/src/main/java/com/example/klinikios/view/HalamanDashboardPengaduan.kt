package com.example.klinikios.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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

// Pilihan Semua dan ringkasan jumlah pengaduan per status dalam kotak 2x2 yang sekaligus menjadi filter
@Composable
fun FilterStatus(
    ringkasan: RingkasanPengaduan,
    statusTerpilih: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(
            horizontal = dimensionResource(R.dimen.padding_medium),
            vertical = dimensionResource(R.dimen.padding_small)
        ),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        FilterChip(
            selected = statusTerpilih.isEmpty(),
            onClick = { onPilih("") },
            label = { Text(stringResource(R.string.semua_jumlah, ringkasan.total)) }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
            KotakStatus(
                status = StatusPengaduan.DIADUKAN,
                jumlah = ringkasan.diadukan,
                terpilih = statusTerpilih == StatusPengaduan.DIADUKAN,
                onPilih = onPilih,
                modifier = Modifier.weight(1f)
            )
            KotakStatus(
                status = StatusPengaduan.BISA_DITANGANI,
                jumlah = ringkasan.bisaDitangani,
                terpilih = statusTerpilih == StatusPengaduan.BISA_DITANGANI,
                onPilih = onPilih,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
            KotakStatus(
                status = StatusPengaduan.PERLU_CEK_LANGSUNG,
                jumlah = ringkasan.perluCekLangsung,
                terpilih = statusTerpilih == StatusPengaduan.PERLU_CEK_LANGSUNG,
                onPilih = onPilih,
                modifier = Modifier.weight(1f)
            )
            KotakStatus(
                status = StatusPengaduan.TIDAK_BISA_DITANGANI,
                jumlah = ringkasan.tidakBisaDitangani,
                terpilih = statusTerpilih == StatusPengaduan.TIDAK_BISA_DITANGANI,
                onPilih = onPilih,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// Kotak ringkasan satu status berisi jumlah dan nama status, berbingkai jika sedang dipilih
@Composable
fun KotakStatus(
    status: String,
    jumlah: Int,
    terpilih: Boolean,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val (warnaTeks, warnaLatar) = warnaStatus(status)
    Surface(
        onClick = { onPilih(status) },
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = warnaLatar,
        border = if (terpilih) BorderStroke(dimensionResource(R.dimen.garis_terpilih), warnaTeks) else null
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))) {
            Text(
                text = jumlah.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = warnaTeks
            )
            Text(
                text = status,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = warnaTeks,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}