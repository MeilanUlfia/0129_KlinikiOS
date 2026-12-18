package com.example.klinikios.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.klinikios.R
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.SplashViewModel
import com.example.klinikios.viewmodel.StatusSplash

// Halaman pembuka yang memeriksa sesi login
@Composable
fun SplashScreen(
    navigateToLogin: () -> Unit,
    navigateToBeranda: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusSplash = viewModel.statusSplash

    LaunchedEffect(statusSplash) {
        when (statusSplash) {
            is StatusSplash.KeLogin -> navigateToLogin()
            is StatusSplash.KeBeranda -> navigateToBeranda(statusSplash.peran)
            is StatusSplash.Memeriksa -> Unit
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_extra_large)),
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.padding_medium),
            Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(R.string.tagline),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        CircularProgressIndicator()
    }
}