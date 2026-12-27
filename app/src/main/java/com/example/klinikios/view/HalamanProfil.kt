package com.example.klinikios.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.klinikios.R
import com.example.klinikios.modeldata.DataPengguna
import com.example.klinikios.uicontroller.route.DestinasiProfil
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.ProfilViewModel
import com.example.klinikios.viewmodel.StatusUiProfil
import kotlinx.coroutines.launch

// Halaman profil pengguna yang sedang login
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    navigasiBawah: @Composable () -> Unit = {},
    viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val statusUiProfil = viewModel.statusUiProfil

    LaunchedEffect(statusUiProfil) {
        if (statusUiProfil is StatusUiProfil.SesiBerakhir) navigateToLogin()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiProfil.titleRes),
                canNavigateBack = false
            )
        },
        bottomBar = navigasiBawah
    ) { innerPadding ->
        when (statusUiProfil) {
            is StatusUiProfil.Loading, is StatusUiProfil.SesiBerakhir -> LoadingScreen(
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiProfil.Error -> ErrorScreen(
                pesanRes = statusUiProfil.pesanRes,
                retryAction = viewModel::loadProfil,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiProfil.Success -> ProfilBody(
                pengguna = statusUiProfil.pengguna,
                sedangKeluar = viewModel.sedangKeluar,
                onKeluarClick = {
                    coroutineScope.launch {
                        viewModel.keluar()
                        navigateToLogin()
                    }
                },
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            )
        }
    }
}

// Isi halaman profil: data pengguna dan tombol Keluar
@Composable
fun ProfilBody(
    pengguna: DataPengguna,
    sedangKeluar: Boolean,
    onKeluarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(dimensionResource(R.dimen.ikon_besar))
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
        ) {
            Column(
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                BarisProfil(labelRes = R.string.nama_lengkap, nilai = pengguna.nama)
                BarisProfil(labelRes = R.string.email, nilai = pengguna.email)
                BarisProfil(labelRes = R.string.no_hp, nilai = pengguna.noHp)
            }
        }
        OutlinedButton(
            onClick = onKeluarClick,
            enabled = !sedangKeluar,
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (sedangKeluar) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(R.dimen.progress_size)),
                    strokeWidth = dimensionResource(R.dimen.progress_stroke)
                )
            } else {
                Text(stringResource(R.string.btn_keluar))
            }
        }
    }
}

// Satu baris data profil berisi label dan nilainya
@Composable
fun BarisProfil(
    @StringRes labelRes: Int,
    nilai: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}