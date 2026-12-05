package com.ocak.firebaseordu.domain.model

/**
 * Rehberdeki icerik turleri ve Firestore'daki karsiliklari.
 * [yeniYorumlar]: "Degerlendirmeler" alt koleksiyonunu (1-5 yildiz, faydali oyu) kullanan turler;
 * oteller, restoranlar, gezi yerleri ve istasyonlar eski ziyaretci yorumlarini kullanir.
 */
enum class KatalogTuru(
    val koleksiyon: String,
    val adAlani: String,
    val gorselAlani: String,
    val baslik: String,
    val aramaIpucu: String,
    val yeniYorumlar: Boolean,
) {
    YEMEK("Yemekler", "yemekadi", "yemekgorseli", "Yöresel Lezzetler", "Yemek ara…", true),
    MUZIK("Muzik", "muzikadi", "", "Türküler ve Müzikler", "Türkü / müzik ara…", true),
    ETKINLIK("KulturSanatEtkinlikleri", "etkinlikad", "etkinlikgorsel", "Etkinlikler", "Etkinlik ara…", true),
    TARIM("TarimUrunleri", "tarimurunuturu", "tarimurunugorseli", "Tarım Faaliyetleri", "Tarım ürünü ara…", true),
    HAYVAN("Hayvanlar", "hayvanturu", "hayvangorseli", "Hayvancılık", "Hayvan türü ara…", true),
    MEDYA("Medyalar", "medyaadi", "medyagorseli", "Yerel Medya", "Medya ara…", true),
    SPOR("Spor", "sporadi", "sporgorseli", "Sporcular ve Takımlar", "Spor ara…", true),
    YETKILI("Yetkililer", "yetkiliadi", "yetkiligorseli", "Yetkililer", "Yetkili ara…", true),
    SANAYI("SanayiFirmalari", "sanayiad", "sanayigorsel", "Sanayi Kuruluşları", "Sanayi ara…", true),
    OKUL("Okullar", "okulad", "okulgorsel", "Eğitim Kurumları", "Okul ara…", true),
    OTEL("Oteller", "otelAdi", "otelGorseli", "Oteller", "Otel ara…", false),
    RESTORAN("Restorantlar", "restorantAdi", "restorantGorseli", "Restoranlar", "Restoran ara…", false),
    MEKAN("GeziMekanlari", "mekanAd", "mekanGorseli", "Gezi Kitabı", "Gezilecek yer ara…", false),
    ISTASYON("Stations", "stationad", "gorselstation", "Ulaşım İstasyonları", "İstasyon ara…", false);

    companion object {
        fun bul(ad: String?): KatalogTuru? = entries.firstOrNull { it.name == ad }
        fun koleksiyondan(koleksiyon: String): KatalogTuru? = entries.firstOrNull { it.koleksiyon == koleksiyon }
    }
}

/** Liste satiri. */
data class KatalogOgesi(val tur: KatalogTuru, val id: String, val ad: String, val gorsel: String)

data class Konum(val enlem: Double, val boylam: Double)

/** Bir icerigin tum ayrintilari; her tur kendi alanlarini tasir. */
sealed interface KatalogIcerigi {
    val tur: KatalogTuru
    val id: String
    val ad: String
    val gorsel: String
    val konum: Konum? get() = null
    val telefon: String get() = ""
    val web: String get() = ""
}

data class Yemek(
    override val id: String, override val ad: String, override val gorsel: String,
    val cesit: String, val malzemeler: String, val tarif: String,
) : KatalogIcerigi { override val tur get() = KatalogTuru.YEMEK }

data class Muzik(
    override val id: String, override val ad: String,
    val muzikTuru: String, val seslendiren: String, val dosya: String,
) : KatalogIcerigi {
    override val tur get() = KatalogTuru.MUZIK
    override val gorsel get() = ""
}

data class Etkinlik(
    override val id: String, override val ad: String, override val gorsel: String,
    val alan: String, val baslangic: String, val bitis: String, val aciklama: String, override val konum: Konum?,
) : KatalogIcerigi { override val tur get() = KatalogTuru.ETKINLIK }

data class TarimUrunu(
    override val id: String, override val ad: String, override val gorsel: String, val bakim: String,
) : KatalogIcerigi { override val tur get() = KatalogTuru.TARIM }

