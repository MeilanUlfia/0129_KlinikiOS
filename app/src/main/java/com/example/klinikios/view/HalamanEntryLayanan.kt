package com.example.klinikios.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.klinikios.uicontroller.route.DestinasiEntryLayanan
import com.example.klinikios.viewmodel.DetailLayanan
import com.example.klinikios.viewmodel.EntryLayananViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusProses
import com.example.klinikios.viewmodel.UIStateLayanan
import kotlinx.coroutines.launch

// Halaman tambah layanan
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryLayananScreen(
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryLayananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val statusSimpan = viewModel.statusSimpan

    LaunchedEffect(statusSimpan) {
        when (statusSimpan) {
            is StatusProses.SesiBerakhir -> navigateToLogin()
            else -> Unit
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiEntryLayanan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        EntryLayananBody(
            uiStateLayanan = viewModel.uiStateLayanan,
            statusSimpan = statusSimpan,
            onValueChange = viewModel::updateUiState,
            onSimpanClick = { coroutineScope.launch { viewModel.simpanLayanan() } },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }

    if (statusSimpan is StatusProses.Success) {
        DialogBerhasil(pesan = stringResource(R.string.pesan_layanan_disimpan), onSelesai = navigateBack)
    }
}

// Isi form layanan, dipakai juga oleh halaman ubah layanan
@Composable
fun EntryLayananBody(
    uiStateLayanan: UIStateLayanan,
    statusSimpan: StatusProses,
    onValueChange: (DetailLayanan) -> Unit,
    onSimpanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        FormLayanan(
            uiStateLayanan = uiStateLayanan,
            onValueChange = onValueChange,
            enabled = statusSimpan !is StatusProses.Loading
        )
        PesanErrorProses(status = statusSimpan)
        TombolProses(
            labelRes = R.string.btn_simpan,
            onClick = onSimpanClick,
            enabled = uiStateLayanan.isEntryValid,
            sedangProses = statusSimpan is StatusProses.Loading
        )
    }
}

// Isian nama layanan dan biaya jasa
@Composable
fun FormLayanan(
    uiStateLayanan: UIStateLayanan,
    onValueChange: (DetailLayanan) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val detail = uiStateLayanan.detailLayanan
    val error = uiStateLayanan.errorLayanan
    val errorNama = error.namaLayanan
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        OutlinedTextField(
            value = detail.namaLayanan,
            onValueChange = { onValueChange(detail.copy(namaLayanan = it)) },
            label = { Text(stringResource(R.string.nama_layanan)) },
            placeholder = { Text(stringResource(R.string.contoh_nama_layanan)) },
            isError = errorNama != null,
            supportingText = if (errorNama != null) {
                { Text(stringResource(errorNama)) }
            } else {
                null
            },
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        KolomNominal(
            value = detail.biayaJasa,
            onValueChange = { onValueChange(detail.copy(biayaJasa = it)) },
            labelRes = R.string.biaya_jasa,
            errorRes = error.biayaJasa,
            enabled = enabled
        )
    }
}