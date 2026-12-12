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
    sisaSaldo: Int,                        // Sisa saldo hasil perhitungan di PocketLog.kt
    daftarTransaksi: List<Transaksi>,      // Semua transaksi yang ingin dihitung
    onKeluar: () -> Unit,                  // Lambda aksi saat tombol "Keluar" di TopAppBar ditekan
    bottomBar: @Composable () -> Unit = {} // Slot Bar Bawah (NavigationBar) yang dikirim dari PocketLog.kt
) {
    // Menjumlahkan seluruh field 'nominal' dari semua item di daftarTransaksi.
    val totalPengeluaran = daftarTransaksi.sumOf { it.nominal }

    // Scaffold dengan TopAppBar di atas dan bottomBar (Bar Bawah) di bawah.
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ringkasan") },
                actions = {
                    // Tombol aksi di sisi kanan TopAppBar untuk logout.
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
                .padding(innerPadding)     // Mencegah konten tertutup TopAppBar dan BarBawah
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp) // Jarak antar blok otomatis 12 dp
        ) {
            // Kartu ringkasan utama: menampilkan Total Pengeluaran, jumlah transaksi, dan sisa saldo.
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

            // Perulangan untuk setiap kategori ("Makan", "Transport", "Kuliah", "Lainnya").
            for (kategori in daftarKategori) {
                // Menyaring transaksi yang kategorinya cocok, lalu menjumlahkan nominalnya.
                val jumlahKategori = daftarTransaksi
                    .filter { it.kategori == kategori }
                    .sumOf { it.nominal }

                // Menghitung rasio (0.0 sampai 1.0) untuk batang progres.
                // Jika totalPengeluaran == 0, hindari pembagian dengan nol agar tidak crash.
                val bagian = if (totalPengeluaran == 0) 0f else jumlahKategori.toFloat() / totalPengeluaran

                Column {
                    // Row menyusun teks nama kategori di kiri dan nominal + persen di kanan.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(kategori, fontWeight = FontWeight.SemiBold)
                        Text("${formatRupiah(jumlahKategori)} (${(bagian * 100).toInt()}%)")
                    }
                    Spacer(Modifier.height(6.dp))
                    // Batang progres horizontal sesuai persentase pengeluaran kategori ini.
                    LinearProgressIndicator(
                        progress = { bagian },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

// @Preview untuk melihat pratinjau RingkasanScreen langsung di Android Studio.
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
                    onPilih = {}
                )
            }
        )
    }
}
