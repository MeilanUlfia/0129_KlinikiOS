package com.example.klinikios.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.klinikios.R
import com.example.klinikios.uicontroller.route.DestinasiRegistrasi
import com.example.klinikios.viewmodel.DetailRegistrasi
import com.example.klinikios.viewmodel.ErrorRegistrasi
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.RegistrasiViewModel
import com.example.klinikios.viewmodel.StatusRegistrasi
import com.example.klinikios.viewmodel.UIStateRegistrasi
import kotlinx.coroutines.launch

// Halaman registrasi akun pelanggan
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrasiScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegistrasiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiRegistrasi.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        RegistrasiBody(
            uiStateRegistrasi = viewModel.uiStateRegistrasi,
            statusRegistrasi = viewModel.statusRegistrasi,
            onValueChange = viewModel::updateUiState,
            onDaftarClick = { coroutineScope.launch { viewModel.registrasi() } },
            onLoginClick = navigateBack,
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }

    if (viewModel.statusRegistrasi is StatusRegistrasi.Success) {
        DialogRegistrasiBerhasil(onConfirm = navigateBack)
    }
}

// Isi halaman registrasi
@Composable
fun RegistrasiBody(
    uiStateRegistrasi: UIStateRegistrasi,
    statusRegistrasi: StatusRegistrasi,
    onValueChange: (DetailRegistrasi) -> Unit,
    onDaftarClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.padding_extra_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.deskripsi_registrasi),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        FormRegistrasi(
            detailRegistrasi = uiStateRegistrasi.detailRegistrasi,
            errorRegistrasi = uiStateRegistrasi.errorRegistrasi,
            onValueChange = onValueChange,
            enabled = statusRegistrasi !is StatusRegistrasi.Loading,
            modifier = Modifier.fillMaxWidth()
        )
        if (statusRegistrasi is StatusRegistrasi.Error) {
            Text(
                text = statusRegistrasi.pesanServer ?: stringResource(statusRegistrasi.pesanRes),
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }
        Button(
            onClick = onDaftarClick,
            enabled = uiStateRegistrasi.isEntryValid && statusRegistrasi !is StatusRegistrasi.Loading,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (statusRegistrasi is StatusRegistrasi.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(R.dimen.progress_size)),
                    strokeWidth = dimensionResource(R.dimen.progress_stroke)
                )
            } else {
                Text(stringResource(R.string.btn_daftar))
            }
        }
        TextButton(onClick = onLoginClick) {
            Text(stringResource(R.string.sudah_punya_akun))
        }
    }
}

// Form isian registrasi beserta pesan kesalahan tiap isian
@Composable
fun FormRegistrasi(
    detailRegistrasi: DetailRegistrasi,
    errorRegistrasi: ErrorRegistrasi,
    modifier: Modifier = Modifier,
    onValueChange: (DetailRegistrasi) -> Unit = {},
    enabled: Boolean = true
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        IsianRegistrasi(
            value = detailRegistrasi.nama,
            onValueChange = { onValueChange(detailRegistrasi.copy(nama = it)) },
            labelRes = R.string.nama_lengkap,
            icon = Icons.Default.Person,
            errorRes = errorRegistrasi.nama,
            enabled = enabled
        )
        IsianRegistrasi(
            value = detailRegistrasi.email,
            onValueChange = { onValueChange(detailRegistrasi.copy(email = it)) },
            labelRes = R.string.email,
            icon = Icons.Default.Email,
            errorRes = errorRegistrasi.email,
            enabled = enabled,
            keyboardType = KeyboardType.Email
        )
        IsianRegistrasi(
            value = detailRegistrasi.noHp,
            onValueChange = { onValueChange(detailRegistrasi.copy(noHp = it)) },
            labelRes = R.string.no_hp,
            icon = Icons.Default.Phone,
            errorRes = errorRegistrasi.noHp,
            enabled = enabled,
            keyboardType = KeyboardType.Phone
        )
        IsianRegistrasi(
            value = detailRegistrasi.kataSandi,
            onValueChange = { onValueChange(detailRegistrasi.copy(kataSandi = it)) },
            labelRes = R.string.kata_sandi,
            icon = Icons.Default.Lock,
            errorRes = errorRegistrasi.kataSandi,
            enabled = enabled,
            keyboardType = KeyboardType.Password,
            isKataSandi = true
        )
        IsianRegistrasi(
            value = detailRegistrasi.konfirmasiKataSandi,
            onValueChange = { onValueChange(detailRegistrasi.copy(konfirmasiKataSandi = it)) },
            labelRes = R.string.konfirmasi_kata_sandi,
            icon = Icons.Default.Lock,
            errorRes = errorRegistrasi.konfirmasiKataSandi,
            enabled = enabled,
            keyboardType = KeyboardType.Password,
            isKataSandi = true
        )
    }
}

// Satu kolom isian dengan ikon dan pesan kesalahan di bawahnya
@Composable
fun IsianRegistrasi(
    value: String,
    onValueChange: (String) -> Unit,
    @StringRes labelRes: Int,
    icon: ImageVector,
    @StringRes errorRes: Int?,
    enabled: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text,
    isKataSandi: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(labelRes)) },
        leadingIcon = { Icon(imageVector = icon, contentDescription = null) },
        isError = errorRes != null,
        supportingText = if (errorRes != null) { { Text(stringResource(errorRes)) } } else null,
        visualTransformation = if (isKataSandi) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        enabled = enabled,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

// Dialog pemberitahuan registrasi berhasil
@Composable
fun DialogRegistrasiBerhasil(onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onConfirm,
        title = { Text(stringResource(R.string.registrasi_berhasil_judul)) },
        text = { Text(stringResource(R.string.registrasi_berhasil_pesan)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.ok))
            }
        }
    )
}