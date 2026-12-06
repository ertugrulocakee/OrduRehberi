package com.ocak.ordu.core.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.Menu
import androidx.fragment.app.Fragment
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import com.ocak.ordu.core.domain.model.KatalogTuru

/**
 * Ortak ekranlarin uygulamaya gore degisen gecisleri. Her uygulama kendi uygulamasini
 * Hilt ile baglar; boylece ortak moduller ziyaretci ya da yonetici ekranlarini bilmez.
 */
interface Yonlendirici {
    /** Giris/kayit sonrasi acilan ana ekran. */
    fun anaSayfa(context: Context): Intent

    /** Giris ekrani (yorum gibi oturum isteyen islemler icin). */
    fun giris(context: Context): Intent

    /** Bir katalog turunun listesi (yemekler, oteller...). */
    fun katalogListesi(context: Context, tur: KatalogTuru): Intent

    /** Ulasim bilgisini duzenleme ekrani; null ise duzenleme menusu gosterilmez. */
    fun ulasimDuzenle(context: Context): Intent? = null

    /** Yeni sinav olusturma ekrani; null ise menu gosterilmez. */
    fun testOlustur(context: Context): Intent? = null

    /** Detay ekraninin altindaki puanli yorum bolumu; null ise bolum gosterilmez. */
    fun yorumBolumu(tur: KatalogTuru, id: String, ad: String): Fragment? = null
}

/** Hilt ile enjekte edilemeyen yerlerden (uzanti fonksiyonlari) yonlendiriciye erisim. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface YonlendiriciGirisi {
    fun yonlendirici(): Yonlendirici
}

val Context.yonlendirici: Yonlendirici
    get() = EntryPointAccessors.fromApplication(applicationContext, YonlendiriciGirisi::class.java).yonlendirici()

/**
 * Yonlendirici bir hedef verirse ust menuye tek bir oge ekler (yonetici uygulamasindaki
 * "Guncelle", "Test olustur" gibi). onCreateOptionsMenu icinden cagrilir.
 */
fun Activity.menuyeGecisEkle(menu: Menu, baslik: String, hedef: Intent?): Boolean {
    if (hedef == null) return false
    menu.add(baslik).setOnMenuItemClickListener { startActivity(hedef); true }
    return true
}
