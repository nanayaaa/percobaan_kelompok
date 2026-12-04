package com.example.percobaan_kelompok.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Pilihan kategori yang tersedia di form dan ringkasan
val daftarKategori = listOf("Makan", "Transport", "Kuliah", "Lainnya")

// Mengambil tanggal hari ini dalam format ringkas, contoh: "04 Des 2026"
fun tanggalHariIni(): String {
    val format = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
    return format.format(Date())
}

// Data satu catatan transaksi pengeluaran
data class Transaksi(
    val id: Int,                    // ID unik untuk membedakan tiap transaksi
    val nama: String,               // Nama pengeluaran, misalnya "Makan siang"
    val nominal: Int,               // Jumlah uang dalam rupiah, misalnya 15000
    val kategori: String,           // Salah satu dari daftarKategori
    val tanggal: String = tanggalHariIni(), // Tanggal input pengeluaran
    val fotoUri: String? = null     // Alamat foto bukti (URI galeri atau URL internet), boleh null
)

// Saldo awal sebelum dikurangi daftar transaksi (2.000.000 - 85.000 = 1.915.000)
const val SALDO_AWAL = 2_000_000

// Data awal contoh transaksi saat aplikasi pertama kali dijalankan
val contohTransaksi = listOf(
    Transaksi(1, "Makan siang", 15_000, "Makan", "01 Des 2026"),
    Transaksi(2, "Ojek ke kampus", 12_000, "Transport", "02 Des 2026"),
    Transaksi(3, "Fotokopi modul", 8_000, "Kuliah", "03 Des 2026"),
    Transaksi(4, "Kuota Internet", 50_000, "Lainnya", "04 Des 2026")
)

// Helper sederhana untuk mengubah angka menjadi format Rupiah, contoh: 15000 -> "Rp15.000"
fun formatRupiah(angka: Int): String {
    val negatif = angka < 0
    val teksAngka = kotlin.math.abs(angka)
        .toString()
        .reversed()
        .chunked(3)
        .joinToString(".")
        .reversed()
    return if (negatif) "-Rp$teksAngka" else "Rp$teksAngka"
}
