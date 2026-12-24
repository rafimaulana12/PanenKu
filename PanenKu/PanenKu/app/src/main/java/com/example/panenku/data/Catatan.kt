package com.example.panenku.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catatan")
data class Catatan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jenis: String,      // BIAYA / PANEN / PENJUALAN
    val kategori: String,   // KEBUN / TERNAK
    val nama: String,       // misal: pupuk, pakan, cabai, ayam
    val jumlah: Double,
    val satuan: String,     // kg, ekor, karung, ...
    val nominal: Long,      // rupiah (0 untuk panen)
    val tanggal: Long       // millis, UTC tengah malam
)

data class JenisTotal(val jenis: String, val total: Long)

object Jenis {
    const val BIAYA = "BIAYA"
    const val PANEN = "PANEN"
    const val PENJUALAN = "PENJUALAN"
}

object Kategori {
    const val SEMUA = "SEMUA"
    const val KEBUN = "KEBUN"
    const val TERNAK = "TERNAK"
}
