package com.ocak.firebaseordu.ui.katalog

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.domain.model.KatalogIcerigi
import com.ocak.firebaseordu.domain.model.KatalogTuru
import com.ocak.firebaseordu.domain.model.ZiyaretciYorumTuru
import com.ocak.firebaseordu.ui.degerlendirme.YorumBolumuFragment
import com.ocak.firebaseordu.ui.hesap.UygulamaGirisActivity
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import com.ocak.firebaseordu.ui.ortak.WebActivity
import com.ocak.firebaseordu.ui.ortak.kisaMesaj
import com.ocak.firebaseordu.ui.ortak.topla
import com.ocak.firebaseordu.ui.seyahat.MapsActivity5
import com.ocak.firebaseordu.ui.seyahat.ZiyaretciYorumlariActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Detay ekranlarinin ortak tabani. Alt sinif yalnizca gorunumunu kurar ve [goster] ile
 * kendi turundeki icerigi ekrana yazar; veri, yorumlar, rota, arama ve web burada.
 */
abstract class KatalogDetayActivity<T : KatalogIcerigi>(private val tur: KatalogTuru) : TemelActivity() {

    protected val vm: KatalogDetayViewModel by viewModels()
    protected val icerik: T? @Suppress("UNCHECKED_CAST") get() = vm.durum.value.icerik as? T

    private val konumIzni = registerForActivityResult(ActivityResultContracts.RequestPermission()) { verildi ->
        if (verildi) rotayiHazirla() else kisaMesaj("Rota için konum izni gerekli")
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
                    kisaMesaj("Yorum yapmak için giriş yapmalısınız")
                    startActivity(Intent(this, UygulamaGirisActivity::class.java))
                }
                DetayOlayi.YorumGonderildi -> ziyaretciFormuTemizle?.invoke()
            }
        }
    }

    private fun yorumBolumunuEkle(i: T) {
        if (!tur.yeniYorumlar || findViewById<android.view.View>(R.id.yorumBolumu) == null) return
        if (supportFragmentManager.findFragmentById(R.id.yorumBolumu) != null) return
        supportFragmentManager.beginTransaction()
            .replace(R.id.yorumBolumu, YorumBolumuFragment.yeni(tur, i.id, i.ad))
            .commit()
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
        val tel = icerik?.telefon?.takeIf { it.isNotBlank() } ?: return kisaMesaj("Telefon bilgisi yok")
        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$tel")))
    }

    protected fun webiAc() {
        val web = icerik?.web?.takeIf { it.isNotBlank() } ?: return kisaMesaj("Web sitesi bilgisi yok")
        startActivity(Intent(this, WebActivity::class.java).putExtra("web", web))
    }

    protected fun rotaOlustur() {
        if (icerik?.konum == null) return kisaMesaj("Bu yer için konum bilgisi yok")
        konumIzni.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    @SuppressLint("MissingPermission")
    private fun rotayiHazirla() {
        val hedef = icerik ?: return
        val varis = hedef.konum ?: return
        lifecycleScope.launch {
            val konum = runCatching {
                LocationServices.getFusedLocationProviderClient(this@KatalogDetayActivity)
                    .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).await()
            }.getOrNull() ?: return@launch kisaMesaj("Konumunuz alınamadı")
            val adres = withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION")
                runCatching { Geocoder(this@KatalogDetayActivity, Locale.getDefault()).getFromLocation(konum.latitude, konum.longitude, 1)?.firstOrNull()?.getAddressLine(0) }.getOrNull()
            } ?: "%.4f, %.4f".format(Locale.US, konum.latitude, konum.longitude)
            AlertDialog.Builder(this@KatalogDetayActivity)
                .setTitle("Rota onayı")
                .setMessage("Konumunuz ($adres) ile ${hedef.ad} için rota oluşturmayı onaylıyor musunuz?")
                .setNegativeButton("Hayır", null)
                .setPositiveButton("Evet") { _, _ ->
                    startActivity(Intent(this@KatalogDetayActivity, MapsActivity5::class.java)
                        .putExtra("latitude", varis.enlem.toString())
                        .putExtra("longitude", varis.boylam.toString())
                        .putExtra("ad", hedef.ad)
                        .putExtra("userLatitude", konum.latitude.toString())
                        .putExtra("userLongitude", konum.longitude.toString()))
                }.show()
        }
    }
}
