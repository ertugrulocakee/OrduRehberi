package com.ocak.firebaseordu.ekran

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.FragmentOrdusporBinding
import com.ocak.firebaseordu.databinding.ItemAkisGonderiBinding
import com.ocak.firebaseordu.databinding.ItemMacSonucuBinding
import com.ocak.firebaseordu.databinding.ItemMekanBinding
import com.ocak.firebaseordu.databinding.ItemMekanVitrinBinding
import com.ocak.firebaseordu.databinding.ItemTribunMesajiBinding
import com.ocak.firebaseordu.ui.kultur.KulturFragment

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import org.robolectric.Robolectric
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
@Config(sdk = [34], qualifiers = "tr-w411dp-h891dp-xxhdpi")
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
    fun ordusporSekmesi() = etkinlikte { a ->
        val b = com.ocak.firebaseordu.databinding.FragmentOrdusporBinding.inflate(a.layoutInflater)
        fun rozet(harf: String, renk: String) = android.widget.TextView(a).apply {
            val px = (30 * resources.displayMetrics.density).toInt()
            layoutParams = LinearLayout.LayoutParams(px, px).apply { marginEnd = px / 5 }
            text = harf; gravity = android.view.Gravity.CENTER; setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.arka_plan_rozet_daire)
            backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor(renk))
        }
        listOf("G" to "#2E7D32", "G" to "#2E7D32", "B" to "#F9A825", "M" to "#E53935", "G" to "#2E7D32")
            .forEach { (h, r) -> b.formSeridi.addView(rozet(h, r)) }
        b.macYok.visibility = View.GONE
        b.macBilgisi.text = "TFF 3. Lig · 12 Aralık Cumartesi, 14:00 · Yeni Ordu Stadyumu"
        b.evSahibi.text = "Orduspor"; b.deplasman.text = "Örnek Spor"
        b.geriSayim.text = "⏱ 6 gün 22 saat kaldı"
        b.evGol.text = "2"; b.depGol.text = "1"
        b.benimTahminim.text = "Kayıtlı tahminin: Orduspor 2 - 1 Örnek Spor"
        b.dagilimBasligi.text = "Taraftarlar ne diyor? (54 tahmin)"
        fun agirlik(v: View, w: Float) { (v.layoutParams as LinearLayout.LayoutParams).weight = w }
        agirlik(b.cubukG, 34f); agirlik(b.cubukB, 11f); agirlik(b.cubukM, 9f)
        b.dagilimMetni.text = "Orduspor kazanır %63 · Berabere %20 · Rakip kazanır %17\nEn çok tahmin edilen skor (Orduspor–Rakip): 2-1"
        b.sezonBasligi.text = "Sezon Özeti · TFF 3. Lig"
        b.sO.text = "12\nMaç"; b.sG.text = "7\nG"; b.sB.text = "3\nB"; b.sM.text = "2\nM"; b.sAv.text = "+9\nAv (21:12)"; b.sP.text = "24\nPuan"
        b.sonucYok.visibility = View.GONE
        listOf(Triple("G", "#2E7D32", "Orduspor  3 - 1  Örnek Spor"), Triple("B", "#F9A825", "Deneme FK  1 - 1  Orduspor")).forEach { (h, r, skor) ->
            val s = com.ocak.firebaseordu.databinding.ItemMacSonucuBinding.inflate(a.layoutInflater, b.sonuclar, false)
            s.rozet.text = h; s.rozet.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor(r))
            s.skor.text = skor; s.detay.text = "28 Kas 2026 · TFF 3. Lig"
            b.sonuclar.addView(s.root)
        }
        b.tarihce.text = com.ocak.firebaseordu.ui.orduspor.OrdusporFragment.VARSAYILAN_TARIHCE
        val t = com.ocak.firebaseordu.databinding.ItemTribunMesajiBinding.inflate(a.layoutInflater, b.root as ViewGroup, false)
        t.baslik.text = "Mehmet K. · 2 sa önce"; t.metin.text = "Cumartesi herkes tribüne! Deplasman otobüsü 11:00'de Taşbaşı'ndan kalkıyor."
        t.begeniSayisi.text = "12"
        (b.tribun.parent as ViewGroup).addView(t.root)
        b.tribunBos.visibility = View.GONE
        kaydet(b.root.getChildAt(0), "orduspor_sekmesi")
    }

    @Test
    fun kulturSekmesi() {
        // Hilt fragmanlari @AndroidEntryPoint bir etkinlige baglanmali; depolar Firebase ister.
        val c = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        if (com.google.firebase.FirebaseApp.getApps(c).isEmpty()) com.google.firebase.FirebaseApp.initializeApp(
            c, com.google.firebase.FirebaseOptions.Builder().setApplicationId("1:1:android:1").setApiKey("test").setProjectId("test").build()
        )
        val a = Robolectric.buildActivity(com.ocak.firebaseordu.ui.bildirim.BildirimlerActivity::class.java).setup().get()
        val kap = FrameLayout(a).apply { id = View.generateViewId() }
        a.setContentView(kap)
        val f = KulturFragment()
        a.supportFragmentManager.beginTransaction().add(kap.id, f).commitNow()
        kaydet(f.requireView(), "kultur_sekmesi")
    }
}
