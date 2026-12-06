package com.ocak.adminapp.ui.icerik

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.ocak.adminapp.domain.IcerikBicimleri
import com.ocak.adminapp.domain.model.KatalogTuru
import com.ocak.adminapp.ui.ortak.TemelActivity
import com.ocak.adminapp.ui.ortak.kisaMesaj
import com.ocak.adminapp.ui.ortak.topla
import java.util.Calendar

/**
 * "Yeni icerik" formlarinin tabani. Alt sinif yalnizca gorunumunu baglar ve [alanlar] ile
 * formdaki degerleri Firestore alan adlariyla verir; dosya/konum secimi, dogrulama, yukleme
 * ve ekran donmesinde secimlerin korunmasi burada ve [IcerikOlusturViewModel]'dedir.
 */
abstract class IcerikOlusturActivity(private val tur: KatalogTuru) : TemelActivity() {

    protected val vm: IcerikOlusturViewModel by viewModels()

    private val onizlemeler = mutableMapOf<String, ImageView>()
    private val secimEtiketleri = mutableMapOf<String, Pair<TextView, (String) -> String>>()
    private val kaydetButonlari = mutableListOf<View>()
    private val dosyaEtiketleri = mutableMapOf<String, TextView>()

    private val dosyaSecici = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val alan = vm.bekleyenDosya
        if (uri == null) { vm.bekleyenDosya = null; return@registerForActivityResult }
        vm.dosyaSec(uri)
        if (alan != null && !vm.sablon.dosya(alan).gorsel) kisaMesaj("Dosya seçildi")
    }

    private val konumSecici = registerForActivityResult(KonumSecActivity.Sozlesme()) { konum ->
        if (konum != null) { vm.konumSec(konum); kaydet() }
    }

    /** Formdaki degerler (Firestore alan adi -> deger); diyalog secimleri [secim] ile okunur. */
    protected abstract fun alanlar(): Map<String, Any>

    /** Bos birakilabilecek alanlar (ornegin gazete icin frekans). */
    protected open fun istegeBagli(): Set<String> = emptySet()

    override fun onCreate(savedInstanceState: Bundle?) {
        if (!intent.hasExtra(IcerikOlusturViewModel.EK_TUR)) intent.putExtra(IcerikOlusturViewModel.EK_TUR, tur.name)
        super.onCreate(savedInstanceState)
    }

    /** Gorsele (ya da bir butona) dokununca galeri acilir; secilen gorsel [onizleme]'de gorunur. */
    protected fun gorselSecici(alan: String, tetik: View, onizleme: ImageView? = tetik as? ImageView) {
        onizleme?.let { onizlemeler[alan] = it }
        tetik.setOnClickListener { vm.bekleyenDosya = alan; dosyaSecici.launch("image/*") }
    }

    /** Gorsel olmayan dosya (ses) secimi; secildiginde [etiket] guncellenir. */
    protected fun dosyaSecici(alan: String, tetik: View, tip: String, etiket: TextView? = tetik as? TextView) {
        etiket?.let { dosyaEtiketleri[alan] = it }
        tetik.setOnClickListener { vm.bekleyenDosya = alan; dosyaSecici.launch(tip) }
    }

    protected fun kaydetButonu(buton: View) {
        kaydetButonlari += buton
        buton.setOnClickListener { kaydet() }
    }

    /** Takvimden tarih secimi; deger [alan] adiyla saklanir, [tetik] uzerinde gosterilir. */
    protected fun tarihSecici(alan: String, tetik: TextView, etiket: (String) -> String = { it }) {
        secimEtiketleri[alan] = tetik to etiket
        tetik.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(this, { _, y, a, g -> vm.secim(alan, IcerikBicimleri.tarih(y, a, g)) },
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }
    }

    /** Saat secimi; secilen saat [anahtar] adiyla saklanir. */
    protected fun saatSecici(anahtar: String, tetik: TextView, etiket: (String) -> String = { it }) {
        secimEtiketleri[anahtar] = tetik to etiket
        tetik.setOnClickListener {
            val c = Calendar.getInstance()
            TimePickerDialog(this, { _, s, d -> vm.secim(anahtar, IcerikBicimleri.saat(s, d)) },
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
        }
    }

    /** Alt siniflar diyalog disi secimleri (kapali gun gibi) de saklayabilir. */
    protected fun secim(anahtar: String): String = vm.durum.value.secimler[anahtar].orEmpty()

    protected fun kaydet() = vm.kaydet(alanlar(), istegeBagli())

    /** setContentView ve baglamalardan sonra alt siniflar cagirir. */
    protected fun durumuBagla() {
        topla(vm.durum) { d ->
            d.dosyalar.forEach { (alan, adres) ->
                onizlemeler[alan]?.setImageURI(android.net.Uri.parse(adres))
                dosyaEtiketleri[alan]?.text = "Dosya seçildi ✓"
            }
            secimEtiketleri.forEach { (alan, p) -> d.secimler[alan]?.let { p.first.text = p.second(it) } }
            kaydetButonlari.forEach { it.isEnabled = !d.kaydediliyor }
        }
        topla(vm.olaylar) { o ->
            when (o) {
                is OlusturmaOlayi.Mesaj -> kisaMesaj(o.metin)
                OlusturmaOlayi.KonumSec -> konumSecici.launch(title?.toString().orEmpty())
                OlusturmaOlayi.Kaydedildi -> finish()
            }
        }
    }
}
