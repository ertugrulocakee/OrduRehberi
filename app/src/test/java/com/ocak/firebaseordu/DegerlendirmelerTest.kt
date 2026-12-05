package com.ocak.firebaseordu

import com.ocak.firebaseordu.sosyal.Degerlendirme
import com.ocak.firebaseordu.sosyal.DegerlendirmeOzeti
import com.ocak.firebaseordu.sosyal.Degerlendirmeler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DegerlendirmelerTest {

    private fun d(uid: String, puan: Int, tarih: Long = 0, metin: String = "güzel") =
        Degerlendirme(uid, uid, "", metin, puan, tarih)

    @Test fun bosListeBosOzetVerir() {
        assertEquals(DegerlendirmeOzeti.BOS, Degerlendirmeler.ozetle(emptyList()))
        assertEquals(0, DegerlendirmeOzeti.BOS.yuzde(5))
    }

    @Test fun ortalamaVeDagilim() {
        val o = Degerlendirmeler.ozetle(listOf(d("a", 5), d("b", 5), d("c", 4), d("e", 1)))
        assertEquals(3.75f, o.ortalama, 0.001f)
        assertEquals(4, o.adet)
        assertEquals(listOf(1, 0, 0, 1, 2), o.dagilim)
        assertEquals(50, o.yuzde(5))
        assertEquals(25, o.yuzde(4))
        assertEquals(0, o.yuzde(3))
    }

    @Test fun gecersizPuanlarSayilmaz() {
        val o = Degerlendirmeler.ozetle(listOf(d("a", 0), d("b", 7), d("c", 3)))
        assertEquals(1, o.adet)
        assertEquals(3f, o.ortalama, 0f)
    }

    @Test fun dogrulama() {
        assertNotNull(Degerlendirmeler.dogrula("harika", 0))
        assertNotNull(Degerlendirmeler.dogrula("   ", 4))
        assertNotNull(Degerlendirmeler.dogrula("x".repeat(501), 4))
        assertNull(Degerlendirmeler.dogrula("x".repeat(500), 4))
        assertNull(Degerlendirmeler.dogrula("Çok lezzetli", 5))
    }

    @Test fun puanEtiketleri() {
        assertEquals("Mükemmel", Degerlendirmeler.puanEtiketi(5))
        assertEquals("Berbat", Degerlendirmeler.puanEtiketi(1))
        assertEquals("", Degerlendirmeler.puanEtiketi(0))
    }

    @Test fun kendiYorumumEnUstteSonraYenidenEskiye() {
        val liste = listOf(d("a", 3, 100), d("ben", 4, 50), d("b", 5, 300))
        assertEquals(listOf("ben", "b", "a"), Degerlendirmeler.sirala(liste, "ben").map { it.uid })
        assertEquals(listOf("b", "a", "ben"), Degerlendirmeler.sirala(liste, null).map { it.uid })
    }
}
