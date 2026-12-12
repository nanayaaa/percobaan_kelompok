package com.example.percobaan_kelompok

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.percobaan_kelompok.navigasi.PocketLogApp
import com.example.percobaan_kelompok.ui.theme.Percobaan_KelompokTheme
import com.example.percobaan_kelompok.util.SesiLogin

// Satu-satunya Activity di proyek Compose ini ("Satu Activity, Banyak Layar").
class MainActivity : ComponentActivity() {

    // onCreate() dipanggil pertama kali oleh Android saat Activity dibuat.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mengaktifkan tampilan penuh hingga area status bar & navigation bar.
        enableEdgeToEdge()

        // Membuat objek SharedPreferences cukup sekali di Activity, lalu dikirim ke PocketLogApp.
        val sesi = SesiLogin(this)

        // setContent menentukan UI Jetpack Compose yang ditampilkan di layar.
        setContent {
            // Membungkus aplikasi dengan tema warna & tipografi proyek.
            Percobaan_KelompokTheme {
                // Memanggil composable utama yang mengatur seluruh navigasi layar.
                PocketLogApp(sesi)
            }
        }
    }
}
