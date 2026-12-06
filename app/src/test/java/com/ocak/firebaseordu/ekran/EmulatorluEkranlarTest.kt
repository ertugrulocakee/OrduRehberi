package com.ocak.firebaseordu.ekran

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.net.Socket

/**
 * Uctan uca ekran testi: Firebase emulatorundeki ornek verilerle, giris yapmis bir
 * kullanici olarak her ekran acilir, formlar doldurulup gonderilir.
 *
 * Calistirmak icin:  firebase emulators:start --only firestore,auth --project demo-ordu
 *                    python3 test-verisi/emulatoru_doldur.py
 * Emulator calismiyorsa testler atlanir. Ekranda cikan uyarilar build/ekranlar/emulator/uyarilar.txt'ye yazilir.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "tr-w411dp-h891dp-xxhdpi")
class EmulatorluEkranlarTest(private val sinifAdi: String) {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun ekranlar() = EkranDumanTesti.ekranlar()

        private fun acikMi(port: Int) = runCatching { Socket("127.0.0.1", port).close() }.isSuccess
    }

    @Before
    fun baglan() {
        assumeTrue("Firebase emulatoru calismiyor", acikMi(8085) && acikMi(9099))
        val c = ApplicationProvider.getApplicationContext<Context>()
        // Uygulamanin varsayilan FirebaseApp'i google-services.json'daki gercek proje kimligiyle kurulur;
        // emulatordeki ornek veriler ve kurallar ise demo-ordu projesindedir. Varsayilani demo-ordu ile yeniden kur.
        val mevcut = FirebaseApp.getApps(c).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
        val app = if (mevcut?.options?.projectId == "demo-ordu") mevcut else {
            mevcut?.delete()
            FirebaseApp.initializeApp(
                c, FirebaseOptions.Builder().setApplicationId("1:1:android:1").setApiKey("test").setProjectId("demo-ordu").build()
            )
        }
        runCatching { FirebaseFirestore.getInstance(app).useEmulator("127.0.0.1", 8085) }
        runCatching { FirebaseAuth.getInstance(app).useEmulator("127.0.0.1", 9099) }
        val auth = FirebaseAuth.getInstance(app)
        if (auth.currentUser == null) {
            val gorev = auth.signInWithEmailAndPassword("test@ordu.dev", "Test1234")
            val bitis = System.currentTimeMillis() + 15_000
            while (!gorev.isComplete && System.currentTimeMillis() < bitis) EkranDumanTesti.bekle(100)
            assumeTrue("Test kullanicisiyla giris yapilamadi: ${gorev.exception}", gorev.isSuccessful)
        }
    }

    @Test
    fun veriyleAcilirDoldurulurGonderilir() {
        val uyarilar = EkranDumanTesti.calistir(sinifAdi, "emulator", veriBekleMs = 2500, doldur = true)
        File("build/ekranlar/emulator").mkdirs()
        File("build/ekranlar/emulator/uyarilar.txt")
            .appendText("$sinifAdi: ${uyarilar.joinToString(" | ").ifEmpty { "-" }}\n")
    }
}
