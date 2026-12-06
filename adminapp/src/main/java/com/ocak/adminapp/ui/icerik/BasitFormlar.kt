package com.ocak.adminapp.ui.icerik

import com.ocak.adminapp.databinding.ActivityGeziMekaniOlusturBinding
import com.ocak.adminapp.databinding.ActivityHayvanOlusturBinding
import com.ocak.adminapp.databinding.ActivityIstasyonOlusturBinding
import com.ocak.adminapp.databinding.ActivityKulturelSanatOlusturBinding
import com.ocak.adminapp.databinding.ActivityMuzikEkleBinding
import com.ocak.adminapp.databinding.ActivitySanayiOlusturBinding
import com.ocak.adminapp.databinding.ActivityTarimUrunuOlusturBinding
import com.ocak.adminapp.databinding.ActivityYemekOlusturBinding
import com.ocak.adminapp.databinding.ActivityYetkiliOlusturBinding
import com.ocak.ordu.core.domain.model.KatalogTuru

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint

/*
 * Yalnizca metin alanlari, bir gorsel ve (gerekiyorsa) tarih/konum isteyen formlar.
 * Alan adlari ziyaretci uygulamasinin okudugu Firestore alanlaridir.
 */

@AndroidEntryPoint
class YemekOlusturActivity : IcerikOlusturActivity(KatalogTuru.YEMEK) {
    private lateinit var b: ActivityYemekOlusturBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityYemekOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        gorselSecici("yemekgorseli", b.yemekResmiOlustur)
        kaydetButonu(b.yemekOlusturButonu)
        durumuBagla()
    }

    override fun alanlar() = mapOf(
        "yemekadi" to b.yemekAdiOlustur.text.toString().trim(),
        "yemekturu" to b.yemekTuruOlustur.text.toString().trim(),
        "yemekmalzemesi" to b.yemekMalzemesiOlustur.text.toString().trim(),
        "yemektarifi" to b.yemekTarifiOlustur.text.toString().trim(),
    )
}

@AndroidEntryPoint
class HayvanIsiOlusturActivity : IcerikOlusturActivity(KatalogTuru.HAYVAN) {
    private lateinit var b: ActivityHayvanOlusturBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityHayvanOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        gorselSecici("hayvangorseli", b.hayvanResmiOlustur)
        kaydetButonu(b.hayvanOlusturButonu)
        durumuBagla()
    }

    override fun alanlar() = mapOf(
        "hayvanturu" to b.hayvanTuruOlustur.text.toString().trim(),
        "hayvanbakimi" to b.hayvanBakimiOlustur.text.toString().trim(),
    )
}

@AndroidEntryPoint
class TarimUrunuOlusturActivity : IcerikOlusturActivity(KatalogTuru.TARIM) {
    private lateinit var b: ActivityTarimUrunuOlusturBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTarimUrunuOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        gorselSecici("tarimurunugorseli", b.tarimUrunuResmiOlustur)
        kaydetButonu(b.tarimUrunuOlusturButonu)
        durumuBagla()
    }

    override fun alanlar() = mapOf(
        "tarimurunuturu" to b.tarimTuruOlustur.text.toString().trim(),
        "tarimurunubakimi" to b.tarimBakimiOlustur.text.toString().trim(),
    )
}

@AndroidEntryPoint
class YetkiliOlusturActivity : IcerikOlusturActivity(KatalogTuru.YETKILI) {
    private lateinit var b: ActivityYetkiliOlusturBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityYetkiliOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        gorselSecici("yetkiligorseli", b.yetkiliResmiOlustur)
        tarihSecici("yetkilidogumtarihi", b.yetkiliDogumTarihiOlustur) { "Doğum: $it" }
        tarihSecici("yetkiligorevbaslangic", b.yetkiliGoreveBaslangicOlustur) { "Göreve başlangıç: $it" }
        kaydetButonu(b.yetkiliOlusturButonu)
        durumuBagla()
    }

    override fun alanlar() = mapOf(
        "yetkiliadi" to b.yetkiliAdSoyadOlustur.text.toString().trim(),
        "yetkiliuniversite" to b.yetkiliUniversiteOlustur.text.toString().trim(),
        "yetkilibolum" to b.yetkiliBolumOlustur.text.toString().trim(),
        "yetkilimakam" to b.yetkiliMakamOlustur.text.toString().trim(),
        "yetkilimemleket" to b.yetkiliNereliOlustur.text.toString().trim(),
        "yetkiliaciklama" to b.yetkiliAciklamaOlustur.text.toString().trim(),
        "yetkilidogumtarihi" to secim("yetkilidogumtarihi"),
        "yetkiligorevbaslangic" to secim("yetkiligorevbaslangic"),
    )
}

