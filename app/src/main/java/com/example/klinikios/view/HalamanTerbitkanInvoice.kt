package com.example.klinikios.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.klinikios.R
import com.example.klinikios.modeldata.MAKS_CATATAN_ADMIN
import com.example.klinikios.uicontroller.route.DestinasiTerbitkanInvoice
import com.example.klinikios.viewmodel.DetailBiaya
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusMuat
import com.example.klinikios.viewmodel.StatusProses
import com.example.klinikios.viewmodel.TerbitkanInvoiceViewModel
import com.example.klinikios.viewmodel.UIStateBiaya
import kotlinx.coroutines.launch

// Form terbitkan invoice yang terisi otomatis, setelah terbit langsung membuka invoice tersebut
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerbitkanInvoiceScreen(
    navigateToInvoice: (Int) -> Unit,
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TerbitkanInvoiceViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val statusMuat = viewModel.statusMuat
    val statusSimpan = viewModel.statusSimpan
    val data = viewModel.dataSparepart
    val errorCatatan = viewModel.errorCatatan
    val sedangProses = statusSimpan is StatusProses.Loading

    LaunchedEffect(statusMuat, statusSimpan) {
        when {
            statusSimpan is StatusProses.Success -> viewModel.idInvoiceBaru?.let(navigateToInvoice) ?: navigateBack()
            statusSimpan is StatusProses.SesiBerakhir || statusMuat is StatusMuat.SesiBerakhir -> navigateToLogin()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiTerbitkanInvoice.titleRes),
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
                retryAction = viewModel::loadSparepart,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusMuat.Selesai -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.padding_medium)),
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
                        BarisInfo(labelRes = R.string.perangkat, isi = data.namaPerangkat)
                        BarisInfo(labelRes = R.string.layanan, isi = data.namaLayanan)
                        BarisInfo(labelRes = R.string.judul_sparepart, isi = data.namaSparepart)
                    }
                }
                Text(
                    text = stringResource(R.string.keterangan_salinan_master),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FormBiaya(
                    uiStateBiaya = viewModel.uiStateBiaya,
                    onValueChange = viewModel::updateBiaya,
                    enabled = !sedangProses
                )
                OutlinedTextField(
                    value = viewModel.catatan,
                    onValueChange = viewModel::updateCatatan,
                    label = { Text(stringResource(R.string.catatan_admin_opsional)) },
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
                PesanErrorProses(status = statusSimpan)
                TombolProses(
                    labelRes = R.string.btn_terbitkan,
                    onClick = { coroutineScope.launch { viewModel.terbitkanInvoice() } },
                    enabled = viewModel.uiStateBiaya.isEntryValid,
                    sedangProses = sedangProses
                )
            }
        }
    }
}

// Isian biaya jasa dan harga sparepart beserta total, dipakai juga oleh form ubah invoice
@Composable
fun FormBiaya(
    uiStateBiaya: UIStateBiaya,
    onValueChange: (DetailBiaya) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val detail = uiStateBiaya.detailBiaya
    val error = uiStateBiaya.errorBiaya
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        KolomNominal(
            value = detail.biayaJasa,
            onValueChange = { onValueChange(detail.copy(biayaJasa = it)) },
            labelRes = R.string.biaya_jasa,
            errorRes = error.biayaJasa,
            enabled = enabled
        )
        KolomNominal(
            value = detail.hargaSparepart,
            onValueChange = { onValueChange(detail.copy(hargaSparepart = it)) },
            labelRes = R.string.harga_sparepart,
            errorRes = error.hargaSparepart,
            enabled = enabled
        )
        detail.total?.let { BarisBiaya(labelRes = R.string.total, nominal = it, tebal = true) }
    }
}