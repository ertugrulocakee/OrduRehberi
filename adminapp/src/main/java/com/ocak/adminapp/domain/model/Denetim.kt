package com.ocak.adminapp.domain.model

/**
 * Denetim listesindeki bir kayit: ya kullanicinin sikayet ettigi bir yorum ([sikayetId] dolu)
 * ya da son degerlendirmelerden biri. Yorum, Koleksiyon/{belgeId}/Degerlendirmeler/{yorumUid} adresindedir.
 */
data class DenetimKaydi(
    val koleksiyon: String,
    val belgeId: String,
    val yorumUid: String,
    val ad: String,
    val metin: String,
    val icerikAdi: String,
    val puan: Int,
    val tarihMs: Long,
    val sikayetId: String? = null,
    val sebep: String = "",
) {
    val sikayet get() = sikayetId != null

    /** Ayni yoruma ait kayit mi (ayni yorum icin birden cok sikayet olabilir). */
    fun ayniYorum(d: DenetimKaydi) = koleksiyon == d.koleksiyon && belgeId == d.belgeId && yorumUid == d.yorumUid
}

/** Orduspor fiksturundeki mac. Skor girilmediyse goller null. */
data class Mac(
    val id: String,
    val rakip: String,
    val lig: String,
    val stat: String,
    val icSaha: Boolean,
    val tarihMs: Long,
    val ordusporGol: Long?,
    val rakipGol: Long?,
) {
    val skorMetni: String
        get() = if (ordusporGol != null && rakipGol != null) {
            if (icSaha) "Orduspor $ordusporGol - $rakipGol $rakip" else "$rakip $rakipGol - $ordusporGol Orduspor"
        } else {
            if (icSaha) "Orduspor - $rakip" else "$rakip - Orduspor"
        }
}
