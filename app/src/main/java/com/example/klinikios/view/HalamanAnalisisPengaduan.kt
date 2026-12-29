package com.example.klinikios.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.klinikios.modeldata.DataCekSparepart
import com.example.klinikios.modeldata.MAKS_CATATAN_ADMIN
import com.example.klinikios.modeldata.StatusPengaduan
import com.example.klinikios.uicontroller.route.DestinasiAnalisisPengaduan
import com.example.klinikios.viewmodel.AnalisisPengaduanViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusCek
import com.example.klinikios.viewmodel.StatusMuat
import com.example.klinikios.viewmodel.StatusProses

// Halaman detail pengaduan Admin beserta analisis selama pengaduan belum memiliki invoice
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalisisPengaduanScreen(
    navigateToTerbitkan: (Int, Int) -> Unit,
    navigateToInvoice: (Int) -> Unit,
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AnalisisPengaduanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusMuat = viewModel.statusMuat
    val statusSimpan = viewModel.statusSimpan
    val statusCek = viewModel.statusCek
    val pengaduan = viewModel.pengaduan

    // Detail dimuat ulang setiap halaman ini tampil, termasuk setelah invoice diterbitkan
    LaunchedEffect(Unit) { viewModel.loadPengaduan() }

    LaunchedEffect(statusMuat, statusSimpan, statusCek) {
        when {
            statusSimpan is StatusProses.Success -> navigateBack()
            statusSimpan is StatusProses.SesiBerakhir || statusMuat is StatusMuat.SesiBerakhir ||
                statusCek is StatusCek.SesiBerakhir -> navigateToLogin()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiAnalisisPengaduan.titleRes),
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
                InfoPengaduan(pengaduan = pengaduan, tampilkanPelanggan = true)
                HasilAnalisisTerakhir(
                    namaLayanan = pengaduan.namaLayanan,
                    catatan = pengaduan.catatanAdmin
                )
                val idInvoice = pengaduan.idInvoice
                if (idInvoice != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                        ) {
                            Text(
                                text = stringResource(R.string.sudah_ada_invoice),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Button(onClick = { navigateToInvoice(idInvoice) }, modifier = Modifier.fillMaxWidth()) {
                                Text(stringResource(R.string.btn_lihat_invoice))
                            }
                        }
                    }
                } else {
                    FormAnalisis(
                        viewModel = viewModel,
                        bolehTerbitkan = pengaduan.status == StatusPengaduan.DIADUKAN,
                        onTerbitkan = { navigateToTerbitkan(pengaduan.idPengaduan, viewModel.idLayanan) }
                    )
                }
            }
        }
    }
}

// Layanan dan catatan dari analisis sebelumnya, jika ada
@Composable
fun HasilAnalisisTerakhir(namaLayanan: String?, catatan: String?, modifier: Modifier = Modifier) {
    val adaCatatan = !catatan.isNullOrBlank()
    if (namaLayanan == null && !adaCatatan) return
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        namaLayanan?.let { BarisInfo(labelRes = R.string.layanan_terakhir, isi = it) }
        if (adaCatatan) BarisInfo(labelRes = R.string.catatan_admin, isi = catatan.orEmpty())
    }
}

// Pilihan layanan, Cek Sparepart, catatan, dan tombol penetapan hasil analisis
// Invoice hanya dapat diterbitkan dari pengaduan berstatus Diadukan
@Composable
fun FormAnalisis(
    viewModel: AnalisisPengaduanViewModel,
    bolehTerbitkan: Boolean,
    onTerbitkan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusCek = viewModel.statusCek
    val statusSimpan = viewModel.statusSimpan
    val sedangProses = statusSimpan is StatusProses.Loading
    val errorCatatan = viewModel.errorCatatan

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            Text(
                text = stringResource(R.string.judul_analisis),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            PilihanDropdown(
                labelRes = R.string.layanan,
                opsi = opsiLayanan(viewModel.daftarLayanan),
                idTerpilih = viewModel.idLayanan,
                onPilih = viewModel::pilihLayanan,
                errorRes = viewModel.errorLayanan,
                enabled = !sedangProses,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = viewModel::cekSparepart,
                enabled = !sedangProses && statusCek !is StatusCek.Loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_cek_sparepart))
            }
            if (statusCek is StatusCek.Loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            when (statusCek) {
                is StatusCek.Tersedia -> HasilCekSparepart(
                    data = statusCek.data,
                    bolehTerbitkan = bolehTerbitkan,
                    onTerbitkan = onTerbitkan,
                    enabled = !sedangProses
                )
                is StatusCek.TidakTersedia -> Text(
                    text = stringResource(R.string.sparepart_tidak_tersedia),
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
                is StatusCek.Error -> Text(
                    text = statusCek.pesanServer ?: stringResource(statusCek.pesanRes),
                    color = MaterialTheme.colorScheme.error
                )
                else -> Unit
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_small)))
            OutlinedTextField(
                value = viewModel.catatan,
                onValueChange = viewModel::updateCatatan,
                label = { Text(stringResource(R.string.catatan_admin_opsional)) },
                placeholder = { Text(stringResource(R.string.contoh_catatan)) },
                isError = errorCatatan != null,
                supportingText = {
                    Text(
                        if (errorCatatan != null) {
                            stringResource(errorCatatan)
                        } else {
                            stringResource(R.string.jumlah_karakter, viewModel.catatan.trim().length, MAKS_CATATAN_ADMIN)
                        }
                    )
                },
                minLines = 3,
                enabled = !sedangProses,
                modifier = Modifier.fillMaxWidth()
            )
            if (statusCek is StatusCek.TidakTersedia) {
                Button(
                    onClick = { viewModel.tetapkanStatus(StatusPengaduan.TIDAK_BISA_DITANGANI) },
                    enabled = !sedangProses,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.btn_tidak_bisa_ditangani))
                }
            }
            Text(
                text = stringResource(R.string.keterangan_perlu_cek),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = { viewModel.tetapkanStatus(StatusPengaduan.PERLU_CEK_LANGSUNG) },
                enabled = !sedangProses,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_perlu_cek))
            }
            if (sedangProses) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            PesanErrorProses(status = statusSimpan)
        }
    }
}

// Rincian sparepart, biaya jasa, harga, dan total hasil Cek Sparepart
@Composable
fun HasilCekSparepart(
    data: DataCekSparepart,
    bolehTerbitkan: Boolean,
    onTerbitkan: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        Text(
            text = stringResource(R.string.sparepart_tersedia),
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        BarisInfo(labelRes = R.string.nama_sparepart, isi = data.namaSparepart)
        BarisBiaya(labelRes = R.string.biaya_jasa, nominal = data.biayaJasa)
        BarisBiaya(labelRes = R.string.harga_sparepart, nominal = data.hargaSparepart)
        BarisBiaya(labelRes = R.string.total, nominal = data.total, tebal = true)
        if (bolehTerbitkan) {
            Button(onClick = onTerbitkan, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.btn_terbitkan_invoice))
            }
        } else {
            Text(
                text = stringResource(R.string.invoice_hanya_diadukan),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}