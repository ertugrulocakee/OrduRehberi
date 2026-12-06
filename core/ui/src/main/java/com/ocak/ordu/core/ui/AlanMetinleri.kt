package com.ocak.ordu.core.ui

import com.ocak.ordu.core.domain.model.KatalogTuru

/*
 * core:domain saf Kotlin oldugu icin kaynaklara erisemez; oradaki Turkce adlar Firestore ve yonetici
 * uygulamasi icin kalir. Ekranlar bu fonksiyonlarla cihaz dilindeki karsiliklarini gosterir.
 */

/** Liste basligi (orn. "Yöresel Lezzetler"). */
val KatalogTuru.baslikMetni: String get() = metin(when (this) {
    KatalogTuru.YEMEK -> R.string.yoresel_lezzetler
    KatalogTuru.MUZIK -> R.string.turkuler_ve_muzikler
    KatalogTuru.ETKINLIK -> R.string.etkinlikler
    KatalogTuru.TARIM -> R.string.tarim_faaliyetleri
    KatalogTuru.HAYVAN -> R.string.hayvancilik
    KatalogTuru.MEDYA -> R.string.yerel_medya
    KatalogTuru.SPOR -> R.string.sporcular_ve_takimlar
    KatalogTuru.YETKILI -> R.string.yetkililer_2
    KatalogTuru.SANAYI -> R.string.sanayi_kuruluslari
    KatalogTuru.OKUL -> R.string.egitim_kurumlari
    KatalogTuru.OTEL -> R.string.oteller
    KatalogTuru.RESTORAN -> R.string.restoranlar
    KatalogTuru.MEKAN -> R.string.gezi_kitabi
    KatalogTuru.ISTASYON -> R.string.ulasim_istasyonlari
})

/** Arama kutusundaki ipucu (orn. "Yemek ara…"). */
val KatalogTuru.aramaIpucuMetni: String get() = metin(when (this) {
    KatalogTuru.YEMEK -> R.string.yemek_ara
    KatalogTuru.MUZIK -> R.string.turku_muzik_ara
    KatalogTuru.ETKINLIK -> R.string.etkinlik_ara
    KatalogTuru.TARIM -> R.string.tarim_urunu_ara
    KatalogTuru.HAYVAN -> R.string.hayvan_turu_ara
    KatalogTuru.MEDYA -> R.string.medya_ara
    KatalogTuru.SPOR -> R.string.spor_ara
    KatalogTuru.YETKILI -> R.string.yetkili_ara
    KatalogTuru.SANAYI -> R.string.sanayi_ara
    KatalogTuru.OKUL -> R.string.okul_ara
    KatalogTuru.OTEL -> R.string.otel_ara
    KatalogTuru.RESTORAN -> R.string.restoran_ara
    KatalogTuru.MEKAN -> R.string.gezilecek_yer_ara
    KatalogTuru.ISTASYON -> R.string.istasyon_ara
})

/** Ordu bilgi yarismasi sonucundaki unvan; esikler Sinav.unvan ile aynidir. */
fun sinavUnvani(puan: Int): String = metin(when {
    puan >= 90 -> R.string.sen_tam_bir_ordulusun
    puan >= 70 -> R.string.ordu_yu_cok_iyi_taniyorsun
    puan >= 40 -> R.string.fena_degil_biraz_daha_gezmelisin
    else -> R.string.ordu_seni_bekliyor_kesfe_cik
})
