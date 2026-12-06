package com.ocak.ordu.core.domain

import com.ocak.ordu.core.domain.model.Konum

/** Google'in kodlanmis cizgi bicimi (encoded polyline) cozucusu. */
object Polyline {
    fun coz(kodlu: String): List<Konum> {
        val noktalar = ArrayList<Konum>()
        var i = 0
        var enlem = 0
        var boylam = 0
        fun sonrakiDeger(): Int {
            var sonuc = 0
            var kaydirma = 0
            var b: Int
            do {
                b = kodlu[i++].code - 63
                sonuc = sonuc or ((b and 0x1f) shl kaydirma)
                kaydirma += 5
            } while (b >= 0x20)
            return if (sonuc and 1 != 0) (sonuc shr 1).inv() else sonuc shr 1
        }
        while (i < kodlu.length) {
            enlem += sonrakiDeger()
            boylam += sonrakiDeger()
            noktalar += Konum(enlem / 1E5, boylam / 1E5)
        }
        return noktalar
    }
}
