package com.example.klinikios.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.klinikios.R
import com.example.klinikios.uicontroller.route.DestinasiEditLayanan
import com.example.klinikios.viewmodel.EditLayananViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusMuat
import com.example.klinikios.viewmodel.StatusProses
import kotlinx.coroutines.launch

// Halaman ubah layanan, memakai form yang sama dengan halaman tambah
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditLayananScreen(
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditLayananViewModel = viewModel(factory = PenyediaViewModel.Factory)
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
                title = stringResource(DestinasiEditLayanan.titleRes),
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
                retryAction = viewModel::loadLayanan,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusMuat.Selesai -> EntryLayananBody(
                uiStateLayanan = viewModel.uiStateLayanan,
                statusSimpan = statusSimpan,
                onValueChange = viewModel::updateUiState,
                onSimpanClick = { coroutineScope.launch { viewModel.ubahLayanan() } },
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            )
        }
    }

    if (statusSimpan is StatusProses.Success) {
        DialogBerhasil(pesan = stringResource(R.string.pesan_layanan_disimpan), onSelesai = navigateBack)
    }
}