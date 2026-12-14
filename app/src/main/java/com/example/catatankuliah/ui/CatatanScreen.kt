package com.example.catatankuliah.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatankuliah.data.Catatan
import com.example.catatankuliah.ui.theme.CatatanKuliahTheme

/**
 * CatatanScreen adalah Composable tingkat layar (Screen) yang bertanggung jawab
 * untuk mengambil State dari [CatatanViewModel] dan meneruskannya ke [CatatanContent].
 */
@Composable
fun CatatanScreen(viewModel: CatatanViewModel = viewModel()) {
    // Mengumpulkan StateFlow menjadi Compose State secara lifecycle-aware
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CatatanContent(state = state, onEvent = viewModel::onEvent)
}

/**
 * CatatanContent adalah Stateless Composable yang menampilkan UI berdasarkan [state]
 * dan mengirimkan tindakan pengguna melalui callback [onEvent].
 */
@Composable
fun CatatanContent(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Judul utama layar
            Text(
                text = "Catatan Kuliah",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Deskripsi penjelas aplikasi
            Text(
                text = "Layar membaca state. Tombol hanya mengirim event ke ViewModel.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Input text untuk Judul Catatan
            OutlinedTextField(
                value = state.judulInput,
                onValueChange = { onEvent(CatatanEvent.JudulBerubah(it)) },
                label = { Text("Judul") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Input text untuk Isi Catatan
            OutlinedTextField(
                value = state.isiInput,
                onValueChange = { onEvent(CatatanEvent.IsiBerubah(it)) },
                label = { Text("Isi catatan") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            // Tombol Simpan Catatan
            Button(
                onClick = { onEvent(CatatanEvent.Simpan) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan")
            }

            // Menampilkan pesan status atau error jika ada
            state.pesan?.let { pesan ->
                val gagal = pesan.contains("kosong", ignoreCase = true)
                Text(
                    text = pesan,
                    color = if (gagal) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    fontWeight = FontWeight.Medium
                )
            }

            // Komponen daftar catatan
            DaftarCatatan(state = state, onEvent = onEvent)
        }
    }
}

/**
 * Composable privat untuk menampilkan daftar catatan, indikator loading, atau pesan kosong.
 */
@Composable
private fun DaftarCatatan(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    when {
        // Jika sedang memuat data awal
        state.sedangMemuat -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
        }

        // Jika daftar catatan kosong
        state.daftar.isEmpty() -> {
            Text(
                text = "Belum ada catatan.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Jika data catatan tersedia
        else -> state.daftar.forEach { catatan ->
            CatatanItemCard(catatan = catatan, onHapus = { onEvent(CatatanEvent.Hapus(catatan.id)) })
        }
    }
}

/**
 * Composable privat untuk merender kartu item catatan secara terpisah.
 */
@Composable
fun CatatanItemCard(
    catatan: Catatan,
    onHapus: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(catatan.judul, fontWeight = FontWeight.SemiBold)
                if (catatan.isi.isNotBlank()) {
                    Text(catatan.isi)
                }
            }
            TextButton(onClick = onHapus) {
                Text("Hapus")
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

/**
 * Preview: Normal State dengan daftar catatan terisi.
 */
@Preview(showBackground = true, name = "Normal State Preview")
@Composable
private fun CatatanContentPreview() {
    CatatanKuliahTheme {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = false,
                daftar = listOf(
                    Catatan(id = 1, judul = "Pemrograman Mobile", isi = "Materi Jetpack Compose & State Management"),
                    Catatan(id = 2, judul = "Basis Data", isi = "Normalisasi dan Relasi Tabel")
                )
            ),
            onEvent = {}
        )
    }
}

/**
 * Preview: Loading State saat memuat data awal.
 */
@Preview(showBackground = true, name = "Loading State Preview")
@Composable
private fun CatatanLoadingPreview() {
    CatatanKuliahTheme {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = true,
                daftar = emptyList()
            ),
            onEvent = {}
        )
    }
}

/**
 * Preview: Error State dengan pesan error validasi.
 */
@Preview(showBackground = true, name = "Error State Preview")
@Composable
private fun CatatanErrorPreview() {
    CatatanKuliahTheme {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = false,
                daftar = emptyList(),
                pesan = "Judul tidak boleh kosong"
            ),
            onEvent = {}
        )
    }
}

/**
 * Preview: Empty State ketika belum ada catatan tersimpan.
 */
@Preview(showBackground = true, name = "Empty State Preview")
@Composable
private fun CatatanEmptyPreview() {
    CatatanKuliahTheme {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = false,
                daftar = emptyList()
            ),
            onEvent = {}
        )
    }
}

/**
 * Preview: Form Filled Preview dengan teks judul & isi terisi pada input fields.
 */
@Preview(showBackground = true, name = "Form Filled Preview")
@Composable
private fun CatatanFormFilledPreview() {
    CatatanKuliahTheme {
        CatatanContent(
            state = CatatanUiState(
                judulInput = "Algoritma & Struktur Data",
                isiInput = "Review Binary Search Tree dan Graph Traversal",
                sedangMemuat = false,
                daftar = emptyList()
            ),
            onEvent = {}
        )
    }
}

/**
 * Preview: Dark Theme Preview untuk mode gelap.
 */
@Preview(showBackground = true, name = "Dark Theme Preview")
@Composable
private fun CatatanDarkThemePreview() {
    CatatanKuliahTheme(darkTheme = true) {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = false,
                daftar = listOf(
                    Catatan(id = 1, judul = "Sistem Operasi", isi = "Process Scheduling & Deadlock Prevention")
                )
            ),
            onEvent = {}
        )
    }
}

/**
 * Preview: Kartu Item Catatan Tunggal.
 */
@Preview(showBackground = true, name = "Single Catatan Item Preview")
@Composable
private fun CatatanItemCardPreview() {
    CatatanKuliahTheme {
        CatatanItemCard(
            catatan = Catatan(id = 1, judul = "Jaringan Komputer", isi = "TCP/IP Protocol Suite & Subnetting"),
            onHapus = {}
        )
    }
}
