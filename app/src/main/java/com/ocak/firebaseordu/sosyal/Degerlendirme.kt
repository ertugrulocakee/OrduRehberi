package com.ocak.firebaseordu.sosyal

/** Bir icerige (yemek, turku, okul, etkinlik...) yazilmis yorum + 1-5 yildiz puan. */
data class Degerlendirme(
    val uid: String,
    val ad: String,
    val resim: String,
    val metin: String,
    val puan: Int,
    val tarihMs: Long,
)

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
        5 -> "Mükemmel"
        4 -> "Çok iyi"
        3 -> "Ortalama"
        2 -> "Zayıf"
        1 -> "Berbat"
        else -> ""
    }

    /** Gonderilmeden once formu dogrular; sorun varsa kullaniciya gosterilecek mesaji dondurur. */
    fun dogrula(metin: String, puan: Int): String? = when {
        puan !in 1..5 -> "Lütfen yıldızlarla bir puan verin"
        metin.isBlank() -> "Lütfen birkaç kelimeyle deneyimini yaz"
        metin.trim().length > EN_FAZLA_KARAKTER -> "Yorum en fazla $EN_FAZLA_KARAKTER karakter olabilir"
        else -> null
    }

    /** Kullanicinin kendi yorumu en ustte, digerleri yeniden eskiye. */
    fun sirala(liste: List<Degerlendirme>, benimUid: String?): List<Degerlendirme> =
        liste.sortedWith(compareByDescending<Degerlendirme> { it.uid == benimUid }.thenByDescending { it.tarihMs })
}
