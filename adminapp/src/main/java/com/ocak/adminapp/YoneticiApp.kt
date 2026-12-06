package com.ocak.adminapp

import android.app.Application
import com.ocak.ordu.core.data.guvenlik.Guvenlik
import dagger.hilt.android.HiltAndroidApp

/** Hilt bagimlilik grafiginin koku; acilista App Check kurulur. */
@HiltAndroidApp
class YoneticiApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Guvenlik.kur(this)
    }
}
