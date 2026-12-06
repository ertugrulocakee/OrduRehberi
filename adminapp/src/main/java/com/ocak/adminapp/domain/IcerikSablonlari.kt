package com.ocak.adminapp.domain

import com.ocak.adminapp.domain.model.KatalogTuru

/** Bir icerikle birlikte yuklenen dosya: Firestore alani ve Storage klasoru. */
data class DosyaAlani(val alan: String, val klasor: String, val gorsel: Boolean = true)

/** Yeni icerik eklerken gereken dosyalar ve konum; ziyaretci uygulamasinin okudugu alan adlariyla birebir. */
data class IcerikSablonu(val tur: KatalogTuru, val dosyalar: List<DosyaAlani>, val konumGerekli: Boolean) {
    fun dosya(alan: String) = dosyalar.first { it.alan == alan }
}

object IcerikSablonlari {
    private fun gorsel(tur: KatalogTuru, klasor: String, konum: Boolean = false) =
        IcerikSablonu(tur, listOf(DosyaAlani(tur.gorselAlani, klasor)), konum)

    private val SABLONLAR = listOf(
        gorsel(KatalogTuru.YEMEK, "yemekgorselleri"),
        IcerikSablonu(KatalogTuru.MUZIK, listOf(DosyaAlani("muzikdosyasi", "Muzikler", gorsel = false)), false),
        gorsel(KatalogTuru.ETKINLIK, "etkinlikGorselleri", konum = true),
        gorsel(KatalogTuru.TARIM, "tarimurungorselleri"),
        gorsel(KatalogTuru.HAYVAN, "hayvangorselleri"),
        gorsel(KatalogTuru.MEDYA, "medyagorselleri"),
        gorsel(KatalogTuru.SPOR, "sporgorselleri"),
        gorsel(KatalogTuru.YETKILI, "yetkiligorselleri"),
        gorsel(KatalogTuru.SANAYI, "sanayiGorselleri", konum = true),
        gorsel(KatalogTuru.OKUL, "okulGorselleri", konum = true),
        gorsel(KatalogTuru.OTEL, "OtelGorselleri", konum = true),
        IcerikSablonu(KatalogTuru.RESTORAN, listOf(
            DosyaAlani("restorantGorseli", "RestorantGorselleri"),
            DosyaAlani("menuGorseli", "MenuGorselleri"),
        ), true),
        gorsel(KatalogTuru.MEKAN, "MekanGorselleri", konum = true),
        gorsel(KatalogTuru.ISTASYON, "stationimages", konum = true),
    ).associateBy { it.tur }

    fun sablon(tur: KatalogTuru): IcerikSablonu = SABLONLAR.getValue(tur)

    /**
     * Kaydetmeden once eksigi bildirir (null: eksik yok). Metin alanlari bos olamaz
     * ([istegeBagli] haric); her dosya secilmis, konum gerekiyorsa isaretlenmis olmali.
     */
    fun eksik(
        sablon: IcerikSablonu,
        alanlar: Map<String, Any>,
        secilenDosyalar: Set<String>,
        konumVar: Boolean,
        istegeBagli: Set<String> = emptySet(),
    ): Eksik? = when {
        alanlar.any { (k, v) -> k !in istegeBagli && v is String && v.isBlank() } -> Eksik.ALAN
        sablon.dosyalar.any { it.alan !in secilenDosyalar } ->
            if (sablon.dosyalar.all { it.gorsel }) Eksik.GORSEL else Eksik.DOSYA
        sablon.konumGerekli && !konumVar -> Eksik.KONUM
        else -> null
    }

    enum class Eksik(val mesaj: String) {
        ALAN("Lütfen tüm alanları doldurun"),
        GORSEL("Lütfen görsel seçin"),
        DOSYA("Lütfen dosyayı seçin"),
        KONUM("Haritada konumu işaretleyin"),
    }
}

/** Formlardaki tarih / saat / frekans metinleri; ziyaretci uygulamasi bunlari oldugu gibi gosterir. */
object IcerikBicimleri {
    /** DatePicker ayi 0'dan baslar; eski kayitlardaki gibi gun/ay/yil. */
    fun tarih(yil: Int, ay0: Int, gun: Int) = "$gun/${ay0 + 1}/$yil"

    fun saat(saat: Int, dakika: Int) = "%02d:%02d".format(saat, dakika)

    /** Restoran calisma saatleri; kapali gunler "-" ile tutulur. */
    fun calismaSaati(baslangic: String, bitis: String) =
        if (baslangic == KAPALI || bitis == KAPALI) "Kapalı" else "Başlangıç:$baslangic Bitiş:$bitis"

    const val KAPALI = "-"

    fun tvFrekansi(frekans: String, sr: String, fec: String, polarizasyon: String): String =
        if (listOf(frekans, sr, fec, polarizasyon).any { it.isBlank() }) "" else "Frekans: $frekans SR: $sr $fec $polarizasyon"

    fun radyoFrekansi(frekans: String) = if (frekans.isBlank()) "" else "Frekans: $frekans"

    /** Var / yok cumlesi: "Otelde havuz bulunmaktadır." gibi. */
    fun olanak(var_: Boolean, varsa: String, yoksa: String) = if (var_) varsa else yoksa
}

/** Mesajlarda kullanilan tekil ad: "Otel eklendi", "Otel silindi". */
val KatalogTuru.tekil: String
    get() = when (this) {
        KatalogTuru.YEMEK -> "Yemek"
        KatalogTuru.MUZIK -> "Türkü"
        KatalogTuru.ETKINLIK -> "Etkinlik"
        KatalogTuru.TARIM -> "Tarım ürünü"
        KatalogTuru.HAYVAN -> "Hayvan türü"
        KatalogTuru.MEDYA -> "Medya kuruluşu"
        KatalogTuru.SPOR -> "Spor kaydı"
        KatalogTuru.YETKILI -> "Yetkili"
        KatalogTuru.SANAYI -> "Sanayi kuruluşu"
        KatalogTuru.OKUL -> "Okul"
        KatalogTuru.OTEL -> "Otel"
        KatalogTuru.RESTORAN -> "Restoran"
        KatalogTuru.MEKAN -> "Gezi yeri"
        KatalogTuru.ISTASYON -> "İstasyon"
    }
