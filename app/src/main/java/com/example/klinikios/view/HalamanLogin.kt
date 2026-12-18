package com.example.klinikios.view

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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.klinikios.R
import com.example.klinikios.uicontroller.route.DestinasiLogin
import com.example.klinikios.viewmodel.DetailLogin
import com.example.klinikios.viewmodel.LoginViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusLogin
import com.example.klinikios.viewmodel.UIStateLogin
import kotlinx.coroutines.launch

// Halaman login
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navigateToBeranda: (String) -> Unit,
    navigateToRegistrasi: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            KlinikTopAppBar(
                title = stringResource(DestinasiLogin.titleRes),
                canNavigateBack = false
            )
        }
    ) { innerPadding ->
        LoginBody(
            uiStateLogin = viewModel.uiStateLogin,
            statusLogin = viewModel.statusLogin,
            onLoginValueChange = viewModel::updateUiState,
            onLoginClick = {
                coroutineScope.launch {
                    viewModel.login()?.let { peran -> navigateToBeranda(peran) }
                }
            },
            onRegistrasiClick = navigateToRegistrasi,
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

// Isi halaman login
@Composable
fun LoginBody(
    uiStateLogin: UIStateLogin,
    statusLogin: StatusLogin,
    onLoginValueChange: (DetailLogin) -> Unit,
    onLoginClick: () -> Unit,
    onRegistrasiClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.padding_extra_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(R.string.deskripsi_login),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        FormLogin(
            detailLogin = uiStateLogin.detailLogin,
            onValueChange = onLoginValueChange,
            enabled = statusLogin !is StatusLogin.Loading,
            modifier = Modifier.fillMaxWidth()
        )
        if (statusLogin is StatusLogin.Error) {
            Text(
                text = statusLogin.pesanServer ?: stringResource(statusLogin.pesanRes),
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }
        Button(
            onClick = onLoginClick,
            enabled = uiStateLogin.isEntryValid && statusLogin !is StatusLogin.Loading,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (statusLogin is StatusLogin.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(R.dimen.progress_size)),
                    strokeWidth = dimensionResource(R.dimen.progress_stroke)
                )
            } else {
                Text(stringResource(R.string.btn_masuk))
            }
        }
        TextButton(onClick = onRegistrasiClick) {
            Text(stringResource(R.string.belum_punya_akun))
        }
    }
}

// Form isian email dan kata sandi
@Composable
fun FormLogin(
    detailLogin: DetailLogin,
    modifier: Modifier = Modifier,
    onValueChange: (DetailLogin) -> Unit = {},
    enabled: Boolean = true
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        OutlinedTextField(
            value = detailLogin.email,
            onValueChange = { onValueChange(detailLogin.copy(email = it)) },
            label = { Text(stringResource(R.string.email)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = detailLogin.kataSandi,
            onValueChange = { onValueChange(detailLogin.copy(kataSandi = it)) },
            label = { Text(stringResource(R.string.kata_sandi)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}