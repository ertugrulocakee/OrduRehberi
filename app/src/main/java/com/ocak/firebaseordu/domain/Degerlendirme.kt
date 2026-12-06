package com.ocak.firebaseordu.domain

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

/** Bir icerige (yemek, turku, okul, etkinlik...) yazilmis yorum + 1-5 yildiz puan. */
data class Degerlendirme(
    val uid: String,
    val ad: String,
    val resim: String,
    val metin: String,
    val puan: Int,
    val tarihMs: Long,
    /** Yoruma eklenmis fotografin adresi; yoksa bos. */
    val foto: String = "",
    /** Yorumu "faydali" bulan kullanicilarin uid'leri. */
    val faydali: List<String> = emptyList(),
    /** Yorumun ait oldugu icerik (koleksiyon toplu okunurken doldurulur). */
    val koleksiyon: String = "",
    val belgeId: String = "",
    val icerikAdi: String = "",
) {
    val faydaliSayisi get() = faydali.size
    fun faydaliBulduMu(uid: String?) = uid != null && uid in faydali
}

/** Ortalama puan, toplam adet ve 1..5 yildiz dagilimi. */
data class DegerlendirmeOzeti(
    val ortalama: Float,
    val adet: Int,
    /** dagilim[0] = 1 yildiz sayisi ... dagilim[4] = 5 yildiz sayisi */
    val dagilim: List<Int>,
) {
    /** Bir yildiz seviyesinin (1..5) tum degerlendirmeler icindeki orani (0..100). */
    fun yuzde(yildiz: Int): Int = if (adet == 0) 0 else Math.round(dagilim[yildiz - 1] * 100f / adet)

    companion object {
        val BOS = DegerlendirmeOzeti(0f, 0, List(5) { 0 })
    }
}

/** "Toplulugun favorileri" vitrinindeki bir icerik. */
data class SevilenIcerik(val koleksiyon: String, val belgeId: String, val ad: String, val ozet: DegerlendirmeOzeti)

object Degerlendirmeler {

    const val EN_FAZLA_KARAKTER = 500

    fun ozetle(liste: List<Degerlendirme>): DegerlendirmeOzeti {
        val gecerli = liste.filter { it.puan in 1..5 }
        if (gecerli.isEmpty()) return DegerlendirmeOzeti.BOS
        val dagilim = (1..5).map { y -> gecerli.count { it.puan == y } }
        return DegerlendirmeOzeti(gecerli.sumOf { it.puan }.toFloat() / gecerli.size, gecerli.size, dagilim)
    }

    /** Puan icin kisa bir Turkce nitelendirme (TripAdvisor tarzi). */
    fun puanEtiketi(puan: Int): String = when (puan) {
        5 -> metin(MR.string.mukemmel)
        4 -> metin(MR.string.cok_iyi)
        3 -> metin(MR.string.ortalama)
        2 -> metin(MR.string.zayif)
        1 -> metin(MR.string.berbat)
        else -> ""
    }

    /** Gonderilmeden once formu dogrular; sorun varsa kullaniciya gosterilecek mesaji dondurur. */
    fun dogrula(metin: String, puan: Int): String? = when {
        puan !in 1..5 -> metin(MR.string.lutfen_yildizlarla_bir_puan_verin)
        metin.isBlank() -> metin(MR.string.lutfen_birkac_kelimeyle_deneyimini)
        metin.trim().length > EN_FAZLA_KARAKTER -> metin(MR.string.yorum_en_fazla_karakter_olabilir, EN_FAZLA_KARAKTER)
        else -> null
    }

    /** Bayes ortalamasi: az yorumla tam puan alan icerik, cok yorumla yuksek puan alani gecemez. */
    fun siralamaSkoru(ozet: DegerlendirmeOzeti?): Float =
        if (ozet == null || ozet.adet == 0) 0f else (3.5f * 3 + ozet.ortalama * ozet.adet) / (3 + ozet.adet)

    /** Liste satirlarindaki rozet: "★ 4,3 (12)"; puan yoksa null. */
    fun rozetMetni(ozet: DegerlendirmeOzeti?): String? =
        if (ozet == null || ozet.adet == 0) null
        else "★ " + String.format(java.util.Locale("tr", "TR"), "%.1f", ozet.ortalama) + " (${ozet.adet})"

    /** Toplu okunan yorumlari "Koleksiyon/belgeId" anahtariyla ozetler. */
    fun icerikOzetleri(liste: List<Degerlendirme>): Map<String, DegerlendirmeOzeti> =
        liste.groupBy { anahtar(it.koleksiyon, it.belgeId) }.mapValues { ozetle(it.value) }

    fun anahtar(koleksiyon: String, belgeId: String) = "$koleksiyon/$belgeId"

    /** Tum turlerden en sevilen icerikler (Bayes skoruna gore); adi bilinmeyenler atlanir. */
    fun enSevilenler(liste: List<Degerlendirme>, adet: Int = 10): List<SevilenIcerik> =
        liste.filter { it.koleksiyon.isNotBlank() && it.belgeId.isNotBlank() }
            .groupBy { anahtar(it.koleksiyon, it.belgeId) }
            .mapNotNull { (_, grup) ->
                val ad = grup.sortedByDescending { it.tarihMs }.firstOrNull { it.icerikAdi.isNotBlank() }?.icerikAdi
                    ?: return@mapNotNull null
                val ozet = ozetle(grup)
                if (ozet.adet == 0) null else SevilenIcerik(grup[0].koleksiyon, grup[0].belgeId, ad, ozet)
            }
            .sortedWith(compareByDescending<SevilenIcerik> { siralamaSkoru(it.ozet) }.thenByDescending { it.ozet.adet })
            .take(adet)

    /** Kullanicinin kendi yorumu en ustte, digerleri yeniden eskiye. */
    fun sirala(liste: List<Degerlendirme>, benimUid: String?): List<Degerlendirme> =
        liste.sortedWith(compareByDescending<Degerlendirme> { it.uid == benimUid }.thenByDescending { it.tarihMs })

    /** "En faydali" siralamasi: kendi yorumu ustte, sonra faydali oyu, esitlikte yeni olan. */
    fun faydaliyaGoreSirala(liste: List<Degerlendirme>, benimUid: String?): List<Degerlendirme> =
        liste.sortedWith(
            compareByDescending<Degerlendirme> { it.uid == benimUid }
                .thenByDescending { it.faydaliSayisi }.thenByDescending { it.tarihMs }
        )
}
