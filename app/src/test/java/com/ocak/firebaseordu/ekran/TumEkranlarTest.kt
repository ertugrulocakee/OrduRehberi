package com.ocak.firebaseordu.ekran

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Duman testi (oturum kapali, veri yok): manifest'teki her ekran acilir, cizilir,
 * ustundeki her tiklanabilir ogeye basilir ve kapatilir. Hicbiri cokmemeli.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "tr-w411dp-h891dp-xxhdpi")
class TumEkranlarTest(private val sinifAdi: String) {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun ekranlar() = EkranDumanTesti.ekranlar()
    }

    @Before
    fun firebase() {
        val c = ApplicationProvider.getApplicationContext<Context>()
        if (FirebaseApp.getApps(c).isEmpty()) FirebaseApp.initializeApp(
            c, FirebaseOptions.Builder().setApplicationId("1:1:android:1").setApiKey("test").setProjectId("test").build()
        )
    }

    @Test
    fun acilirTiklanirKapanir() {
        EkranDumanTesti.calistir(sinifAdi, "tum")
    }
}
