package com.example.percobaan_kelompok.layar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.percobaan_kelompok.model.Transaksi
import com.example.percobaan_kelompok.model.contohTransaksi
import com.example.percobaan_kelompok.model.daftarKategori
import com.example.percobaan_kelompok.model.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RingkasanScreen(
    sisaSaldo: Int,
    daftarTransaksi: List<Transaksi>,
    onKeluar: () -> Unit,
    bottomBar: @Composable () -> Unit = {}
) {
    val totalPengeluaran = daftarTransaksi.sumOf { it.nominal }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ringkasan") },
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
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Total pengeluaran")
                    Text(
                        text = formatRupiah(totalPengeluaran),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${daftarTransaksi.size} transaksi · Sisa saldo ${formatRupiah(sisaSaldo)}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            for (kategori in daftarKategori) {
                val jumlahKategori = daftarTransaksi
                    .filter { it.kategori == kategori }
                    .sumOf { it.nominal }
                val bagian = if (totalPengeluaran == 0) 0f else jumlahKategori.toFloat() / totalPengeluaran

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(kategori, fontWeight = FontWeight.SemiBold)
                        Text("${formatRupiah(jumlahKategori)} (${(bagian * 100).toInt()}%)")
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { bagian },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PratinjauRingkasan() {
    MaterialTheme {
        RingkasanScreen(
            sisaSaldo = 1_915_000,
            daftarTransaksi = contohTransaksi,
            onKeluar = {},
            bottomBar = {
                _root_ide_package_.com.example.percobaan_kelompok.navigasi.BarBawah(
                    ruteAktif = _root_ide_package_.com.example.percobaan_kelompok.navigasi.Rute.RINGKASAN,
                    onPilih = {})
            }
        )
    }
}
