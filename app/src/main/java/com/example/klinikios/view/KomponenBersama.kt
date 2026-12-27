package com.example.klinikios.view

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.klinikios.R
import com.example.klinikios.viewmodel.StatusProses
import com.example.klinikios.viewmodel.saringAngka
import java.util.Locale

// Tampilan saat data sedang dimuat
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Text(
            text = stringResource(R.string.memuat),
            modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_medium))
        )
    }
}

// Tampilan saat gagal memuat data, dengan tombol Coba Lagi
@Composable
fun ErrorScreen(
    @StringRes pesanRes: Int,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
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
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(dimensionResource(R.dimen.ikon_besar))
        )
        Text(
            text = stringResource(pesanRes),
            textAlign = TextAlign.Center
        )
        Button(onClick = retryAction) {
            Text(stringResource(R.string.coba_lagi))
        }
    }
}

// Pesan untuk daftar kosong atau pencarian tanpa hasil
@Composable
fun PesanKosong(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_extra_large)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.data_tidak_ditemukan),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Kolom pencarian dengan ikon kaca pembesar
@Composable
fun KolomCari(
    value: String,
    onValueChange: (String) -> Unit,
    @StringRes placeholderRes: Int,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(stringResource(placeholderRes)) },
        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    )
}

// Label kecil berwarna, misalnya kategori perangkat
@Composable
fun LabelKecil(teks: String, modifier: Modifier = Modifier) {
    Text(
        text = teks,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier
            .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.small)
            .padding(
                horizontal = dimensionResource(R.dimen.padding_small),
                vertical = dimensionResource(R.dimen.padding_extra_small)
            )
    )
}

// Kolom isian nominal rupiah, hanya menerima angka dan menampilkan format rupiah di bawahnya
@Composable
fun KolomNominal(
    value: String,
    onValueChange: (String) -> Unit,
    @StringRes labelRes: Int,
    @StringRes errorRes: Int?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val nominal = value.toIntOrNull()
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(saringAngka(it)) },
        label = { Text(stringResource(labelRes)) },
        isError = errorRes != null,
        supportingText = if (errorRes != null) {
            { Text(stringResource(errorRes)) }
        } else if (nominal != null) {
            { Text(teksRupiah(nominal)) }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        enabled = enabled,
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}

// Satu pilihan pada dropdown
data class OpsiPilihan(val id: Int, val label: String)

// Kolom pilihan berbentuk dropdown. Id 0 berarti belum dipilih, atau Semua jika opsiSemuaRes diisi
@Composable
fun PilihanDropdown(
    @StringRes labelRes: Int,
    opsi: List<OpsiPilihan>,
    idTerpilih: Int,
    onPilih: (Int) -> Unit,
    modifier: Modifier = Modifier,
    @StringRes opsiSemuaRes: Int? = null,
    @StringRes errorRes: Int? = null,
    enabled: Boolean = true
) {
    var terbuka by remember { mutableStateOf(false) }
    var lebarKolom by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    val teksSemua = opsiSemuaRes?.let { stringResource(it) }
    val teksTerpilih = opsi.find { it.id == idTerpilih }?.label ?: teksSemua.orEmpty()

    Box(modifier = modifier) {
        OutlinedTextField(
            value = teksTerpilih,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(labelRes)) },
            trailingIcon = { Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null) },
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
        // Lapisan di atas kolom agar seluruh kolom dapat ditekan untuk membuka pilihan
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(enabled = enabled) { terbuka = true }
        )
        DropdownMenu(
            expanded = terbuka,
            onDismissRequest = { terbuka = false },
            modifier = Modifier.width(lebarKolom)
        ) {
            if (teksSemua != null) {
                DropdownMenuItem(
                    text = { Text(teksSemua) },
                    onClick = {
                        terbuka = false
                        onPilih(0)
                    }
                )
            } else if (opsi.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.data_tidak_ditemukan)) },
                    onClick = { terbuka = false },
                    enabled = false
                )
            }
            opsi.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item.label) },
                    onClick = {
                        terbuka = false
                        onPilih(item.id)
                    }
                )
            }
        }
    }
}

// Tombol simpan yang menampilkan loading saat proses berjalan
@Composable
fun TombolProses(
    @StringRes labelRes: Int,
    onClick: () -> Unit,
    enabled: Boolean,
    sedangProses: Boolean,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled && !sedangProses,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    ) {
        if (sedangProses) {
            CircularProgressIndicator(
                modifier = Modifier.size(dimensionResource(R.dimen.progress_size)),
                strokeWidth = dimensionResource(R.dimen.progress_stroke)
            )
        } else {
            Text(stringResource(labelRes))
        }
    }
}

// Pesan kesalahan dari proses simpan, ubah, atau hapus
@Composable
fun PesanErrorProses(status: StatusProses, modifier: Modifier = Modifier) {
    if (status is StatusProses.Error) {
        Text(
            text = status.pesanServer ?: stringResource(status.pesanRes),
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = modifier.fillMaxWidth()
        )
    }
}

// Dialog konfirmasi sebelum data dihapus
@Composable
fun DialogKonfirmasiHapus(
    pesan: String,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(stringResource(R.string.judul_hapus)) },
        text = { Text(pesan) },
        confirmButton = {
            TextButton(onClick = onKonfirmasi) {
                Text(
                    text = stringResource(R.string.btn_hapus),
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal) {
                Text(stringResource(R.string.btn_batal))
            }
        }
    )
}

// Dialog pemberitahuan dengan satu tombol OK
@Composable
fun DialogPesan(
    @StringRes judulRes: Int,
    pesan: String,
    onTutup: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text(stringResource(judulRes)) },
        text = { Text(pesan) },
        confirmButton = {
            TextButton(onClick = onTutup) {
                Text(stringResource(R.string.ok))
            }
        }
    )
}

// Satu menu pada navigasi bawah
data class MenuNavigasi(
    val route: String,
    @StringRes val labelRes: Int,
    val ikon: ImageVector
)

// Navigasi bawah sesuai menu peran, tidak tampil jika menu kurang dari dua
@Composable
fun NavigasiBawah(
    menu: List<MenuNavigasi>,
    ruteAktif: String?,
    onPilih: (String) -> Unit
) {
    if (menu.size < 2) return
    NavigationBar {
        menu.forEach { item ->
            NavigationBarItem(
                selected = ruteAktif == item.route,
                onClick = { if (ruteAktif != item.route) onPilih(item.route) },
                icon = { Icon(imageVector = item.ikon, contentDescription = null) },
                label = { Text(stringResource(item.labelRes)) }
            )
        }
    }
}

// Mengubah angka menjadi format rupiah dari strings.xml, misalnya Rp1.250.000
@Composable
fun teksRupiah(nominal: Int): String =
    stringResource(R.string.format_rupiah, String.format(Locale.forLanguageTag("id-ID"), "%,d", nominal))