package com.example.catatankuliah.ui

import com.example.catatankuliah.data.Catatan

/**
 * Data class yang menyimpan seluruh keadaan (State) UI untuk layar catatan pada waktu tertentu.
 * Menjadi representasi tunggal (Single Source of Truth) bagi komponen Composable untuk dirender.
 *
 * @property daftar Daftar objek [Catatan] yang saat ini tersimpan.
 * @property judulInput Nilai teks saat ini pada input field Judul.
 * @property isiInput Nilai teks saat ini pada input field Isi catatan.
 * @property sedangMemuat Status apakah aplikasi sedang dalam proses memuat data awal.
 * @property pesan Pesan status atau umpan balik (feedback/error) bagi pengguna.
 */
data class CatatanUiState(
    val daftar: List<Catatan> = emptyList(),
    val judulInput: String = "",
    val isiInput: String = "",
    val sedangMemuat: Boolean = true,
    val pesan: String? = null
)
