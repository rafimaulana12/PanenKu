package com.example.panenku.data

import android.content.Context

// Satu-satunya pintu data untuk ViewModel dan Worker.
class CatatanRepository(private val dao: CatatanDao) {
    fun daftar(kategori: String) = dao.semua(kategori)
    fun totalBiaya() = dao.total(Jenis.BIAYA)
    fun totalPenjualan() = dao.total(Jenis.PENJUALAN)

    suspend fun tambah(c: Catatan) = dao.tambah(c)
    suspend fun hapus(c: Catatan) = dao.hapus(c)
    suspend fun tambahBanyak(daftar: List<Catatan>) = dao.tambahBanyak(daftar)
    suspend fun hapusSemua() = dao.hapusSemua()
    suspend fun rekapSejak(sejak: Long) = dao.totalSejak(sejak)
    suspend fun jumlahSejak(sejak: Long) = dao.jumlahSejak(sejak)

    companion object {
        fun from(context: Context) = CatatanRepository(AppDatabase.get(context).dao())
    }
}
