package com.example.klinikios.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.klinikios.R
import com.example.klinikios.modeldata.PANJANG_ALASAN
import com.example.klinikios.uicontroller.route.DestinasiUbahInvoice
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusMuat
import com.example.klinikios.viewmodel.StatusProses
import com.example.klinikios.viewmodel.UbahInvoiceViewModel
import kotlinx.coroutines.launch

// Form ubah biaya invoice, hanya biaya jasa dan harga sparepart dengan alasan perubahan
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UbahInvoiceScreen(
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UbahInvoiceViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val statusMuat = viewModel.statusMuat
    val statusSimpan = viewModel.statusSimpan
    val errorAlasan = viewModel.errorAlasan
    val sedangProses = statusSimpan is StatusProses.Loading

    LaunchedEffect(statusMuat, statusSimpan) {
        when {
            statusSimpan is StatusProses.Success -> navigateBack()
            statusSimpan is StatusProses.SesiBerakhir || statusMuat is StatusMuat.SesiBerakhir -> navigateToLogin()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiUbahInvoice.titleRes),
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
                retryAction = viewModel::loadInvoice,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusMuat.Selesai -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                Text(
                    text = viewModel.invoice.noInvoice,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                FormBiaya(
                    uiStateBiaya = viewModel.uiStateBiaya,
                    onValueChange = viewModel::updateBiaya,
                    enabled = !sedangProses
                )
                OutlinedTextField(
                    value = viewModel.alasan,
                    onValueChange = viewModel::updateAlasan,
                    label = { Text(stringResource(R.string.alasan_perubahan)) },
                    placeholder = { Text(stringResource(R.string.contoh_alasan)) },
                    isError = errorAlasan != null,
                    supportingText = {
                        Text(
                            if (errorAlasan != null) {
                                stringResource(errorAlasan)
                            } else {
                                stringResource(R.string.jumlah_karakter, viewModel.alasan.trim().length, PANJANG_ALASAN.last)
                            }
                        )
                    },
                    minLines = 3,
                    enabled = !sedangProses,
                    modifier = Modifier.fillMaxWidth()
                )
                PesanErrorProses(status = statusSimpan)
                TombolProses(
                    labelRes = R.string.btn_simpan,
                    onClick = { coroutineScope.launch { viewModel.ubahInvoice() } },
                    enabled = viewModel.uiStateBiaya.isEntryValid && viewModel.alasan.isNotBlank(),
                    sedangProses = sedangProses
                )
            }
        }
    }
}