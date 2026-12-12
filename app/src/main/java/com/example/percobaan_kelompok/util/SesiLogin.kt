package com.example.percobaan_kelompok.util

import android.content.Context

// Class pembungkus SharedPreferences untuk menyimpan status login secara lokal di HP.
// Menerima Context karena getSharedPreferences() hanya bisa dipanggil lewat Context.
class SesiLogin(context: Context) {

    // Membuka/membuat file XML bernama "sesi_pocketlog.xml" di folder data internal aplikasi.
    // Context.MODE_PRIVATE = hanya aplikasi PocketLog ini saja yang boleh membaca file tersebut.
    private val prefs =
        context.getSharedPreferences(NAMA_FILE, Context.MODE_PRIVATE)

    // Menyimpan sesi saat user berhasil login.
    // Password TIDAK disimpan demi keamanan (di SharedPreferences data tersimpan sebagai teks biasa).
    fun simpanLogin(username: String) {
        prefs.edit()                           // Membuka Editor (lembar perubahan)
            .putBoolean(KUNCI_LOGIN, true)     // Menulis status sudah_login = true (Boolean)
            .putString(KUNCI_USER, username)   // Menulis nama user (String)
            .apply()                           // Menyimpan ke memori langsung & menulis ke file di background
                                               // (dipilih daripada commit() agar tidak membuat UI macet)
    }

    // Mengecek apakah user sudah login.
    // Jika kunci belum pernah dibuat (baru buka pertama kali), kembalikan nilai default: false.
    fun sudahLogin(): Boolean = prefs.getBoolean(KUNCI_LOGIN, false)

    // Mengambil username yang tersimpan untuk ditampilkan di Beranda ("Halo, admin").
    // Jika kosong/null, kembalikan string kosong "".
    fun username(): String = prefs.getString(KUNCI_USER, "") ?: ""

    // Menghapus data sesi saat user menekan tombol "Keluar".
    // Pakai remove() agar hanya menghapus kunci login & username (tidak mengganggu kunci lain).
    fun keluar() {
        prefs.edit()
            .remove(KUNCI_LOGIN)               // Hapus kunci "sudah_login"
            .remove(KUNCI_USER)                // Hapus kunci "username"
            .apply()                           // Terapkan perubahan ke file
    }

    // companion object = tempat menyimpan konstanta milik class agar nama kunci ditulis sekali
    // dan tidak salah ketik huruf besar/kecil di tempat lain.
    companion object {
        const val NAMA_FILE = "sesi_pocketlog"
        const val KUNCI_LOGIN = "sudah_login"
        const val KUNCI_USER = "username"
    }
}
