package com.example.percobaan_kelompok.navigasi

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.percobaan_kelompok.model.SALDO_AWAL
import com.example.percobaan_kelompok.model.Transaksi
import com.example.percobaan_kelompok.model.contohTransaksi
import com.example.percobaan_kelompok.model.tanggalHariIni
import com.example.percobaan_kelompok.util.SesiLogin

// Akun dummy langsung di kode (belum memakai server/database)
private const val USERNAME_DUMMY = "admin"
private const val PASSWORD_DUMMY = "123456"

// Fungsi validasi login: bernilai true hanya jika username & password sama persis dengan akun dummy.
fun bolehMasuk(username: String, password: String): Boolean =
    username == USERNAME_DUMMY && password == PASSWORD_DUMMY

// Daftar nama rute layar di NavHost agar tidak salah ketik saat memanggil navigate()
object Rute {
    const val LOGIN = "login"       // Rute halaman Login
    const val BERANDA = "beranda"   // Rute halaman Beranda
    const val RINGKASAN = "ringkasan" // Rute halaman Ringkasan
    const val FORM = "form?id={id}" // id = -1 untuk Tambah, id >= 0 untuk Edit
}

// Data item untuk Bar Bawah (NavigationBar)
data class Tab(val rute: String, val label: String, val ikon: ImageVector)

val daftarTab = listOf(
    Tab(Rute.BERANDA, "Beranda", Icons.Filled.Home),
    Tab(Rute.RINGKASAN, "Ringkasan", Icons.Filled.Info)
)

@Composable
fun BarBawah(ruteAktif: String?, onPilih: (String) -> Unit) {
    NavigationBar {
        for (tab in daftarTab) {
            NavigationBarItem(
                selected = ruteAktif == tab.rute,
                onClick = { onPilih(tab.rute) },
                icon = { Icon(tab.ikon, contentDescription = null) },
                label = { Text(tab.label) }
            )
        }
    }
}

@Composable
fun PocketLogApp(sesi: SesiLogin) {
    val navController = rememberNavController()
    val entryAktif by navController.currentBackStackEntryAsState()
    val ruteAktif = entryAktif?.destination?.route

    // Menentukan layar pertama (startDestination) saat aplikasi dibuka.
    // Jika SharedPreferences mencatat sudah_login = true, langsung masuk Beranda (tidak lewat Login).
    val awal = remember {
        if (sesi.sudahLogin()) Rute.BERANDA else Rute.LOGIN
    }

    // rememberSaveable agar saldo tetap tersimpan saat layar diputar
    var saldoMasuk by rememberSaveable { mutableIntStateOf(SALDO_AWAL) }

    // Daftar transaksi bersama yang dibaca dan diubah oleh semua layar
    val daftarTransaksi = remember {
        mutableStateListOf<Transaksi>().apply { addAll(contohTransaksi) }
    }
    val sisaSaldo = saldoMasuk - daftarTransaksi.sumOf { it.nominal }

    // Komponen Bar Bawah untuk tab utama (Beranda & Ringkasan)
    val barBawah: @Composable () -> Unit = {
        BarBawah(
            ruteAktif = ruteAktif,
            onPilih = { rute ->
                navController.navigate(rute) {
                    popUpTo(Rute.BERANDA) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        )
    }

    // Aksi keluar: hapus sesi di SharedPreferences lalu buang layar Beranda dari tumpukan (back stack).
    // popUpTo(Rute.BERANDA) { inclusive = true } memastikan tombol Back HP dari Login langsung keluar aplikasi.
    val aksiKeluar = {
        sesi.keluar()
        navController.navigate(Rute.LOGIN) {
            popUpTo(Rute.BERANDA) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = awal) {

        // 1. Layar Login (memeriksa akun dummy USERNAME_DUMMY & PASSWORD_DUMMY)
        composable(Rute.LOGIN) {
            // State lokal pesan error (cukup pakai remember biasa, tidak perlu SharedPreferences).
            var pesanError by remember { mutableStateOf<String?>(null) }

            _root_ide_package_.com.example.percobaan_kelompok.layar.LoginScreen(
                pesanError = pesanError,
                onMasuk = { username, password ->
                    val userBersih = username.trim() // Membuang spasi berlebih di awal/akhir username
                    if (bolehMasuk(userBersih, password)) {
                        pesanError = null
                        sesi.simpanLogin(userBersih) // Simpan sesi login ke SharedPreferences
                        // Pindah ke Beranda sambil membuang Login dari tumpukan agar Back tidak kembali ke Login.
                        navController.navigate(Rute.BERANDA) {
                            popUpTo(Rute.LOGIN) { inclusive = true }
                        }
                    } else {
                        pesanError = "Username atau password salah"
                    }
                }
            )
        }

        // 2. Layar Beranda (tab utama)
        composable(Rute.BERANDA) {
            _root_ide_package_.com.example.percobaan_kelompok.layar.BerandaScreen(
                username = sesi.username(),
                sisaSaldo = sisaSaldo,
                daftarTransaksi = daftarTransaksi,
                onTambah = { navController.navigate("form") },
                onEdit = { id -> navController.navigate("form?id=$id") },
                onHapus = { id -> daftarTransaksi.removeAll { it.id == id } },
                onTambahSaldo = { jumlah -> if (jumlah > 0) saldoMasuk += jumlah },
                onKeluar = aksiKeluar,
                bottomBar = barBawah
            )
        }

        // 3. Layar Ringkasan (tab utama, menampilkan total pengeluaran & progres per kategori)
        composable(Rute.RINGKASAN) {
            _root_ide_package_.com.example.percobaan_kelompok.layar.RingkasanScreen(
                sisaSaldo = sisaSaldo,
                daftarTransaksi = daftarTransaksi,
                onKeluar = aksiKeluar, // Kirim fungsi aksiKeluar ke tombol "Keluar" di TopAppBar Ringkasan
                bottomBar = barBawah   // Kirim komponen BarBawah agar tab Beranda <-> Ringkasan tetap tampil
            )
        }

        // 4. Layar Form Tambah / Edit Transaksi
        composable(
            route = Rute.FORM,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: -1
            val dataLama = if (id >= 0) daftarTransaksi.find { it.id == id } else null

            _root_ide_package_.com.example.percobaan_kelompok.layar.FormScreen(
                transaksiAwal = dataLama,
                sisaSaldo = sisaSaldo,
                onSimpan = { nama, nominal, kategori, fotoUri ->
                    if (dataLama == null) {
                        val idBaru = (daftarTransaksi.maxOfOrNull { it.id } ?: 0) + 1
                        daftarTransaksi.add(
                            Transaksi(
                                id = idBaru,
                                nama = nama,
                                nominal = nominal,
                                kategori = kategori,
                                tanggal = tanggalHariIni(),
                                fotoUri = fotoUri
                            )
                        )
                    } else {
                        val indeks = daftarTransaksi.indexOfFirst { it.id == dataLama.id }
                        if (indeks >= 0) {
                            daftarTransaksi[indeks] = dataLama.copy(
                                nama = nama,
                                nominal = nominal,
                                kategori = kategori,
                                fotoUri = fotoUri
                            )
                        }
                    }
                    navController.popBackStack()
                },
                onBatal = { navController.popBackStack() }
            )
        }
    }
}
