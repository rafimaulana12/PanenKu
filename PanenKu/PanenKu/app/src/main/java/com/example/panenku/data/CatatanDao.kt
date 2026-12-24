package com.example.panenku.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface CatatanDao {
    @Query("SELECT * FROM catatan WHERE (:kategori = 'SEMUA' OR kategori = :kategori) ORDER BY tanggal DESC, id DESC")
    fun semua(kategori: String): LiveData<List<Catatan>>

    @Insert
    suspend fun tambah(c: Catatan)

    @Insert
    suspend fun tambahBanyak(daftar: List<Catatan>)

    @Delete
    suspend fun hapus(c: Catatan)

    @Query("DELETE FROM catatan")
    suspend fun hapusSemua()

    @Query("SELECT COALESCE(SUM(nominal), 0) FROM catatan WHERE jenis = :jenis")
    fun total(jenis: String): LiveData<Long>

    @Query("SELECT jenis, SUM(nominal) AS total FROM catatan WHERE tanggal >= :sejak GROUP BY jenis")
    suspend fun totalSejak(sejak: Long): List<JenisTotal>

    @Query("SELECT COUNT(*) FROM catatan WHERE tanggal >= :sejak")
    suspend fun jumlahSejak(sejak: Long): Int
}
