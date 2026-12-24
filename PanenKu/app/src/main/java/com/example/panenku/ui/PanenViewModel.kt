package com.example.panenku.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.panenku.data.Catatan
import com.example.panenku.data.CatatanRepository
import com.example.panenku.data.Jenis
import com.example.panenku.data.Kategori
import com.example.panenku.work.PengingatWorker
import com.example.panenku.work.Waktu
import kotlinx.coroutines.launch

class PanenViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = CatatanRepository.from(app)

    // ---- Daftar & filter ----
    private val filter = MutableLiveData(Kategori.SEMUA)
    val daftar: LiveData<List<Catatan>> = filter.switchMap { repo.daftar(it) }

    fun setFilter(kategori: String) {
        if (filter.value != kategori) filter.value = kategori
    }

    // ---- Rekap ----
    val totalBiaya: LiveData<Long> = repo.totalBiaya()
    val totalPenjualan: LiveData<Long> = repo.totalPenjualan()

    val selisih: LiveData<Long> = MediatorLiveData<Long>().apply {
        fun hitung() {
            value = (totalPenjualan.value ?: 0L) - (totalBiaya.value ?: 0L)
        }
        addSource(totalBiaya) { hitung() }
        addSource(totalPenjualan) { hitung() }
    }

    // ---- Form tambah ----
    private val _tanggal = MutableLiveData(Waktu.hariIniUtc())
    val tanggal: LiveData<Long> = _tanggal
    fun setTanggal(ms: Long) { _tanggal.value = ms }

    private val _tersimpan = MutableLiveData(false)
    val tersimpan: LiveData<Boolean> = _tersimpan
    fun tersimpanDibaca() { _tersimpan.value = false }

    // ---- Pesan (toast) ----
    private val _pesan = MutableLiveData<String?>(null)
    val pesan: LiveData<String?> = _pesan
    fun pesanDibaca() { _pesan.value = null }

    fun simpan(
        jenis: String, kategori: String,
        nama: String, jumlahTeks: String, satuan: String, nominalTeks: String
    ) {
        val namaBersih = nama.trim()
        val jumlah = jumlahTeks.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
        val nominal = nominalTeks.filter { it.isDigit() }.toLongOrNull() ?: 0L

        when {
            namaBersih.isEmpty() -> { _pesan.value = "Nama wajib diisi"; return }
            jenis == Jenis.PANEN && jumlah <= 0 -> { _pesan.value = "Jumlah panen wajib diisi"; return }
            jenis != Jenis.PANEN && nominal <= 0 -> { _pesan.value = "Nominal wajib diisi"; return }
        }

        viewModelScope.launch {
            repo.tambah(
                Catatan(
                    jenis = jenis,
                    kategori = kategori,
                    nama = namaBersih,
                    jumlah = jumlah,
                    satuan = satuan.trim(),
                    nominal = if (jenis == Jenis.PANEN) 0L else nominal,
                    tanggal = _tanggal.value ?: Waktu.hariIniUtc()
                )
            )
            _tanggal.value = Waktu.hariIniUtc()
            _tersimpan.value = true
        }
    }

    fun hapus(c: Catatan) {
        viewModelScope.launch {
            repo.hapus(c)
            _pesan.value = "Catatan dihapus"
        }
    }



    fun hapusSemua() {
        viewModelScope.launch {
            repo.hapusSemua()
            _pesan.value = "Semua catatan dihapus"
        }
    }

    // ---- Tes notifikasi ----
    fun tesPengingat() {
        WorkManager.getInstance(getApplication())
            .enqueue(OneTimeWorkRequestBuilder<PengingatWorker>().build())
    }
}
