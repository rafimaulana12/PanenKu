package com.example.panenku.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.panenku.data.CatatanRepository

class PengingatWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val n = CatatanRepository.from(applicationContext).jumlahSejak(Waktu.hariIniUtc())
        val isi = if (n == 0)
            "Cek jadwal pemupukan kebun dan pemberian pakan ternak. Belum ada catatan hari ini, yuk catat biayanya."
        else
            "Jadwal pemupukan/pakan hari ini jangan terlewat. Sudah $n catatan masuk hari ini."
        Notifier.tampil(applicationContext, 1, "Pengingat PanenKu", isi)
        return Result.success()
    }
}
