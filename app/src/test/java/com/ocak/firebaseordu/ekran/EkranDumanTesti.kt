package com.ocak.firebaseordu.ekran

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.RatingBar
import androidx.test.core.app.ApplicationProvider
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast
import java.io.File

/** Bir ekrani acar, cizer, (istenirse) formlari doldurur, tum tiklanabilir ogelere basar ve kapatir. */
object EkranDumanTesti {

    /** Hesabi ya da oturumu bozacak butonlar: bunlara basilmaz. */
    private val dokunulmaz = setOf("imageButton18", "buttonCreate", "button4")
    /** Bu ekranlardaki girdi alanlari doldurulmaz (sifre / e-posta / hesap degistirir). */
    private val doldurulmaz = setOf("SifreDegistirmeActivity", "EmailDegisimiActivity", "HesapSilmeActivity",
        "KullaniciKaydiActivity", "UygulamaGirisActivity", "KullaniciBilgileriActivity")

    /** Robolectric uygulamanin ContentProvider'larini baslatmadigi icin Picasso elle kurulur. */
    fun picassoKur() {
        runCatching {
            com.squareup.picasso.Picasso.setSingletonInstance(
                com.squareup.picasso.Picasso.Builder(ApplicationProvider.getApplicationContext()).build()
            )
        }
    }

    fun ekranlar(): List<Array<Any>> =
        // Uygulamanin kendi ekranlari (.ui...) ve ortak modullerden gelenler (com.ocak.ordu...)
        Regex("""android:name="(\.ui\.\w+\.\w+Activity|com\.ocak\.ordu\.[\w.]+Activity)"""")
            .findAll(File("src/main/AndroidManifest.xml").readText())
            .map { arrayOf<Any>(it.groupValues[1].removePrefix(".")) }.toList()

    fun bekle(ms: Long = 0) {
        val bitis = System.currentTimeMillis() + ms
        do {
            shadowOf(Looper.getMainLooper()).idle()
            if (ms > 0) Thread.sleep(50)
        } while (System.currentTimeMillis() < bitis)
        shadowOf(Looper.getMainLooper()).idle()
    }

    /** @return ekranda gorunen uyari (Toast) metinleri */
    fun calistir(sinifAdi: String, klasor: String, veriBekleMs: Long = 0, doldur: Boolean = false): List<String> {
        @Suppress("UNCHECKED_CAST")
        val sinif = Class.forName(if (sinifAdi.startsWith("com.")) sinifAdi else "com.ocak.firebaseordu.$sinifAdi") as Class<out Activity>
        val niyet = Intent(ApplicationProvider.getApplicationContext(), sinif)
            .putExtra("ad", "Deneme").putExtra("id", "deneme")
            .putExtra("istasyonId", "deneme").putExtra("mekanId", "deneme")
            .putExtra("otelId", "deneme").putExtra("restorantId", "deneme")
            .putExtra("latitude", "40.98").putExtra("longitude", "37.88")
            .putExtra("userLatitude", "40.98").putExtra("userLongitude", "37.88")
            .putExtra("web", "https://www.ordu.gov.tr")
            // Tum yorumlar / Yorumlarim ekranlari
            .putExtra("koleksiyon", "Yemekler").putExtra("belgeId", "deneme").putExtra("baslik", "Deneme")
            .putExtra("yorumTuru", "OTEL")
            .apply { if (sinif.simpleName == "KatalogListesiActivity") putExtra("tur", "YEMEK") }
            .putExtra("uid", runCatching { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid }.getOrNull().orEmpty())
        picassoKur()
        ShadowToast.reset()
        val uyarilar = ArrayList<String>()
        fun toastTopla() {
            ShadowToast.shownToastCount().takeIf { it > 0 }?.let {
                ShadowToast.getTextOfLatestToast()?.let { t -> if (uyarilar.lastOrNull() != t) uyarilar += t }
            }
        }
        val kontrol = Robolectric.buildActivity(sinif, niyet).setup()
        bekle(veriBekleMs)
        toastTopla()
        val a = kontrol.get()
        if (!a.isFinishing) {
            val kok = a.window.decorView
            kok.measure(View.MeasureSpec.makeMeasureSpec(1233, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(2673, View.MeasureSpec.EXACTLY))
            kok.layout(0, 0, 1233, 2673)
            val bmp = Bitmap.createBitmap(1233, 2673, Bitmap.Config.ARGB_8888)
            Canvas(bmp).apply { drawColor(Color.WHITE); kok.draw(this) }
            val dizin = File("build/ekranlar/$klasor").apply { mkdirs() }
            File(dizin, "${sinif.simpleName}.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 80, it) }

            val tiklanir = ArrayList<View>()
            fun gez(v: View) {
                val ad = if (v.id != View.NO_ID) runCatching { a.resources.getResourceEntryName(v.id) }.getOrNull() else null
                if (doldur && sinif.simpleName !in doldurulmaz) {
                    if (v is EditText && v.isEnabled) v.setText("Test yorumu")
                    if (v is RatingBar) v.rating = 4f
                }
                if (ad !in dokunulmaz && v.isClickable && v.isEnabled && v.visibility == View.VISIBLE && v.hasOnClickListeners()) tiklanir += v
                if (v is ViewGroup) for (i in 0 until v.childCount) gez(v.getChildAt(i))
            }
            gez(a.findViewById(android.R.id.content))
            for (v in tiklanir) {
                if (a.isFinishing) break
                v.performClick()
                bekle(if (veriBekleMs > 0) 300 else 0)
                toastTopla()
            }
            bekle(veriBekleMs / 2)
            toastTopla()
        }
        kontrol.pause().stop().destroy()
        return uyarilar
    }
}
