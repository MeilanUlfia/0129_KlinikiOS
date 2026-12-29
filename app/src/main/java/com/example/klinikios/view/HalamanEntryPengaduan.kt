package com.example.klinikios.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.klinikios.R
import com.example.klinikios.modeldata.DataPerangkat
import com.example.klinikios.modeldata.KategoriPerangkat
import com.example.klinikios.modeldata.PANJANG_KELUHAN
import com.example.klinikios.modeldata.PANJANG_NAMA_MODEL
import com.example.klinikios.uicontroller.route.DestinasiEntryPengaduan
import com.example.klinikios.viewmodel.DetailPengaduan
import com.example.klinikios.viewmodel.EntryPengaduanViewModel
import com.example.klinikios.viewmodel.PenyediaViewModel
import com.example.klinikios.viewmodel.StatusMuat
import com.example.klinikios.viewmodel.StatusProses
import com.example.klinikios.viewmodel.UIStatePengaduan
import kotlinx.coroutines.launch

// Halaman buat pengaduan, daftar model dimuat lebih dulu
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryPengaduanScreen(
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryPengaduanViewModel = viewModel(factory = PenyediaViewModel.Factory)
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
                title = stringResource(DestinasiEntryPengaduan.titleRes),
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
                retryAction = viewModel::loadPerangkat,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusMuat.Selesai -> EntryPengaduanBody(
                uiStatePengaduan = viewModel.uiStatePengaduan,
                daftarPerangkat = viewModel.daftarPerangkat,
                statusSimpan = statusSimpan,
                labelTombolRes = R.string.btn_kirim_pengaduan,
                onValueChange = viewModel::updateUiState,
                onPilihFoto = viewModel::pilihFoto,
                onHapusFoto = viewModel::hapusFoto,
                onSimpanClick = { coroutineScope.launch { viewModel.simpanPengaduan() } },
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            )
        }
    }

    if (statusSimpan is StatusProses.Success) {
        DialogBerhasil(pesan = stringResource(R.string.pesan_pengaduan_terkirim), onSelesai = navigateBack)
    }
}

// Isi form pengaduan, dipakai juga oleh halaman ubah pengaduan
@Composable
fun EntryPengaduanBody(
    uiStatePengaduan: UIStatePengaduan,
    daftarPerangkat: List<DataPerangkat>,
    statusSimpan: StatusProses,
    @StringRes labelTombolRes: Int,
    onValueChange: (DetailPengaduan) -> Unit,
    onPilihFoto: (Uri) -> Unit,
    onHapusFoto: () -> Unit,
    onSimpanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        FormPengaduan(
            uiStatePengaduan = uiStatePengaduan,
            daftarPerangkat = daftarPerangkat,
            onValueChange = onValueChange,
            onPilihFoto = onPilihFoto,
            onHapusFoto = onHapusFoto,
            enabled = statusSimpan !is StatusProses.Loading
        )
        PesanErrorProses(status = statusSimpan)
        TombolProses(
            labelRes = labelTombolRes,
            onClick = onSimpanClick,
            enabled = uiStatePengaduan.isEntryValid,
            sedangProses = statusSimpan is StatusProses.Loading
        )
    }
}

