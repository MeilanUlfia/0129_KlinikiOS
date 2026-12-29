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
import com.example.klinikios.uicontroller.route.DestinasiEntrySparepart
import com.example.klinikios.viewmodel.DetailSparepart
import com.example.klinikios.viewmodel.EntrySparepartViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.PilihanSparepart
import com.example.klinikios.viewmodel.StatusMuat
import com.example.klinikios.viewmodel.StatusProses
import com.example.klinikios.viewmodel.UIStateSparepart
import kotlinx.coroutines.launch

// Halaman tambah sparepart, pilihan perangkat dan layanan dimuat lebih dulu
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntrySparepartScreen(
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntrySparepartViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val statusMuat = viewModel.statusMuat
    val statusSimpan = viewModel.statusSimpan

    LaunchedEffect(statusMuat, statusSimpan) {
        when {
            statusSimpan is StatusProses.SesiBerakhir || statusMuat is StatusMuat.SesiBerakhir -> navigateToLogin()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiEntrySparepart.titleRes),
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
                retryAction = viewModel::loadPilihan,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusMuat.Selesai -> EntrySparepartBody(
                uiStateSparepart = viewModel.uiStateSparepart,
                pilihan = viewModel.pilihan,
                statusSimpan = statusSimpan,
                onValueChange = viewModel::updateUiState,
                onSimpanClick = { coroutineScope.launch { viewModel.simpanSparepart() } },
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            )
        }
    }

    if (statusSimpan is StatusProses.Success) {
        DialogBerhasil(pesan = stringResource(R.string.pesan_sparepart_disimpan), onSelesai = navigateBack)
    }
}

// Isi form sparepart, dipakai juga oleh halaman ubah sparepart
@Composable
fun EntrySparepartBody(
    uiStateSparepart: UIStateSparepart,
    pilihan: PilihanSparepart,
    statusSimpan: StatusProses,
    onValueChange: (DetailSparepart) -> Unit,
    onSimpanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        FormSparepart(
            uiStateSparepart = uiStateSparepart,
            pilihan = pilihan,
            onValueChange = onValueChange,
            enabled = statusSimpan !is StatusProses.Loading
        )
        PesanErrorProses(status = statusSimpan)
        TombolProses(
            labelRes = R.string.btn_simpan,
            onClick = onSimpanClick,
            enabled = uiStateSparepart.isEntryValid,
            sedangProses = statusSimpan is StatusProses.Loading
        )
    }
}

// Pilihan perangkat dan layanan, isian nama sparepart, dan harga
@Composable
fun FormSparepart(
    uiStateSparepart: UIStateSparepart,
    pilihan: PilihanSparepart,
    onValueChange: (DetailSparepart) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val detail = uiStateSparepart.detailSparepart
    val error = uiStateSparepart.errorSparepart
    val errorNama = error.namaSparepart
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        PilihanDropdown(
            labelRes = R.string.perangkat,
            opsi = opsiPerangkat(pilihan.daftarPerangkat),
            idTerpilih = detail.idPerangkat,
            onPilih = { onValueChange(detail.copy(idPerangkat = it)) },
            errorRes = error.perangkat,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )
        PilihanDropdown(
            labelRes = R.string.layanan,
            opsi = opsiLayanan(pilihan.daftarLayanan),
            idTerpilih = detail.idLayanan,
            onPilih = { onValueChange(detail.copy(idLayanan = it)) },
            errorRes = error.layanan,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = detail.namaSparepart,
            onValueChange = { onValueChange(detail.copy(namaSparepart = it)) },
            label = { Text(stringResource(R.string.nama_sparepart)) },
            placeholder = { Text(stringResource(R.string.contoh_nama_sparepart)) },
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
            value = detail.harga,
            onValueChange = { onValueChange(detail.copy(harga = it)) },
            labelRes = R.string.harga_sparepart,
            errorRes = error.harga,
            enabled = enabled
        )
    }
}