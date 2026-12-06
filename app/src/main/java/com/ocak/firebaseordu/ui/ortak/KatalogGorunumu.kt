package com.ocak.firebaseordu.ui.ortak

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.feature.rehber.katalog.KatalogDetayViewModel
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.ui.katalog.KatalogListesiActivity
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
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes

/** Icerik turlerinin ekrandaki karsiliklari: etiket, ikon, renk ve detay ekrani. */
private data class Gorunum(val etiket: String, @DrawableRes val ikon: Int, @ColorRes val renk: Int, val detay: Class<out Activity>)

private val GORUNUMLER = mapOf(
    KatalogTuru.YEMEK to Gorunum(metin(MR.string.yoresel_lezzet), R.drawable.ic_k_yemek, R.color.kategori_findik, YemekDetayiActivity::class.java),
    KatalogTuru.MUZIK to Gorunum(metin(MR.string.turku), R.drawable.ic_k_muzik, R.color.kategori_mor, MuzikDetayiActivity::class.java),
    KatalogTuru.ETKINLIK to Gorunum(metin(MR.string.kultur_sanat_2), R.drawable.ic_k_etkinlik, R.color.kategori_kirmizi, EtkinlikDetayiActivity::class.java),
    KatalogTuru.TARIM to Gorunum(metin(MR.string.tarim_urunu), R.drawable.ic_k_tarim, R.color.kategori_yesil, TarimUrunuDetayiActivity::class.java),
    KatalogTuru.HAYVAN to Gorunum(metin(MR.string.hayvancilik), R.drawable.ic_k_hayvan, R.color.kategori_yesil, HayvanIsiDetayiActivity::class.java),
    KatalogTuru.MEDYA to Gorunum(metin(MR.string.medya_2), R.drawable.ic_k_medya, R.color.kategori_mavi, MedyaDetayiActivity::class.java),
    KatalogTuru.SPOR to Gorunum(metin(MR.string.spor_2), R.drawable.ic_k_spor, R.color.kategori_deniz, SporDetayiActivity::class.java),
    KatalogTuru.YETKILI to Gorunum(metin(MR.string.yetkili), R.drawable.ic_k_yetkili, R.color.kategori_mavi, YetkiliDetayiActivity::class.java),
    KatalogTuru.SANAYI to Gorunum(metin(MR.string.sanayi), R.drawable.ic_k_sanayi, R.color.kategori_sari, SanayiDetayiActivity::class.java),
    KatalogTuru.OKUL to Gorunum(metin(MR.string.okul), R.drawable.ic_k_egitim, R.color.kategori_deniz, OkulDetayiActivity::class.java),
    KatalogTuru.OTEL to Gorunum(metin(MR.string.otel_2), R.drawable.ic_k_otel, R.color.kategori_mor, OtelDetayiActivity::class.java),
    KatalogTuru.RESTORAN to Gorunum(metin(MR.string.restoran), R.drawable.ic_k_restoran, R.color.kategori_kirmizi, RestorantDetayiActivity::class.java),
    KatalogTuru.MEKAN to Gorunum(metin(MR.string.gezi_yeri), R.drawable.ic_k_gezi_kitabi, R.color.kategori_deniz, MekanDetayiActivity::class.java),
    KatalogTuru.ISTASYON to Gorunum(metin(MR.string.ulasim_2), R.drawable.ic_k_ulasim, R.color.kategori_mavi, IstasyonDetayActivity::class.java),
)

val KatalogTuru.etiket: String get() = GORUNUMLER.getValue(this).etiket
@get:DrawableRes val KatalogTuru.ikon: Int get() = GORUNUMLER.getValue(this).ikon
@get:ColorRes val KatalogTuru.renk: Int get() = GORUNUMLER.getValue(this).renk

/** Detay ekranlarina gecis: "id" belge kimligi, "ad" eski baglantilar icin icerik adi. */
object KatalogGezinme {
    const val EK_ID = KatalogDetayViewModel.EK_ID
    const val EK_AD = KatalogDetayViewModel.EK_AD

    fun detayiAc(context: Context, tur: KatalogTuru, id: String, ad: String = "") {
        context.startActivity(Intent(context, GORUNUMLER.getValue(tur).detay).putExtra(EK_ID, id).putExtra(EK_AD, ad))
    }

    fun listeyiAc(context: Context, tur: KatalogTuru) {
        context.startActivity(Intent(context, KatalogListesiActivity::class.java).putExtra(KatalogListesiActivity.EK_TUR, tur.name))
    }
}
