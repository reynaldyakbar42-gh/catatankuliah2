package com.example.catatankuliah.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Data class yang merepresentasikan entitas sebuah Catatan Kuliah.
 *
 * @property id Nomor identifikasi unik untuk setiap catatan.
 * @property judul Judul atau topik dari catatan kuliah.
 * @property isi Rincian atau isi lengkap dari catatan kuliah.
 * @property dibuatPada Waktu pembuatan catatan dalam milidetik.
 */
@Entity(tableName = "catatan")
data class Catatan(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val judul: String,
    val isi: String,
    @ColumnInfo(name = "dibuat_pada")
    val dibuatPada: Long = System.currentTimeMillis()
)
