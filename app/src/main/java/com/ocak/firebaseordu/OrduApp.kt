package com.ocak.firebaseordu

import android.app.Application
import com.ocak.ordu.core.data.guvenlik.Guvenlik
import dagger.hilt.android.HiltAndroidApp

/** Hilt bagimlilik grafiginin koku; acilista App Check kurulur. */
@HiltAndroidApp
class OrduApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Guvenlik.kur(this)
    }
}
