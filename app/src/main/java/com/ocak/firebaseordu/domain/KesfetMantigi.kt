package com.ocak.firebaseordu.domain

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.domain.model.Mekan
import com.ocak.firebaseordu.domain.model.MekanKategorisi
import com.ocak.ordu.core.domain.MetinArama

enum class Siralama(private val baslikId: Int) {
    EN_IYI(MR.string.en_yuksek_puan_2),
    EN_COK_YORUM(MR.string.en_cok_yorumlanan_2),
    YAKINIMDA(MR.string.yakinimda),
    ALFABETIK(MR.string.a_dan_z_ye);

    val baslik: String get() = metin(baslikId)
}

/** Kesfet ekraninin filtreleme ve siralama kurallari (Android'den bagimsiz, test edilebilir). */
object KesfetMantigi {

    fun uygula(
        mekanlar: List<Mekan>,
        kategori: MekanKategorisi?,
        sorgu: String,
        siralama: Siralama,
        konum: Pair<Double, Double>?,
    ): List<Mekan> {
        val anahtar = MetinArama.normallestir(sorgu.trim())
        val filtreli = mekanlar.filter { m ->
            (kategori == null || m.kategori == kategori) &&
                (anahtar.isEmpty() || MetinArama.normallestir(m.ad).contains(anahtar))
        }
        val alfabe = compareBy<Mekan> { MetinArama.normallestir(it.ad) }
        return when (siralama) {
            Siralama.EN_IYI -> filtreli.sortedWith(
                compareByDescending<Mekan> { it.siralamaSkoru }.thenByDescending { it.yorumSayisi }.then(alfabe)
            )
            Siralama.EN_COK_YORUM -> filtreli.sortedWith(
                compareByDescending<Mekan> { it.yorumSayisi }.thenByDescending { it.ortalamaPuan }.then(alfabe)
            )
            Siralama.ALFABETIK -> filtreli.sortedWith(alfabe)
            Siralama.YAKINIMDA -> if (konum == null) filtreli.sortedWith(alfabe) else filtreli.sortedWith(
                compareBy<Mekan> { mesafe(it, konum) ?: Double.MAX_VALUE }.then(alfabe)
            )
        }
    }

    /** Vitrin: en az bir yorumu olan, siralama skoru en yuksek mekanlar. */
    fun enIyiler(mekanlar: List<Mekan>, kategori: MekanKategorisi?, adet: Int = 10): List<Mekan> =
        mekanlar.filter { it.yorumSayisi > 0 && (kategori == null || it.kategori == kategori) }
            .sortedByDescending { it.siralamaSkoru }
            .take(adet)

    fun mesafe(m: Mekan, konum: Pair<Double, Double>?): Double? {
        if (konum == null || m.enlem == null || m.boylam == null) return null
        return Hesaplamalar.mesafeKm(konum.first, konum.second, m.enlem, m.boylam)
    }
}