@AndroidEntryPoint
class MuzikEkleActivity : IcerikOlusturActivity(KatalogTuru.MUZIK) {
    private lateinit var b: ActivityMuzikEkleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMuzikEkleBinding.inflate(layoutInflater)
        setContentView(b.root)
        dosyaSecici("muzikdosyasi", b.parcaMuzikOlustur, "audio/*")
        kaydetButonu(b.muzikOlusturButonu)
        durumuBagla()
    }

    override fun alanlar() = mapOf(
        "muzikadi" to b.parcaAdiOlustur.text.toString().trim(),
        "muzikturu" to b.parcaTuruOlustur.text.toString().trim(),
        "muzikseslendiren" to b.parcaSeslendirenOlustur.text.toString().trim(),
    )
}

@AndroidEntryPoint
class EtkinlikOlusturActivity : IcerikOlusturActivity(KatalogTuru.ETKINLIK) {
    private lateinit var b: ActivityKulturelSanatOlusturBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityKulturelSanatOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        gorselSecici("etkinlikgorsel", b.kulturelSanatResmiOlustur)
        tarihSecici("etkinlikbaslangic", b.etkinlikBaslangicTarihiOlusturButonu) { "Başlangıç: $it" }
        tarihSecici("etkinlikbitis", b.etkinlikBitisTarihiOlusturButonu) { "Bitiş: $it" }
        kaydetButonu(b.etkinlikOlusturButonu)
        durumuBagla()
    }

    override fun alanlar() = mapOf(
        "etkinlikad" to b.kulturelSanatAdiOlustur.text.toString().trim(),
        "etkinlikalani" to b.kulturelSanatTuruOlustur.text.toString().trim(),
        "etkinlikaciklama" to b.kulturelSanatAciklamaOlustur.text.toString().trim(),
        "etkinlikbaslangic" to secim("etkinlikbaslangic"),
        "etkinlikbitis" to secim("etkinlikbitis"),
    )
}

@AndroidEntryPoint
class SanayiOlusturActivity : IcerikOlusturActivity(KatalogTuru.SANAYI) {
    private lateinit var b: ActivitySanayiOlusturBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySanayiOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        gorselSecici("sanayigorsel", b.sanayiResmiOlustur)
        kaydetButonu(b.sanayiOlusturButonu)
        durumuBagla()
    }

    override fun alanlar() = mapOf(
        "sanayiad" to b.sanayiAdiOlustur.text.toString().trim(),
        "sanayialani" to b.sanayiTuruOlustur.text.toString().trim(),
        "sanayitelefon" to b.sanayiTelefonOlustur.text.toString().trim(),
        "sanayiWeb" to b.sanayiWebOlustur.text.toString().trim(),
        "sanayiaciklama" to b.sanayiAciklamaOlustur.text.toString().trim(),
    )
}

@AndroidEntryPoint
class GeziMekaniOlusturActivity : IcerikOlusturActivity(KatalogTuru.MEKAN) {
    private lateinit var b: ActivityGeziMekaniOlusturBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityGeziMekaniOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        gorselSecici("mekanGorseli", b.geziMekaniEkleResim)
        kaydetButonu(b.geziMekaniEkleButonu)
        durumuBagla()
    }

    override fun alanlar() = mapOf(
        "mekanAd" to b.geziMekaniEkleAd.text.toString().trim(),
        "mekanTipi" to b.geziMekaniEkleNitelik.text.toString().trim(),
        "mekanAciklama" to b.geziMekaniEkleAciklama.text.toString().trim(),
    )
}

@AndroidEntryPoint
class IstasyonOlusturActivity : IcerikOlusturActivity(KatalogTuru.ISTASYON) {
    private lateinit var b: ActivityIstasyonOlusturBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityIstasyonOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        gorselSecici("gorselstation", b.istasyongorsel)
        tarihSecici("faaliyettarihi", b.faaliyetgun) { "Faaliyete başlangıç: $it" }
        kaydetButonu(b.istasyonEkleButon)
        durumuBagla()
    }

    override fun alanlar() = mapOf(
        "stationad" to b.istasyonadi.text.toString().trim(),
        "istasyonTipi" to b.istasyontipi.text.toString().trim(),
        "stationkapasite" to b.istasyonKapasite.text.toString().trim(),
        "istasyonTelefonu" to b.istasyonTelefonu.text.toString().trim(),
        "istasyonWeb" to b.istasyonOlusturWeb.text.toString().trim(),
        "faaliyettarihi" to secim("faaliyettarihi"),
    )
}
