package com.ocak.firebaseordu.domain.model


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
            BildirimTuru.BEGENI -> "$ad paylaşımını beğendi"
            BildirimTuru.YORUM -> "$ad paylaşımına yorum yaptı" + if (metin.isBlank()) "" else ": \"$metin\""
            BildirimTuru.TAKIP -> "$ad seni takip etmeye başladı"
            BildirimTuru.FAYDALI -> "$ad yorumunu faydalı buldu" + if (metin.isBlank()) "" else " ($metin)"
        }
}
