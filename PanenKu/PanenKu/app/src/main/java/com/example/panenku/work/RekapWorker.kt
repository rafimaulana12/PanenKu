package com.example.panenku.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.panenku.data.CatatanRepository
import com.example.panenku.data.Jenis

class RekapWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val sejak = Waktu.hariIniUtc() - 6 * Waktu.HARI   // 7 hari terakhir
        val data = CatatanRepository.from(applicationContext).rekapSejak(sejak)
        val biaya = data.firstOrNull { it.jenis == Jenis.BIAYA }?.total ?: 0L
        val jual = data.firstOrNull { it.jenis == Jenis.PENJUALAN }?.total ?: 0L
        val selisih = jual - biaya
        val status = if (selisih >= 0) "Untung" else "Rugi"
        Notifier.tampil(
            applicationContext, 2, "Rekap Mingguan PanenKu",
            "Biaya ${Format.rupiah(biaya)}, penjualan ${Format.rupiah(jual)}. $status ${Format.rupiah(kotlin.math.abs(selisih))}."
        )
        return Result.success()
    }
}
