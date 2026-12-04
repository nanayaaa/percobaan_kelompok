package com.example.percobaan_kelompok.tampilan

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.percobaan_kelompok.model.Transaksi
import com.example.percobaan_kelompok.model.contohTransaksi
import com.example.percobaan_kelompok.model.formatRupiah

// Membagikan ringkasan satu transaksi ke aplikasi lain (WhatsApp, catatan, email, dll.)
fun bagikanTransaksi(context: Context, transaksi: Transaksi) {
    val intent = Intent(Intent.ACTION_SEND)
    intent.type = "text/plain"
    intent.putExtra(
        Intent.EXTRA_TEXT,
        "Pengeluaran ${transaksi.nama} (${transaksi.kategori}, ${transaksi.tanggal}): ${formatRupiah(transaksi.nominal)}"
    )
    context.startActivity(Intent.createChooser(intent, "Bagikan lewat"))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    username: String,
    sisaSaldo: Int,
    daftarTransaksi: List<Transaksi>,
    onTambah: () -> Unit,
    onEdit: (Int) -> Unit,
    onHapus: (Int) -> Unit,
    onBagikan: (Transaksi) -> Unit,
    onTambahSaldo: (Int) -> Unit,
    onKeluar: () -> Unit,
    bottomBar: @Composable () -> Unit = {}
) {
    var tampilDialogSaldo by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("PocketLog", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Halo, $username",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onKeluar) {
                        Text("Keluar", color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Kartu Sisa Saldo + tombol "+ Saldo"
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Sisa saldo")
                        Text(
                            text = formatRupiah(sisaSaldo),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(onClick = { tampilDialogSaldo = true }) {
                        Text("+ Saldo")
                    }
                }
            }

            Button(onClick = onTambah, modifier = Modifier.fillMaxWidth()) {
                Text("+ Pengeluaran")
            }

            Text(
                text = "Transaksi terbaru",
                fontWeight = FontWeight.SemiBold
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(daftarTransaksi.reversed(), key = { it.id }) { transaksi ->
                    KartuTransaksi(
                        transaksi = transaksi,
                        onBagikan = { onBagikan(transaksi) },
                        onEdit = { onEdit(transaksi.id) },
                        onHapus = { onHapus(transaksi.id) }
                    )
                }
            }
        }
    }

    if (tampilDialogSaldo) {
        DialogTambahSaldo(
            onBatal = { tampilDialogSaldo = false },
            onSimpan = { jumlah ->
                onTambahSaldo(jumlah)
                tampilDialogSaldo = false
            }
        )
    }
}

@Composable
private fun KartuTransaksi(
    transaksi: Transaksi,
    onBagikan: () -> Unit,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(
                start = 14.dp,
                end = 14.dp,
                top = 14.dp,
                bottom = 4.dp
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Foto bukti ukuran besar di samping kiri nama, kategori, dan tanggal
                if (!transaksi.fotoUri.isNullOrBlank()) {
                    AsyncImage(
                        model = transaksi.fotoUri,
                        contentDescription = "Foto bukti ${transaksi.nama}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(80.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Tanpa\nFoto",
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Nama pengeluaran, kategori, dan tanggal input di bawahnya
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = transaksi.nama,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Kategori: ${transaksi.kategori}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Tanggal: ${transaksi.tanggal}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = formatRupiah(transaksi.nominal),
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onBagikan) { Text("Bagikan") }
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onHapus) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun DialogTambahSaldo(onBatal: () -> Unit, onSimpan: (Int) -> Unit) {
    var inputSaldo by rememberSaveable { mutableStateOf("") }
    var pesanError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text("Tambah Saldo") },
        text = {
            OutlinedTextField(
                value = inputSaldo,
                onValueChange = {
                    if (it.all { c -> c.isDigit() } && it.length <= 9) {
                        inputSaldo = it
                        pesanError = null
                    }
                },
                label = { Text("Jumlah (Rp)") },
                singleLine = true,
                isError = pesanError != null,
                supportingText = { pesanError?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val jumlah = inputSaldo.toIntOrNull()
                if (jumlah == null || jumlah <= 0) {
                    pesanError = "Masukkan angka lebih dari 0"
                } else {
                    onSimpan(jumlah)
                }
            }) {
                Text("Tambah")
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal) { Text("Batal") }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun PratinjauBeranda() {
    MaterialTheme {
        BerandaScreen(
            username = "admin",
            sisaSaldo = 1_915_000,
            daftarTransaksi = contohTransaksi,
            onTambah = {},
            onEdit = {},
            onHapus = {},
            onBagikan = {},
            onTambahSaldo = {},
            onKeluar = {},
            bottomBar = { BarBawah(ruteAktif = Rute.BERANDA, onPilih = {}) }
        )
    }
}
