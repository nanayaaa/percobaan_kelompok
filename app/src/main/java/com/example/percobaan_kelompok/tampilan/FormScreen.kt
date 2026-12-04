package com.example.percobaan_kelompok.tampilan

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.percobaan_kelompok.model.SALDO_AWAL
import com.example.percobaan_kelompok.model.Transaksi
import com.example.percobaan_kelompok.model.daftarKategori
import com.example.percobaan_kelompok.model.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    transaksiAwal: Transaksi? = null,
    sisaSaldo: Int = SALDO_AWAL,
    onSimpan: (nama: String, nominal: Int, kategori: String, fotoUri: String?) -> Unit,
    onBatal: () -> Unit
) {
    val sedangEdit = transaksiAwal != null
    // Saat mode Edit, nominal lama dikembalikan dulu ke batas saldo yang boleh dipakai
    val batasSaldo = sisaSaldo + (transaksiAwal?.nominal ?: 0)

    // rememberSaveable agar isian form tidak hilang saat layar diputar
    var nama by rememberSaveable(transaksiAwal?.id) {
        mutableStateOf(transaksiAwal?.nama ?: "")
    }
    var nominal by rememberSaveable(transaksiAwal?.id) {
        mutableStateOf(transaksiAwal?.nominal?.toString() ?: "")
    }
    var kategori by rememberSaveable(transaksiAwal?.id) {
        mutableStateOf(transaksiAwal?.kategori ?: daftarKategori.first())
    }
    var fotoUri by rememberSaveable(transaksiAwal?.id) {
        mutableStateOf(transaksiAwal?.fotoUri)
    }
    var pesanError by remember { mutableStateOf<String?>(null) }

    // Cek langsung saat user mengetik nominal apakah melebihi sisa saldo
    val angkaNominalSaatIni = nominal.toLongOrNull() ?: 0L
    val melebihiSaldo = nominal.isNotEmpty() && angkaNominalSaatIni > batasSaldo

    val pemilihFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            fotoUri = uri.toString()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (sedangEdit) "Edit Pengeluaran" else "Tambah Pengeluaran")
                },
                navigationIcon = {
                    IconButton(onClick = onBatal) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = {
                    nama = it
                    pesanError = null
                },
                label = { Text("Nama") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = nominal,
                onValueChange = { input ->
                    if (input.all { it.isDigit() } && input.length <= 10) {
                        nominal = input
                        pesanError = null
                    }
                },
                label = { Text("Nominal (Rp)") },
                singleLine = true,
                isError = melebihiSaldo,
                supportingText = {
                    if (melebihiSaldo) {
                        Text(
                            text = "Nominal melebihi sisa saldo (${formatRupiah(batasSaldo)})",
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text("Sisa saldo tersedia: ${formatRupiah(batasSaldo)}")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Kategori", fontWeight = FontWeight.SemiBold)
            for (baris in daftarKategori.chunked(2)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (itemKategori in baris) {
                        FilterChip(
                            selected = kategori == itemKategori,
                            onClick = { kategori = itemKategori },
                            label = { Text(itemKategori) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Text("Foto Bukti (Opsional)", fontWeight = FontWeight.SemiBold)

            OutlinedTextField(
                value = fotoUri ?: "",
                onValueChange = { teks -> fotoUri = teks.ifBlank { null } },
                label = { Text("URL Foto / URI") },
                placeholder = { Text("https://... atau pilih dari galeri") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        pemilihFoto.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (fotoUri == null) "Pilih dari Galeri" else "Ganti Foto")
                }

                if (!fotoUri.isNullOrBlank()) {
                    TextButton(onClick = { fotoUri = null }) {
                        Text("Hapus Foto", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (!fotoUri.isNullOrBlank()) {
                AsyncImage(
                    model = fotoUri,
                    contentDescription = "Preview foto pengeluaran",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            if (pesanError != null) {
                Text(
                    text = pesanError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val angkaNominal = nominal.toIntOrNull()
                    when {
                        nama.isBlank() -> pesanError = "Nama pengeluaran tidak boleh kosong"
                        angkaNominal == null || angkaNominal <= 0 -> pesanError = "Nominal harus lebih dari 0"
                        angkaNominal > batasSaldo -> pesanError = "Nominal tidak boleh melebihi sisa saldo (${formatRupiah(batasSaldo)})"
                        else -> onSimpan(nama.trim(), angkaNominal, kategori, fotoUri)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (sedangEdit) "Simpan Perubahan" else "Simpan")
            }

            OutlinedButton(onClick = onBatal, modifier = Modifier.fillMaxWidth()) {
                Text("Batal")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PratinjauForm() {
    MaterialTheme {
        FormScreen(sisaSaldo = 1_915_000, onSimpan = { _, _, _, _ -> }, onBatal = {})
    }
}
