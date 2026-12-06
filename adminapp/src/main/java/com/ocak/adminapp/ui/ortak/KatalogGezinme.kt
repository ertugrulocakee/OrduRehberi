package com.ocak.adminapp.ui.ortak

import com.ocak.ordu.feature.rehber.katalog.KatalogDetayViewModel
import com.ocak.adminapp.ui.icerik.EtkinlikOlusturActivity
import com.ocak.adminapp.ui.icerik.GeziMekaniOlusturActivity
import com.ocak.adminapp.ui.icerik.HayvanIsiOlusturActivity
import com.ocak.adminapp.ui.icerik.IstasyonOlusturActivity
import com.ocak.adminapp.ui.icerik.MedyaOlusturActivity
import com.ocak.adminapp.ui.icerik.MuzikEkleActivity
import com.ocak.adminapp.ui.icerik.OkulOlusturActivity
import com.ocak.adminapp.ui.icerik.OtelOlusturActivity
import com.ocak.adminapp.ui.icerik.RestorantOlusturActivity
import com.ocak.adminapp.ui.icerik.SanayiOlusturActivity
import com.ocak.adminapp.ui.icerik.SporOlusturActivity
import com.ocak.adminapp.ui.icerik.TarimUrunuOlusturActivity
import com.ocak.adminapp.ui.icerik.YemekOlusturActivity
import com.ocak.adminapp.ui.icerik.YetkiliOlusturActivity
import com.ocak.adminapp.ui.katalog.KatalogListesiActivity
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.feature.rehber.katalog.EtkinlikDetayiActivity
import com.ocak.ordu.feature.rehber.katalog.HayvanIsiDetayiActivity
import com.ocak.ordu.feature.rehber.katalog.MedyaDetayiActivity
import com.ocak.ordu.feature.rehber.katalog.MuzikDetayiActivity
import com.ocak.ordu.feature.rehber.katalog.OkulDetayiActivity
import com.ocak.ordu.feature.rehber.katalog.SanayiDetayiActivity
import com.ocak.ordu.feature.rehber.katalog.SporDetayiActivity
import com.ocak.ordu.feature.rehber.katalog.TarimUrunuDetayiActivity
import com.ocak.ordu.feature.rehber.katalog.YemekDetayiActivity
import com.ocak.ordu.feature.rehber.katalog.YetkiliDetayiActivity
import com.ocak.ordu.feature.rehber.seyahat.IstasyonDetayActivity
import com.ocak.ordu.feature.rehber.seyahat.MekanDetayiActivity
import com.ocak.ordu.feature.rehber.seyahat.OtelDetayiActivity
import com.ocak.ordu.feature.rehber.seyahat.RestorantDetayiActivity

import android.app.Activity
import android.content.Context
import android.content.Intent

/** Her icerik turunun detay ve "yeni ekle" ekranlari. */
private val EKRANLAR: Map<KatalogTuru, Pair<Class<out Activity>, Class<out Activity>>> = mapOf(
    KatalogTuru.YEMEK to (YemekDetayiActivity::class.java to YemekOlusturActivity::class.java),
    KatalogTuru.MUZIK to (MuzikDetayiActivity::class.java to MuzikEkleActivity::class.java),
    KatalogTuru.ETKINLIK to (EtkinlikDetayiActivity::class.java to EtkinlikOlusturActivity::class.java),
    KatalogTuru.TARIM to (TarimUrunuDetayiActivity::class.java to TarimUrunuOlusturActivity::class.java),
    KatalogTuru.HAYVAN to (HayvanIsiDetayiActivity::class.java to HayvanIsiOlusturActivity::class.java),
    KatalogTuru.MEDYA to (MedyaDetayiActivity::class.java to MedyaOlusturActivity::class.java),
    KatalogTuru.SPOR to (SporDetayiActivity::class.java to SporOlusturActivity::class.java),
    KatalogTuru.YETKILI to (YetkiliDetayiActivity::class.java to YetkiliOlusturActivity::class.java),
    KatalogTuru.SANAYI to (SanayiDetayiActivity::class.java to SanayiOlusturActivity::class.java),
    KatalogTuru.OKUL to (OkulDetayiActivity::class.java to OkulOlusturActivity::class.java),
    KatalogTuru.OTEL to (OtelDetayiActivity::class.java to OtelOlusturActivity::class.java),
    KatalogTuru.RESTORAN to (RestorantDetayiActivity::class.java to RestorantOlusturActivity::class.java),
    KatalogTuru.MEKAN to (MekanDetayiActivity::class.java to GeziMekaniOlusturActivity::class.java),
    KatalogTuru.ISTASYON to (IstasyonDetayActivity::class.java to IstasyonOlusturActivity::class.java),
)

/** Ekranlar arasi gecis: "id" belge kimligi, "ad" eski baglantilar icin icerik adi. */
object KatalogGezinme {
    const val EK_ID = KatalogDetayViewModel.EK_ID
    const val EK_AD = KatalogDetayViewModel.EK_AD

    fun detayiAc(context: Context, tur: KatalogTuru, id: String, ad: String = "") {
        context.startActivity(Intent(context, EKRANLAR.getValue(tur).first).putExtra(EK_ID, id).putExtra(EK_AD, ad))
    }

    fun listeyiAc(context: Context, tur: KatalogTuru) {
        context.startActivity(Intent(context, KatalogListesiActivity::class.java).putExtra(KatalogListesiActivity.EK_TUR, tur.name))
    }

    fun yeniEkle(context: Context, tur: KatalogTuru) {
        context.startActivity(Intent(context, EKRANLAR.getValue(tur).second))
    }
}
