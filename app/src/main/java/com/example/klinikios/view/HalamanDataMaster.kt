package com.example.klinikios.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.klinikios.R
import com.example.klinikios.uicontroller.route.DestinasiDataMaster

// Halaman Data Master berisi menu data acuan Admin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataMasterScreen(
    navigateToPerangkat: () -> Unit,
    navigateToLayanan: () -> Unit,
    navigateToSparepart: () -> Unit,
    modifier: Modifier = Modifier,
    navigasiBawah: @Composable () -> Unit = {}
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiDataMaster.titleRes),
                canNavigateBack = false
            )
        },
        bottomBar = navigasiBawah
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            Text(
                text = stringResource(R.string.deskripsi_data_master),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            MenuDataMaster(
                ikon = Icons.Default.Phone,
                judulRes = R.string.judul_perangkat,
                deskripsiRes = R.string.deskripsi_perangkat,
                onClick = navigateToPerangkat
            )
            MenuDataMaster(
                ikon = Icons.Default.Build,
                judulRes = R.string.judul_layanan,
                deskripsiRes = R.string.deskripsi_layanan,
                onClick = navigateToLayanan
            )
            MenuDataMaster(
                ikon = Icons.Default.Settings,
                judulRes = R.string.judul_sparepart,
                deskripsiRes = R.string.deskripsi_sparepart,
                onClick = navigateToSparepart
            )
        }
    }
}

// Satu kartu menu Data Master
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuDataMaster(
    ikon: ImageVector,
    @StringRes judulRes: Int,
    @StringRes deskripsiRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            Icon(
                imageVector = ikon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(dimensionResource(R.dimen.ikon_menu))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(judulRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(deskripsiRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}