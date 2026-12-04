package com.example.percobaan_kelompok

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.percobaan_kelompok.tampilan.PocketLogApp
import com.example.percobaan_kelompok.ui.theme.Percobaan_KelompokTheme
import com.example.percobaan_kelompok.util.SesiLogin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Membuat objek SharedPreferences sekali di Activity, lalu dikirim ke PocketLogApp
        val sesi = SesiLogin(this)

        setContent {
            Percobaan_KelompokTheme {
                PocketLogApp(sesi)
            }
        }
    }
}
