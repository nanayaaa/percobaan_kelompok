package com.example.percobaan_kelompok.util

import android.content.Context

// Pembungkus SharedPreferences untuk menyimpan sesi login di HP.
// Walaupun aplikasi ditutup dan dibuka lagi, status login tetap tersimpan sampai user Keluar.
class SesiLogin(context: Context) {

    private val prefs =
        context.getSharedPreferences(NAMA_FILE, Context.MODE_PRIVATE)

    // Menyimpan status login dan username saat tombol Masuk ditekan (password tidak disimpan)
    fun simpanLogin(username: String) {
        prefs.edit()
            .putBoolean(KUNCI_LOGIN, true)
            .putString(KUNCI_USER, username)
            .apply()
    }

    fun sudahLogin(): Boolean = prefs.getBoolean(KUNCI_LOGIN, false)

    fun username(): String = prefs.getString(KUNCI_USER, "") ?: ""

    // Menghapus kunci sesi saat user menekan tombol Keluar
    fun keluar() {
        prefs.edit()
            .remove(KUNCI_LOGIN)
            .remove(KUNCI_USER)
            .apply()
    }

    companion object {
        const val NAMA_FILE = "sesi_pocketlog"
        const val KUNCI_LOGIN = "sudah_login"
        const val KUNCI_USER = "username"
    }
}
