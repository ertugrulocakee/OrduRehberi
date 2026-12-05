package com.ocak.firebaseordu.ui.ortak

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.ui.katalog.EtkinlikDetayiActivity
import com.ocak.firebaseordu.ui.katalog.HayvanIsiDetayiActivity
import com.ocak.firebaseordu.ui.katalog.MedyaDetayiActivity
import com.ocak.firebaseordu.ui.katalog.MuzikDetayiActivity
import com.ocak.firebaseordu.ui.katalog.OkulDetayiActivity
import com.ocak.firebaseordu.ui.katalog.SanayiDetayiActivity
import com.ocak.firebaseordu.ui.katalog.SporDetayiActivity
import com.ocak.firebaseordu.ui.katalog.TarimUrunuDetayiActivity
import com.ocak.firebaseordu.ui.katalog.YemekDetayiActivity
import com.ocak.firebaseordu.ui.katalog.YetkiliDetayiActivity
import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes

/** Yorum/puan verilebilen icerik turleri: Firestore koleksiyonu, ad alani ve detay ekrani. */
enum class IcerikTuru(
    val koleksiyon: String,
    val adAlani: String,
    val gorselAlani: String,
    val etiket: String,
    @DrawableRes val ikon: Int,
    @ColorRes val renk: Int,
    val detay: Class<out Activity>,
) {
    YEMEK("Yemekler", "yemekadi", "yemekgorseli", "Yöresel lezzet", R.drawable.ic_k_yemek, R.color.kategori_findik, YemekDetayiActivity::class.java),
    MUZIK("Muzik", "muzikadi", "muzikgorseli", "Türkü", R.drawable.ic_k_muzik, R.color.kategori_mor, MuzikDetayiActivity::class.java),
    ETKINLIK("KulturSanatEtkinlikleri", "etkinlikad", "etkinlikgorsel", "Kültür & sanat", R.drawable.ic_k_etkinlik, R.color.kategori_kirmizi, EtkinlikDetayiActivity::class.java),
    TARIM("TarimUrunleri", "tarimurunuturu", "tarimurunugorseli", "Tarım ürünü", R.drawable.ic_k_tarim, R.color.kategori_yesil, TarimUrunuDetayiActivity::class.java),
    HAYVAN("Hayvanlar", "hayvanturu", "hayvangorseli", "Hayvancılık", R.drawable.ic_k_hayvan, R.color.kategori_yesil, HayvanIsiDetayiActivity::class.java),
    MEDYA("Medyalar", "medyaadi", "medyagorseli", "Medya", R.drawable.ic_k_medya, R.color.kategori_mavi, MedyaDetayiActivity::class.java),
    SPOR("Spor", "sporadi", "sporgorseli", "Spor", R.drawable.ic_k_spor, R.color.kategori_deniz, SporDetayiActivity::class.java),
    YETKILI("Yetkililer", "yetkiliadi", "yetkiligorseli", "Yetkili", R.drawable.ic_k_yetkili, R.color.kategori_mavi, YetkiliDetayiActivity::class.java),
    SANAYI("SanayiFirmalari", "sanayiad", "sanayigorsel", "Sanayi", R.drawable.ic_k_sanayi, R.color.kategori_sari, SanayiDetayiActivity::class.java),
    OKUL("Okullar", "okulad", "okulgorsel", "Okul", R.drawable.ic_k_egitim, R.color.kategori_deniz, OkulDetayiActivity::class.java);

    fun detayiAc(context: Context, ad: String, belgeId: String) {
        context.startActivity(Intent(context, detay).putExtra("ad", ad).putExtra("id", belgeId))
    }

    companion object {
        val KOLEKSIYONLAR = entries.map { it.koleksiyon }
        fun bul(koleksiyon: String) = entries.firstOrNull { it.koleksiyon == koleksiyon }
    }
}
