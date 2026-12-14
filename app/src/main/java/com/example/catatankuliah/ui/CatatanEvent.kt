package com.example.catatankuliah.ui

/**
 * Sealed interface yang merepresentasikan seluruh interaksi atau tindakan (Event) pengguna pada antarmuka.
 * Mengikuti arsitektur MVI (Model-View-Intent / Unidirectional Data Flow), di mana UI
 * mengirimkan event ke ViewModel alih-alih mengubah state secara langsung.
 */
sealed interface CatatanEvent {
    /**
     * Event ketika teks pada input Judul berubah.
     */
    data class JudulBerubah(val nilai: String) : CatatanEvent

    /**
     * Event ketika teks pada input Isi catatan berubah.
     */
    data class IsiBerubah(val nilai: String) : CatatanEvent

    /**
     * Event ketika tombol Simpan ditekan untuk merekam catatan baru.
     */
    data object Simpan : CatatanEvent

    /**
     * Event ketika tombol Hapus ditekan pada salah satu item catatan.
     */
    data class Hapus(val id: Int) : CatatanEvent
}
