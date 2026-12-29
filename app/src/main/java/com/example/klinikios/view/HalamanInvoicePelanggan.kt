package com.example.klinikios.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.klinikios.R
import com.example.klinikios.uicontroller.route.DestinasiInvoicePelanggan
import com.example.klinikios.viewmodel.InvoicePelangganViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusMuat
import com.example.klinikios.viewmodel.StatusProses

// Halaman invoice milik Pelanggan beserta tombol Simpan ke Perangkat
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoicePelangganScreen(
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InvoicePelangganViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusMuat = viewModel.statusMuat
    val statusSimpan = viewModel.statusSimpan

    LaunchedEffect(statusMuat) {
        if (statusMuat is StatusMuat.SesiBerakhir) navigateToLogin()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiInvoicePelanggan.titleRes),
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
                IsiInvoice(invoice = viewModel.invoice)
                TombolProses(
                    labelRes = R.string.btn_simpan_ke_perangkat,
                    onClick = viewModel::simpanKePerangkat,
                    enabled = true,
                    sedangProses = statusSimpan is StatusProses.Loading
                )
            }
        }
    }

    when (statusSimpan) {
        is StatusProses.Success -> DialogPesan(
            judulRes = R.string.berhasil_disimpan,
            pesan = stringResource(R.string.pesan_berhasil_simpan),
            onTutup = viewModel::selesaiSimpan
        )
        is StatusProses.Error -> DialogPesan(
            judulRes = R.string.gagal_simpan_berkas,
            pesan = stringResource(statusSimpan.pesanRes),
            onTutup = viewModel::selesaiSimpan
        )
        else -> Unit
    }
}