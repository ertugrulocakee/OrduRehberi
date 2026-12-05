package com.ocak.firebaseordu.domain

import com.ocak.firebaseordu.domain.model.Mekan
import com.ocak.firebaseordu.domain.model.MekanKategorisi
import com.ocak.firebaseordu.ui.ortak.ListeAramasi
enum class Siralama(val baslik: String) {
    EN_IYI("En Yüksek Puan"),
    EN_COK_YORUM("En Çok Yorumlanan"),
    YAKINIMDA("Yakınımda"),
    ALFABETIK("A'dan Z'ye"),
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
        val anahtar = ListeAramasi.normallestir(sorgu.trim())
        val filtreli = mekanlar.filter { m ->
            (kategori == null || m.kategori == kategori) &&
                (anahtar.isEmpty() || ListeAramasi.normallestir(m.ad).contains(anahtar))
        }
        val alfabe = compareBy<Mekan> { ListeAramasi.normallestir(it.ad) }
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
