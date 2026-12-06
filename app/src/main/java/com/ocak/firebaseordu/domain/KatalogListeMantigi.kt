package com.ocak.firebaseordu.domain

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.MetinArama
import com.ocak.ordu.core.domain.model.KatalogOgesi


/** Liste ekranlarinin siralama secenekleri. */
enum class ListeSiralamasi(private val etiketId: Int) {
    VARSAYILAN(MR.string.varsayilan_sira), PUAN(MR.string.en_yuksek_puan),
    YORUM(MR.string.en_cok_yorumlanan), AD(MR.string.a_dan_z_ye);

    val etiket: String get() = metin(etiketId)
}

/** Katalog listelerinde arama ve siralama; Android'e bagimli degildir, birim testleriyle sinanir. */
object KatalogListeMantigi {

    fun uygula(
        liste: List<KatalogOgesi>,
        sorgu: String,
        siralama: ListeSiralamasi,
        ozetler: Map<String, DegerlendirmeOzeti>,
    ): List<KatalogOgesi> {
        val bulunan = liste.filter { MetinArama.iceriyor(it.ad, sorgu) }
        fun ozet(o: KatalogOgesi) = ozetler[Degerlendirmeler.anahtar(o.tur.koleksiyon, o.id)]
        return when (siralama) {
            ListeSiralamasi.VARSAYILAN -> bulunan
            ListeSiralamasi.PUAN -> bulunan.sortedByDescending { Degerlendirmeler.siralamaSkoru(ozet(it)) }
            ListeSiralamasi.YORUM -> bulunan.sortedByDescending { ozet(it)?.adet ?: 0 }
            ListeSiralamasi.AD -> bulunan.sortedBy { MetinArama.normallestir(it.ad) }
        }
    }
}
