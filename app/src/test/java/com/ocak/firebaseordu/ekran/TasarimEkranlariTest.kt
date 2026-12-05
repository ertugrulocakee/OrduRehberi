package com.ocak.firebaseordu.ekran

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.ocak.firebaseordu.R
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Tasarim sistemine gecirilen klasik ekranlari tam ekran PNG olarak kaydeder (build/ekranlar).
 * Firebase gerektirmez; layout'lar ornek metinlerle doldurulur.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class TasarimEkranlariTest {

    private val cikti = File(System.getProperty("user.dir"), "build/ekranlar").apply { mkdirs() }
    private val genislik = 1233
    private val yukseklik = 2673

    private fun etkinlik(tema: Int = R.style.Theme_FirebaseOrdu): AppCompatActivity {
        val k = Robolectric.buildActivity(AppCompatActivity::class.java)
        k.get().setTheme(tema)
        return k.setup().get()
    }

    private fun kaydet(view: View, ad: String, tamEkran: Boolean = true) {
        val hs = if (tamEkran) View.MeasureSpec.makeMeasureSpec(yukseklik, View.MeasureSpec.EXACTLY)
        else View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        repeat(2) {
            view.measure(View.MeasureSpec.makeMeasureSpec(genislik, View.MeasureSpec.EXACTLY), hs)
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)
            // Material bilesenleri bazi yerlesim ayarlarini post() ile yapar
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        }
        val bmp = Bitmap.createBitmap(view.measuredWidth, view.measuredHeight.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        Canvas(bmp).apply { drawColor(Color.parseColor("#FBF8FD")); view.draw(this) }
        File(cikti, "$ad.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun sisir(a: AppCompatActivity, layout: Int): View =
        a.layoutInflater.inflate(layout, FrameLayout(a), false).also { a.setContentView(it) }
    private fun View.yazi(id: Int, metin: String) { findViewById<TextView>(id).text = metin }
    private fun View.renk(id: Int, renk: String) { findViewById<ImageView>(id).setBackgroundColor(Color.parseColor(renk)) }

    @Test fun acilis() = etkinlik(R.style.Theme_FirebaseOrdu_Acilis).let { kaydet(sisir(it, R.layout.activity_acilis), "t_acilis") }
    @Test fun giris() = etkinlik(R.style.Theme_FirebaseOrdu_Giris).let { kaydet(sisir(it, R.layout.activity_main), "t_giris") }
    @Test fun kayit() = etkinlik(R.style.Theme_FirebaseOrdu_Giris).let { kaydet(sisir(it, R.layout.activity_create), "t_kayit") }
    @Test fun tanitimMenusu() = etkinlik().let { kaydet(sisir(it, R.layout.activity_information), "t_tanitim_menusu") }
    @Test fun seyahatMenusu() = etkinlik().let { kaydet(sisir(it, R.layout.activity_lokasyonlar), "t_seyahat_menusu") }
    @Test fun ayarlar() = etkinlik().let { kaydet(sisir(it, R.layout.activity_user_settings), "t_ayarlar") }
    @Test fun hesapSilme() = etkinlik().let { kaydet(sisir(it, R.layout.activity_change_name_delete_account), "t_hesap_silme") }
    @Test fun hava() = etkinlik().let { kaydet(sisir(it, R.layout.activity_hava), "t_hava") }

    @Test
    fun liste() {
        val a = etkinlik()
        val kap = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; setPadding(0, 24, 0, 24) }
        listOf("Pancar Çorbası" to "#7B3F3F", "Fındıklı Kurabiye" to "#8D5B2E", "Mısır Ekmeği" to "#C9A227", "Hamsili Pilav" to "#3E6E7E")
            .forEach { (ad, r) ->
                val v = a.layoutInflater.inflate(R.layout.recycler_row_yemek, kap, false)
                v.yazi(R.id.recycler_row_yemek_ad, ad); v.renk(R.id.recycler_row_yemek_resim, r); kap.addView(v)
            }
        val y = a.layoutInflater.inflate(R.layout.recycler_row_otel_yorumlari, kap, false)
        y.yazi(R.id.reycler_row_otel_yorumlari_kullanici, "Ayşe Yılmaz")
        y.yazi(R.id.reycler_row_otel_yorumlari_puan, "4.5")
        y.yazi(R.id.reycler_row_otel_yorumlari_yorum, "Deniz manzaralı odalar çok temizdi, kahvaltıdaki fındık ezmesi harikaydı.")
        y.findViewById<View>(R.id.otelYorumuSil).visibility = View.VISIBLE
        kap.addView(y)
        a.setContentView(kap)
        kaydet(kap, "t_liste", tamEkran = false)
    }

    @Test
    fun otelDetayi() {
        val a = etkinlik()
        val v = sisir(a, R.layout.activity_otel_detayi)
        v.renk(R.id.otelDetayiGorseli, "#3E6E7E")
        v.yazi(R.id.otelDetayiAd, "Kent Otel Ordu")
        v.yazi(R.id.otelDetayiYildiz, "4 yıldızlı otel")
        v.yazi(R.id.otelDetayiAciklama, "Sahil yolu üzerinde, Boztepe manzaralı; şehir merkezine yürüme mesafesinde modern bir otel.")
        v.yazi(R.id.otelDetayiHavuz, "Açık havuz var")
        v.yazi(R.id.otelDetayiSpaMasaj, "Spa ve masaj hizmeti var")
        v.yazi(R.id.otelDetayiSporSalonu, "Spor salonu var")
        kaydet(v, "t_otel_detayi")
    }

    @Test
    fun yemekDetayi() {
        val a = etkinlik()
        val v = sisir(a, R.layout.activity_yemek_detayi)
        v.renk(R.id.yemek_detayi_resim, "#7B3F3F")
        v.yazi(R.id.yemek_detayi_ad, "Pancar Çorbası")
        v.yazi(R.id.yemek_detayi_turu, "Çorba")
        v.yazi(R.id.yemek_detayi_malzeme, "Karalahana, mısır unu, kuru fasulye, soğan, tereyağı")
        v.yazi(R.id.yemek_detayi_tarif, "Fasulyeler bir gece önceden ıslatılır. Karalahana ince doğranır ve haşlanır, ardından mısır unu ile kıvam verilir.")
        kaydet(v, "t_yemek_detayi")
    }

    @Test
    fun muzikCalar() {
        val v = sisir(etkinlik(), R.layout.activity_muzik_detayi)
        v.yazi(R.id.muzikDetayiAd, "Ordu'nun Dereleri")
        v.yazi(R.id.muzikDetayiSeslendiren, "Yöre sanatçısı")
        v.yazi(R.id.muzikDetayiTur, "Türkü")
        v.yazi(R.id.sureGecen, "1:12"); v.yazi(R.id.sureToplam, "3:45")
        v.findViewById<android.widget.SeekBar>(R.id.muzikIlerleme).apply { max = 225; progress = 72 }
        kaydet(v, "t_muzik_calar")
    }
    @Test
    fun yorumBolumu() {
        val a = etkinlik()
        val kap = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; setPadding(60, 0, 60, 60) }
        a.setContentView(kap)
        val b = com.ocak.firebaseordu.databinding.FragmentYorumBolumuBinding.inflate(a.layoutInflater, kap, true)
        val o = com.ocak.firebaseordu.sosyal.Degerlendirmeler.ozetle(listOf(5, 5, 5, 4, 4, 3, 1).mapIndexed { i, p ->
            com.ocak.firebaseordu.sosyal.Degerlendirme("u$i", "", "", "x", p, 0) })
        b.ortalama.text = "4,1"; b.ortalamaYildiz.rating = o.ortalama; b.adet.text = "${o.adet} değerlendirme"
        listOf(b.cubuk1, b.cubuk2, b.cubuk3, b.cubuk4, b.cubuk5).forEachIndexed { i, c -> c.progress = o.yuzde(i + 1) }
        b.benimPuanim.rating = 4f; b.puanEtiketi.text = "Çok iyi"; b.formBasligi.text = "Değerlendirmen"
        b.metin.setText("Annemin yaptığı gibi, mutlaka mısır ekmeğiyle deneyin.")
        b.silButonu.visibility = View.VISIBLE; b.gonderButonu.text = "Güncelle"
        b.tumunuGor.visibility = View.VISIBLE; b.tumunuGor.text = "Tüm yorumları gör (7)"
        val i = kap.indexOfChild(b.root)
        listOf(Triple("Ayşe Y. (sen)", 4, "Annemin yaptığı gibi, mutlaka mısır ekmeğiyle deneyin."),
               Triple("Mehmet K.", 5, "Ordu'ya gelen herkes denemeli. Boztepe'deki lokantada yedik."),
               Triple("Zeynep", 3, "Fena değil, biraz tuzluydu.")).forEach { (ad, p, m) ->
            val r = com.ocak.firebaseordu.databinding.ItemDegerlendirmeBinding.inflate(a.layoutInflater, b.root as LinearLayout, false)
            r.ad.text = ad; r.puan.rating = p.toFloat(); r.metin.text = m
            r.zaman.text = "${com.ocak.firebaseordu.sosyal.Degerlendirmeler.puanEtiketi(p)} · 2 gün önce"
            (b.root as LinearLayout).addView(r.root, (b.root as LinearLayout).indexOfChild(b.tumunuGor))
        }
        kaydet(kap, "t_yorum_bolumu", tamEkran = false)
    }
}