data class Hayvan(
    override val id: String, override val ad: String, override val gorsel: String, val bakim: String,
) : KatalogIcerigi { override val tur get() = KatalogTuru.HAYVAN }

data class Medya(
    override val id: String, override val ad: String, override val gorsel: String,
    val medyaTuru: String, val frekans: String, val aciklama: String, override val web: String,
) : KatalogIcerigi { override val tur get() = KatalogTuru.MEDYA }

data class Spor(
    override val id: String, override val ad: String, override val gorsel: String,
    val sporTuru: String, val alan: String, val aciklama: String,
) : KatalogIcerigi { override val tur get() = KatalogTuru.SPOR }

data class Yetkili(
    override val id: String, override val ad: String, override val gorsel: String,
    val universite: String, val bolum: String, val memleket: String, val makam: String,
    val dogumTarihi: String, val gorevBaslangici: String, val aciklama: String,
) : KatalogIcerigi { override val tur get() = KatalogTuru.YETKILI }

data class Sanayi(
    override val id: String, override val ad: String, override val gorsel: String,
    val alan: String, val aciklama: String, override val telefon: String, override val web: String, override val konum: Konum?,
) : KatalogIcerigi { override val tur get() = KatalogTuru.SANAYI }

data class Okul(
    override val id: String, override val ad: String, override val gorsel: String,
    val seviye: String, val okulTuru: String, val aciklama: String,
    override val telefon: String, override val web: String, override val konum: Konum?,
) : KatalogIcerigi { override val tur get() = KatalogTuru.OKUL }

data class Otel(
    override val id: String, override val ad: String, override val gorsel: String,
    val yildiz: String, val aciklama: String, override val telefon: String, override val web: String,
    override val konum: Konum?,
    /** Firestore alan adi -> deger ("Var", "Yok", "Uygun"...). Ornek: otelhavuz -> Var */
    val olanaklar: Map<String, String>,
) : KatalogIcerigi { override val tur get() = KatalogTuru.OTEL }

data class Restoran(
    override val id: String, override val ad: String, override val gorsel: String,
    val restoranTipi: String, val menuGorseli: String, override val telefon: String, val ortalamaTutar: String,
    override val konum: Konum?,
    /** icmekan, dismekan, paketservis... -> "Var" / "Yok" */
    val olanaklar: Map<String, String>,
    /** pazartesi..pazar -> calisma saatleri */
    val saatler: Map<String, String>,
) : KatalogIcerigi { override val tur get() = KatalogTuru.RESTORAN }

data class GeziMekani(
    override val id: String, override val ad: String, override val gorsel: String,
    val mekanTipi: String, val aciklama: String, override val konum: Konum?,
) : KatalogIcerigi { override val tur get() = KatalogTuru.MEKAN }

data class Istasyon(
    override val id: String, override val ad: String, override val gorsel: String,
    val istasyonTipi: String, val kapasite: String, val faaliyetTarihi: String,
    override val telefon: String, override val web: String, override val konum: Konum?,
) : KatalogIcerigi { override val tur get() = KatalogTuru.ISTASYON }

/** Ulasim sayfasindaki bilgi kartlari. */
data class UlasimBilgisi(val id: String, val gorsel: String, val yazi: String)

/** Otel, restoran, gezi yeri ve istasyonlara yazilan ziyaretci yorumu. */
data class ZiyaretciYorumu(
    val id: String,
    val kullaniciUid: String,
    val kullaniciAdi: String,
    val metin: String,
    val puan: String,
    val tarihMs: Long,
)

/** Eski yorum alt koleksiyonlari: Oteller/{id}/OtelYorumlari, alanlar otelYorumu, otelPuan... */
enum class ZiyaretciYorumTuru(val katalog: KatalogTuru, val altKoleksiyon: String, val alanOneki: String) {
    OTEL(KatalogTuru.OTEL, "OtelYorumlari", "otel"),
    RESTORAN(KatalogTuru.RESTORAN, "RestorantYorumlari", "restorant"),
    MEKAN(KatalogTuru.MEKAN, "MekanYorumlari", "mekan"),
    ISTASYON(KatalogTuru.ISTASYON, "IstasyonYorumlari", "istasyon");

    companion object {
        fun bul(ad: String?) = entries.firstOrNull { it.name == ad }
        fun katalogdan(t: KatalogTuru) = entries.firstOrNull { it.katalog == t }
    }
}
