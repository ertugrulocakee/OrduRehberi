package com.ocak.firebaseordu.domain.model

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.domain.Hesaplamalar

/** Akista gosterilen bir kullanici deneyimi (Firestore: Post koleksiyonu). */
data class AkisGonderisi(
    val id: String,
    val uid: String,
    val kullaniciAdi: String,
    val kullaniciResmi: String,
    val gorselUrl: String,
    val yorum: String,
    val puan: Float,
    val tekrarYasamakIster: Boolean,
    val deneyimTuru: String,
    val mekanAdi: String,
    val tarihMs: Long,
    val begenenler: List<String>,
    val yorumSayisi: Long,
) {
    fun begendiMi(uid: String?) = uid != null && begenenler.contains(uid)
}

/** Bir gonderiye yazilan yorum (Firestore: Post/{id}/Yorumlar). */
data class GonderiYorumu(
    val id: String,
    val uid: String,
    val kullaniciAdi: String,
    val kullaniciResmi: String,
    val metin: String,
    val tarihMs: Long,
)

/**
 * Uygulamadaki puanlanabilir mekan turleri. Mevcut Firestore yapisiyla birebir eslesir;
 * yeni bir mekan turu eklemek icin buraya bir satir eklemek yeterlidir.
 */
enum class MekanKategorisi(
    private val baslikId: Int,
    val koleksiyon: String,
    val adAlani: String,
    val gorselAlani: String,
    val yorumKoleksiyonu: String,
    val puanAlani: String,
    val deneyimTuru: String,
) {
    GEZI(MR.string.gezilecek_yerler, "GeziMekanlari", "mekanAd", "mekanGorseli", "MekanYorumlari", "mekanPuan", "Gezi Kitabı"),
    RESTORAN(MR.string.restoranlar, "Restorantlar", "restorantAdi", "restorantGorseli", "RestorantYorumlari", "restorantPuan", "Restorant"),
    OTEL(MR.string.oteller, "Oteller", "otelAdi", "otelGorseli", "OtelYorumlari", "otelPuan", "Otel"),
    ISTASYON(MR.string.istasyonlar, "Stations", "stationad", "gorselstation", "IstasyonYorumlari", "istasyonPuan", "İstasyon");

    /** Ekranda gosterilen ad (cihaz diline gore); koleksiyon ve deneyimTuru Firestore'daki degerlerdir, cevrilmez. */
    val baslik: String get() = metin(baslikId)

    companion object {
        fun deneyimTurundenBul(tur: String) = entries.firstOrNull { it.deneyimTuru == tur }
    }
}

/** Kesfet ekranindaki bir mekan ve ondan hesaplanan puan ozeti. */
data class Mekan(
    val id: String,
    val ad: String,
    val gorsel: String,
    val kategori: MekanKategorisi,
    val enlem: Double?,
    val boylam: Double?,
    /** Gecerli puanli yorum sayisi ve puanlarin toplami (sunucu mekan belgesinde tutar). */
    val yorumSayisi: Int,
    val puanToplami: Float,
) {
    val ortalamaPuan get() = Hesaplamalar.ortalama(puanToplami, yorumSayisi)
    val siralamaSkoru get() = Hesaplamalar.siralamaSkoru(puanToplami, yorumSayisi)
    val anahtar get() = "${kategori.name}_$id"
}

/** Profil ekranindaki istatistikler. */
data class ProfilIstatistikleri(
    val paylasimSayisi: Int,
    val alinanBegeni: Int,
    val takipciSayisi: Int,
    val takipEdilenSayisi: Int,
    val farkliDeneyimTuru: Int,
    val ortalamaVerilenPuan: Float,
    /** Yemek, turku, okul... icin yazilan degerlendirme sayisi ve bunlarin aldigi "faydali" oylari. */
    val degerlendirmeSayisi: Int = 0,
    val alinanFaydali: Int = 0,
)

data class Rozet(val baslik: String, val aciklama: String, val kazanildi: Boolean)

/** Kullanicilar/{uid}: herkese acik profil ve takip listeleri. */
data class KullaniciProfili(
    val uid: String,
    val ad: String,
    val resim: String,
    val takipciler: List<String>,
    val takipEdilenler: List<String>,
)
