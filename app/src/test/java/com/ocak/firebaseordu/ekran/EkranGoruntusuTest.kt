package com.ocak.firebaseordu.ekran

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import org.robolectric.Robolectric
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.ItemAkisGonderiBinding
import com.ocak.firebaseordu.databinding.ItemMekanBinding
import com.ocak.firebaseordu.databinding.ItemMekanVitrinBinding
import com.ocak.firebaseordu.sosyal.KulturFragment
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Yeni ekranlarin yerlesimini PNG olarak kaydeder (build/ekranlar).
 * Yerlesimi gozle kontrol etmek icindir; Firebase gerektirmez, ornek verilerle cizer.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class EkranGoruntusuTest {

    private val cikti = File(System.getProperty("user.dir"), "build/ekranlar").apply { mkdirs() }

    private fun kaydet(view: View, ad: String, genislik: Int = 1233) {
        view.measure(View.MeasureSpec.makeMeasureSpec(genislik, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)
        val bmp = Bitmap.createBitmap(view.measuredWidth, view.measuredHeight.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        Canvas(bmp).apply { drawColor(Color.parseColor("#FAF7FC")); view.draw(this) }
        File(cikti, "$ad.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun etkinlik(): AppCompatActivity {
        val kontrol = Robolectric.buildActivity(AppCompatActivity::class.java)
        kontrol.get().setTheme(R.style.Theme_FirebaseOrdu)
        return kontrol.setup().get()
    }

    private fun etkinlikte(blok: (AppCompatActivity) -> Unit) = blok(etkinlik())

    @Test
    fun akisKarti() = etkinlikte { a ->
        val b = ItemAkisGonderiBinding.inflate(a.layoutInflater, FrameLayout(a), false)
        b.kullaniciAdi.text = "Ayşe Yılmaz"
        b.altBilgi.text = "3 sa önce · Gezi Kitabı"
        b.mekanAdi.text = "Boztepe"
        b.gorsel.setBackgroundColor(Color.parseColor("#4E7D9B"))
        b.puan.rating = 4.5f
        b.yorum.text = "Teleferikle çıktık, gün batımında Ordu manzarası muhteşemdi. Mutlaka fındıklı dondurma deneyin!"
        b.begenButonu.setImageResource(R.drawable.ic_begen_dolu)
        b.begenButonu.setColorFilter(Color.parseColor("#E53935"))
        b.begeniSayisi.text = "24"
        b.yorumSayisi.text = "5"
        b.yorumlariGor.text = "5 yorumun tümünü gör"
        kaydet(b.root, "akis_karti")
    }

    @Test
    fun mekanSatirlari() = etkinlikte { a ->
        val kap = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        val vitrinler = LinearLayout(a)
        listOf("Boztepe" to "★ 4,8  (32 yorum)", "Yason Burnu" to "★ 4,7  (18 yorum)").forEachIndexed { i, (ad, p) ->
            val v = ItemMekanVitrinBinding.inflate(a.layoutInflater, vitrinler, false)
            v.sira.text = "#${i + 1}"; v.ad.text = ad; v.puanMetni.text = p
            v.gorsel.setBackgroundColor(Color.parseColor(if (i == 0) "#4E7D9B" else "#6D8B4E"))
            vitrinler.addView(v.root)
        }
        kap.addView(vitrinler)
        listOf(Triple("Çambaşı Yaylası", 4.6f, 12), Triple("Kent Otel", 4.1f, 7)).forEachIndexed { i, (ad, puan, n) ->
            val m = ItemMekanBinding.inflate(a.layoutInflater, kap, false)
            m.sira.text = "#${i + 1} · Gezilecek Yerler"; m.ad.text = ad; m.puan.rating = puan
            m.puanMetni.text = "%.1f".format(puan).replace('.', ','); m.yorumSayisi.text = "($n yorum)"
            m.altBilgi.text = "2,4 km uzakta"
            m.gorsel.setBackgroundColor(Color.parseColor("#8D5B2E"))
            if (i == 0) m.favori.setImageResource(R.drawable.ic_favori_dolu)
            kap.addView(m.root)
        }
        kaydet(kap, "kesfet_satirlari")
    }

    @Test
    fun kulturSekmesi() {
        val a = etkinlik()
        val kap = FrameLayout(a).apply { id = View.generateViewId() }
        a.setContentView(kap)
        val f = KulturFragment()
        a.supportFragmentManager.beginTransaction().add(kap.id, f).commitNow()
        kaydet(f.requireView(), "kultur_sekmesi")
    }
}
