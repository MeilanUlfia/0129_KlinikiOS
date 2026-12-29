package com.example.klinikios.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.klinikios.R
import com.example.klinikios.modeldata.KategoriPerangkat
import com.example.klinikios.uicontroller.route.DestinasiEntryPerangkat
import com.example.klinikios.viewmodel.DetailPerangkat
import com.example.klinikios.viewmodel.EntryPerangkatViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusProses
import com.example.klinikios.viewmodel.UIStatePerangkat
import kotlinx.coroutines.launch

// Halaman tambah perangkat
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryPerangkatScreen(
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryPerangkatViewModel = viewModel(factory = PenyediaViewModel.Factory)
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
                title = stringResource(DestinasiEntryPerangkat.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        EntryPerangkatBody(
            uiStatePerangkat = viewModel.uiStatePerangkat,
            statusSimpan = statusSimpan,
            onValueChange = viewModel::updateUiState,
            onSimpanClick = { coroutineScope.launch { viewModel.simpanPerangkat() } },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }

    if (statusSimpan is StatusProses.Success) {
        DialogBerhasil(pesan = stringResource(R.string.pesan_perangkat_disimpan), onSelesai = navigateBack)
    }
}

// Isi form perangkat, dipakai juga oleh halaman ubah perangkat
@Composable
fun EntryPerangkatBody(
    uiStatePerangkat: UIStatePerangkat,
    statusSimpan: StatusProses,
    onValueChange: (DetailPerangkat) -> Unit,
    onSimpanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        FormPerangkat(
            uiStatePerangkat = uiStatePerangkat,
            onValueChange = onValueChange,
            enabled = statusSimpan !is StatusProses.Loading
        )
        PesanErrorProses(status = statusSimpan)
        TombolProses(
            labelRes = R.string.btn_simpan,
            onClick = onSimpanClick,
            enabled = uiStatePerangkat.isEntryValid,
            sedangProses = statusSimpan is StatusProses.Loading
        )
    }
}

// Pilihan kategori dan isian nama model
@Composable
fun FormPerangkat(
    uiStatePerangkat: UIStatePerangkat,
    onValueChange: (DetailPerangkat) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val detail = uiStatePerangkat.detailPerangkat
    val errorNamaModel = uiStatePerangkat.errorNamaModel
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        Text(
            text = stringResource(R.string.kategori),
            style = MaterialTheme.typography.titleSmall
        )
        Row(modifier = Modifier.selectableGroup()) {
            KategoriPerangkat.semua.forEach { kategori ->
                Row(
                    modifier = Modifier
                        .selectable(
                            selected = detail.kategori == kategori,
                            enabled = enabled,
                            role = Role.RadioButton,
                            onClick = { onValueChange(detail.copy(kategori = kategori)) }
                        )
                        .padding(end = dimensionResource(R.dimen.padding_medium)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = detail.kategori == kategori,
                        onClick = null,
                        enabled = enabled
                    )
                    Text(text = kategori)
                }
            }
        }
        OutlinedTextField(
            value = detail.namaModel,
            onValueChange = { onValueChange(detail.copy(namaModel = it)) },
            label = { Text(stringResource(R.string.nama_model)) },
            placeholder = { Text(stringResource(R.string.contoh_nama_model)) },
            isError = errorNamaModel != null,
            supportingText = if (errorNamaModel != null) {
                { Text(stringResource(errorNamaModel)) }
            } else {
                null
            },
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}