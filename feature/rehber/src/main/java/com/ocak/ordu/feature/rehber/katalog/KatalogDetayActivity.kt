package com.ocak.ordu.feature.rehber.katalog

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.KatalogIcerigi
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.ZiyaretciYorumTuru
import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.WebActivity
import com.ocak.ordu.core.ui.kisaMesaj
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.core.ui.yonlendirici
import com.ocak.ordu.feature.rehber.R
import com.ocak.ordu.feature.rehber.seyahat.RotaHaritasiActivity
import com.ocak.ordu.feature.rehber.seyahat.ZiyaretciYorumlariActivity

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog

/**
 * Detay ekranlarinin ortak tabani. Alt sinif yalnizca gorunumunu kurar ve [goster] ile
 * kendi turundeki icerigi ekrana yazar; veri, yorumlar, rota, arama ve web burada.
 */
abstract class KatalogDetayActivity<T : KatalogIcerigi>(private val tur: KatalogTuru) : TemelActivity() {

    protected val vm: KatalogDetayViewModel by viewModels()
    protected val icerik: T? @Suppress("UNCHECKED_CAST") get() = vm.durum.value.icerik as? T

    private val konumIzni = registerForActivityResult(ActivityResultContracts.RequestPermission()) { verildi ->
        if (verildi) rotayiHazirla() else kisaMesaj(metin(MR.string.rota_icin_konum_izni_gerekli))
    }

    /** Icerik geldikce (ve her degistiginde) cagrilir. */
    protected abstract fun goster(icerik: T)

    override fun onCreate(savedInstanceState: Bundle?) {
        if (!intent.hasExtra(KatalogDetayViewModel.EK_TUR)) intent.putExtra(KatalogDetayViewModel.EK_TUR, tur.name)
        super.onCreate(savedInstanceState)
    }

    /** setContentView'dan sonra alt siniflar cagirir. */
    protected fun durumuBagla() {
        topla(vm.durum) { d ->
            @Suppress("UNCHECKED_CAST")
            (d.icerik as? T)?.let {
                title = it.ad
                goster(it)
                yorumBolumunuEkle(it)
            }
            d.hata?.let { kisaMesaj(it) }
        }
        topla(vm.olaylar) { o ->
            when (o) {
                is DetayOlayi.Mesaj -> kisaMesaj(o.metin)
                DetayOlayi.GirisGerekli -> {
                    kisaMesaj(metin(MR.string.yorum_yapmak_icin_giris_yapmalisiniz))
                    startActivity(yonlendirici.giris(this))
                }
                DetayOlayi.YorumGonderildi -> ziyaretciFormuTemizle?.invoke()
                is DetayOlayi.RotaOnayi -> rotaOnayiSor(o)
            }
        }
    }

    private fun yorumBolumunuEkle(i: T) {
        if (!tur.yeniYorumlar || findViewById<android.view.View>(R.id.yorumBolumu) == null) return
        if (supportFragmentManager.findFragmentById(R.id.yorumBolumu) != null) return
        // Puanli yorum bolumu ziyaretci uygulamasindadir; yonetici uygulamasi null verir.
        val bolum = yonlendirici.yorumBolumu(tur, i.id, i.ad) ?: return
        supportFragmentManager.beginTransaction().replace(R.id.yorumBolumu, bolum).commit()
    }

    private var ziyaretciFormuTemizle: (() -> Unit)? = null

    /** Otel / restoran / gezi yeri / istasyon sayfalarindaki eski tip yorum formu. */
    protected fun ziyaretciFormuBagla(metin: EditText, puan: RatingBar, buton: Button) {
        buton.setOnClickListener { vm.ziyaretciYorumuGonder(metin.text?.toString().orEmpty().trim(), puan.rating) }
        ziyaretciFormuTemizle = { metin.text = null; puan.rating = 0f }
        topla(vm.form) { f ->
            buton.isEnabled = !f.gonderiliyor
            metin.error = f.metinHatasi
        }
    }

    /** Ust menudeki "yorumlar" ogesi icin. */
    protected fun ziyaretciYorumlariniAc() {
        val yorumTuru = ZiyaretciYorumTuru.katalogdan(tur) ?: return
        val id = icerik?.id ?: return
        startActivity(ZiyaretciYorumlariActivity.intent(this, yorumTuru, id))
    }

    protected fun ara() {
        val tel = icerik?.telefon?.takeIf { it.isNotBlank() } ?: return kisaMesaj(metin(MR.string.telefon_bilgisi_yok))
        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$tel")))
    }

    protected fun webiAc() {
        val web = icerik?.web?.takeIf { it.isNotBlank() } ?: return kisaMesaj(metin(MR.string.web_sitesi_bilgisi_yok))
        startActivity(Intent(this, WebActivity::class.java).putExtra("web", web))
    }

    protected fun rotaOlustur() {
        if (icerik?.konum == null) return kisaMesaj(metin(MR.string.bu_yer_icin_konum_bilgisi_yok))
        konumIzni.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    private fun rotayiHazirla() = vm.rotaHazirla()

    private fun rotaOnayiSor(o: DetayOlayi.RotaOnayi) {
        AlertDialog.Builder(this)
            .setTitle(metin(MR.string.rota_onayi))
            .setMessage(metin(MR.string.konumunuz_ile_icin_rota_olusturmayi, o.adres, o.hedefAd))
            .setNegativeButton(metin(MR.string.hayir), null)
            .setPositiveButton(metin(MR.string.evet)) { _, _ ->
                startActivity(RotaHaritasiActivity.intent(this, o.hedefAd, o.varis, o.baslangic))
            }.show()
    }
}
