package com.ocak.firebaseordu.view

import com.ocak.firebaseordu.R
import com.ocak.ordu.feature.rehber.katalog.MuzikDetayiActivity

import android.content.Context
import android.content.Intent
import android.view.View
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Muzik calar, parca dosyasi gelmeden kontrollere basildiginda cokmemeli. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MuzikDetayiActivityTest {

    @Before
    fun firebase() {
        val c = ApplicationProvider.getApplicationContext<Context>()
        if (FirebaseApp.getApps(c).isEmpty()) FirebaseApp.initializeApp(
            c, FirebaseOptions.Builder().setApplicationId("1:1:android:1").setApiKey("test").setProjectId("test").build()
        )
    }

    @Test
    fun dosyaGelmedenKontrollerCokmez() {
        val i = Intent(ApplicationProvider.getApplicationContext(), MuzikDetayiActivity::class.java)
            .putExtra("ad", "Deneme Türküsü").putExtra("id", "deneme")
        val kontrol = Robolectric.buildActivity(MuzikDetayiActivity::class.java, i).setup()
        val a = kontrol.get()
        listOf(R.id.idBtnPlay, R.id.idBtnPause, R.id.idBtnStop, R.id.idBtnPlay).forEach {
            a.findViewById<View>(it).performClick()
        }
        kontrol.pause().stop().destroy()
    }
}
