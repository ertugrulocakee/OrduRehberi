package com.ocak.firebaseordu.domain.model

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR


enum class BildirimTuru(val kod: String) {
    BEGENI("begeni"), YORUM("yorum"), TAKIP("takip"), FAYDALI("faydali");

    companion object {
        fun bul(kod: String?) = entries.firstOrNull { it.kod == kod }
    }
}

data class Bildirim(
    val id: String,
    val tur: BildirimTuru,
    val kimden: String,
    val ad: String,
    val resim: String,
    val metin: String,
    /** Dokununca acilacak yer: gonderi id'si, "Koleksiyon/belgeId" ya da kullanici uid'si. */
    val hedef: String,
    val tarihMs: Long,
    val okundu: Boolean,
) {
    /** Listede gosterilecek cumle. */
    val cumle: String
        get() = when (tur) {
            BildirimTuru.BEGENI -> metin(MR.string.paylasimini_begendi, ad)
            BildirimTuru.YORUM -> metin(MR.string.paylasimina_yorum_yapti, ad) + if (metin.isBlank()) "" else ": \"$metin\""
            BildirimTuru.TAKIP -> metin(MR.string.seni_takip_etmeye_basladi, ad)
            BildirimTuru.FAYDALI -> metin(MR.string.yorumunu_faydali_buldu, ad) + if (metin.isBlank()) "" else " ($metin)"
        }
}
