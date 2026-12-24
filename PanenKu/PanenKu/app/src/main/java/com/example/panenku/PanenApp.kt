package com.example.panenku

import android.app.Application
import com.example.panenku.work.Notifier
import com.example.panenku.work.Pekerjaan

class PanenApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Notifier.buatChannel(this)
        Pekerjaan.jadwalkan(this)
    }
}
