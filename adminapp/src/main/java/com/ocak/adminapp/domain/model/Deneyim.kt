package com.ocak.adminapp.domain.model

/** Ziyaretcilerin paylastigi deneyim (Post koleksiyonu). */
data class Deneyim(
    val id: String,
    val uid: String,
    val kullaniciAdi: String,
    val kullaniciResmi: String,
    val gorselUrl: String,
    val yorum: String,
    val puan: String,
    /** "Bu deneyimi tekrar yasamak isterim." gibi. */
    val onay: String,
    val deneyimTuru: String,
    val tarihMs: Long,
)

/** Ana ekrandaki sekmeler; [deger] Post.deneyimTuru alanindaki metindir (null: hepsi). */
enum class DeneyimSekmesi(val baslik: String, val deger: String?) {
    HEPSI("Hepsi", null),
    GEZI("Gezi", "Gezi Kitabı"),
    YEMEK("Yemek", "Restorant"),
    KONAKLAMA("Konaklama", "Otel"),
    ULASIM("Ulaşım", "İstasyon"),
}
