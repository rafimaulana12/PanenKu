package com.example.panenku.work

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.panenku.MainActivity
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object Waktu {
    const val HARI = 24L * 60 * 60 * 1000

    // Tengah malam UTC hari ini (sama dengan nilai yang dipakai DatePicker)
    fun hariIniUtc(): Long = MaterialDatePicker.todayInUtcMilliseconds()

    // Selisih waktu dari sekarang ke jam tertentu berikutnya (waktu lokal)
    fun tundaKeJam(jam: Int): Long {
        val now = Calendar.getInstance()
        val target = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, jam); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis - now.timeInMillis
    }
}

object Format {
    private val id = Locale("id", "ID")
    fun rupiah(n: Long): String = "Rp " + NumberFormat.getInstance(id).format(n)
    fun tanggal(ms: Long): String =
        SimpleDateFormat("d MMM yyyy", id).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(ms))
}

object Notifier {
    const val CHANNEL = "panenku"

    fun buatChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel(CHANNEL, "Pengingat PanenKu", NotificationManager.IMPORTANCE_DEFAULT)
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    @SuppressLint("MissingPermission")
    fun tampil(context: Context, id: Int, judul: String, isi: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return
        val pi = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setContentTitle(judul)
            .setContentText(isi)
            .setStyle(NotificationCompat.BigTextStyle().bigText(isi))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(id, n)
    }
}

object Pekerjaan {
    fun jadwalkan(context: Context) {
        val wm = WorkManager.getInstance(context)
        wm.enqueueUniquePeriodicWork(
            "pengingat_harian", ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<PengingatWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(Waktu.tundaKeJam(7), TimeUnit.MILLISECONDS).build()
        )
        wm.enqueueUniquePeriodicWork(
            "rekap_mingguan", ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<RekapWorker>(7, TimeUnit.DAYS)
                .setInitialDelay(Waktu.tundaKeJam(8), TimeUnit.MILLISECONDS).build()
        )
    }
}