// Pilihan kategori, model perangkat, keluhan, dan foto kerusakan
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPengaduan(
    uiStatePengaduan: UIStatePengaduan,
    daftarPerangkat: List<DataPerangkat>,
    onValueChange: (DetailPengaduan) -> Unit,
    onPilihFoto: (Uri) -> Unit,
    onHapusFoto: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val detail = uiStatePengaduan.detailPengaduan
    val error = uiStatePengaduan.errorPengaduan
    val errorKeluhan = error.keluhan
    val pemilihFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPilihFoto(uri)
    }
    val bukaGaleri = {
        pemilihFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        Text(
            text = stringResource(R.string.kategori),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            KategoriPerangkat.semua.forEachIndexed { indeks, kategori ->
                SegmentedButton(
                    selected = detail.kategori == kategori,
                    onClick = { onValueChange(detail.copy(kategori = kategori)) },
                    shape = SegmentedButtonDefaults.itemShape(indeks, KategoriPerangkat.semua.size),
                    enabled = enabled
                ) {
                    Text(kategori)
                }
            }
        }
        PilihanModel(
            kataModel = detail.kataModel,
            daftarModel = daftarPerangkat.filter { it.kategori == detail.kategori },
            onKetik = { onValueChange(detail.copy(kataModel = it)) },
            errorRes = error.model,
            enabled = enabled
        )
        OutlinedTextField(
            value = detail.keluhan,
            onValueChange = { onValueChange(detail.copy(keluhan = it.take(PANJANG_KELUHAN.last))) },
            label = { Text(stringResource(R.string.keluhan)) },
            placeholder = { Text(stringResource(R.string.contoh_keluhan)) },
            isError = errorKeluhan != null,
            supportingText = {
                Text(
                    if (errorKeluhan != null) {
                        stringResource(errorKeluhan)
                    } else {
                        stringResource(R.string.jumlah_karakter, detail.keluhan.trim().length, PANJANG_KELUHAN.last)
                    }
                )
            },
            minLines = 5,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = stringResource(R.string.foto_kerusakan),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = stringResource(R.string.keterangan_foto),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        val foto: Any? = detail.foto ?: detail.fotoUrl?.takeIf { !detail.hapusFoto }
        if (foto != null) {
            AsyncImage(
                model = foto,
                contentDescription = stringResource(R.string.deskripsi_foto),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.tinggi_foto))
                    .clip(MaterialTheme.shapes.medium)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                OutlinedButton(onClick = bukaGaleri, enabled = enabled, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.btn_ganti_foto))
                }
                OutlinedButton(onClick = onHapusFoto, enabled = enabled, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.btn_hapus_foto))
                }
            }
        } else {
            OutlinedButton(onClick = bukaGaleri, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.btn_pilih_foto))
            }
        }
        uiStatePengaduan.errorFoto?.let {
            Text(
                text = stringResource(it),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

// Kolom model perangkat yang dapat diketik untuk menyaring daftar model pada kategori terpilih
@Composable
fun PilihanModel(
    kataModel: String,
    daftarModel: List<DataPerangkat>,
    onKetik: (String) -> Unit,
    @StringRes errorRes: Int?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var terbuka by remember { mutableStateOf(false) }
    var lebarKolom by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    val hasil = daftarModel.filter { it.namaModel.contains(kataModel.trim(), ignoreCase = true) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = kataModel,
            onValueChange = {
                onKetik(it.take(PANJANG_NAMA_MODEL.last))
                terbuka = true
            },
            label = { Text(stringResource(R.string.model_perangkat)) },
            placeholder = { Text(stringResource(R.string.ketik_model)) },
            trailingIcon = {
                IconButton(onClick = { terbuka = !terbuka }, enabled = enabled) {
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                }
            },
            isError = errorRes != null,
            supportingText = if (errorRes != null) {
                { Text(stringResource(errorRes)) }
            } else {
                null
            },
            enabled = enabled,
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { lebarKolom = with(density) { it.size.width.toDp() } }
        )
        // Popup tidak mengambil fokus agar pengguna tetap dapat mengetik sambil melihat hasil saringan
        DropdownMenu(
            expanded = terbuka,
            onDismissRequest = { terbuka = false },
            properties = PopupProperties(focusable = false),
            modifier = Modifier.width(lebarKolom)
        ) {
            if (hasil.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.data_tidak_ditemukan)) },
                    onClick = { terbuka = false },
                    enabled = false
                )
            }
            hasil.forEach { perangkat ->
                DropdownMenuItem(
                    text = { Text(perangkat.namaModel) },
                    onClick = {
                        onKetik(perangkat.namaModel)
                        terbuka = false
                    }
                )
            }
        }
    }
}