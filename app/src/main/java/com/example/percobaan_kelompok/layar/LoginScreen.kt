package com.example.percobaan_kelompok.layar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class) // Diperlukan karena TopAppBar Material 3 bertanda eksperimental
@Composable
fun LoginScreen(
    pesanError: String?,                                  // Pesan error dari PocketLog.kt (null jika tidak ada error)
    onMasuk: (username: String, password: String) -> Unit // Lambda aksi: mengirim input ke pemanggil (bukan navController)
) {
    // rememberSaveable menjaga teks username tetap ada saat layar HP diputar.
    var username by rememberSaveable { mutableStateOf("") }
    // remember biasa: password tidak perlu disimpan lama-lama jika layar dibuat ulang.
    var password by remember { mutableStateOf("") }

    // Scaffold menyediakan kerangka standar layar (topBar di atas, area konten di tengah).
    Scaffold(
        topBar = {
            // Bar judul bagian atas layar.
            TopAppBar(
                title = {
                    Text(
                        text = "PocketLog",
                        fontWeight = FontWeight.Bold,
                    )
                }
            )
        }
    ) { innerPadding ->
        // Column menyusun komponen secara vertikal dari atas ke bawah.
        Column(
            modifier = Modifier
                .fillMaxSize()         // Mengisi seluruh tinggi & lebar layar
                .padding(innerPadding) // Wajib agar konten tidak tertutup TopAppBar
                .padding(20.dp),       // Jarak tepi 20 dp di semua sisi
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "Masuk ke Akun",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp)) // Jarak kosong vertikal 6 dp
            Text(
                text = "Silakan masuk untuk melihat catatan pengeluaran.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Kolom ketik Username.
            OutlinedTextField(
                value = username,                  // Nilai teks yang sedang tampil
                onValueChange = { username = it }, // Memperbarui state setiap user mengetik
                label = { Text("Username") },
                singleLine = true,                 // Membatasi input hanya 1 baris
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Kolom ketik Password.
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                // Menyembunyikan karakter ketikan menjadi titik-titik agar aman.
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            // Menampilkan teks merah hanya jika pesanError tidak null (misal username/password salah).
            if (pesanError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = pesanError,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Tombol Masuk: memanggil lambda onMasuk sambil mengirim username & password.
            // LoginScreen tidak tahu soal SharedPreferences maupun NavController agar mudah di-Preview.
            Button(
                onClick = { onMasuk(username, password) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Masuk")
            }
        }
    }
}

// @Preview agar tampilan LoginScreen bisa langsung dilihat di Android Studio tanpa emulator.
@Preview(showBackground = true)
@Composable
fun PratinjauLogin() {
    MaterialTheme {
        LoginScreen(pesanError = null, onMasuk = { _, _ -> })
    }
}
