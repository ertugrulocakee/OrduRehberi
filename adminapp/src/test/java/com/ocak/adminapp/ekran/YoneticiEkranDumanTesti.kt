package com.ocak.adminapp.ekran

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Manifestteki her ekrani Firebase'e baglanmadan acar ve gorunur hale getirir:
 * eksik Hilt isaretleri, kayip gorunum kimlikleri ya da hatali ekstralar burada yakalanir.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class YoneticiEkranDumanTesti {

    @Before
    fun firebase() {
        val c = ApplicationProvider.getApplicationContext<Context>()
        if (FirebaseApp.getApps(c).isEmpty()) FirebaseApp.initializeApp(
            c, FirebaseOptions.Builder().setApplicationId("1:1:android:1").setApiKey("test").setProjectId("test").build()
        )
    }

    @Test
    fun tumEkranlarAcilir() {
        val c = ApplicationProvider.getApplicationContext<Context>()
        @Suppress("DEPRECATION")
        val ekranlar = c.packageManager.getPackageInfo(c.packageName, PackageManager.GET_ACTIVITIES).activities.orEmpty()
            .map { it.name }
            .filter { it.startsWith("com.ocak.adminapp.") || it.startsWith("com.ocak.ordu.") }
            // Harita ekranlari Google Play hizmetleri ister; Robolectric'te calismaz.
            .filterNot { it.endsWith("RotaHaritasiActivity") || it.endsWith("KonumSecActivity") }
        assertTrue("Manifestte ekran bulunamadi", ekranlar.size > 40)
        val hatalar = ekranlar.mapNotNull { ad ->
            @Suppress("UNCHECKED_CAST")
            val sinif = Class.forName(ad) as Class<out Activity>
            val niyet = Intent(c, sinif).putExtra("tur", "YEMEK").putExtra("id", "ornek").putExtra("ad", "Pancar çorbası")
                .putExtra("yorumTuru", "OTEL").putExtra("belgeId", "ornek")
            runCatching { Robolectric.buildActivity(sinif, niyet).setup().pause().stop().destroy() }
                .exceptionOrNull()?.let { "$ad: ${it::class.simpleName}: ${it.message?.take(200)}" }
        }
        assertTrue("Acilamayan ekranlar:\n" + hatalar.joinToString("\n"), hatalar.isEmpty())
    }
}
