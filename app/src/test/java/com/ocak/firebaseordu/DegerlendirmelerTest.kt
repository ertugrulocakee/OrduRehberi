package com.ocak.firebaseordu

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

import com.ocak.firebaseordu.domain.Degerlendirme
import com.ocak.firebaseordu.domain.DegerlendirmeOzeti
import com.ocak.firebaseordu.domain.Degerlendirmeler

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DegerlendirmelerTest {

    private fun d(uid: String, puan: Int, tarih: Long = 0, metin: String = "güzel", faydali: List<String> = emptyList(),
                  koleksiyon: String = "Yemekler", belge: String = "y1", icerik: String = "Pancar") =
        Degerlendirme(uid, uid, "", metin, puan, tarih, faydali = faydali, koleksiyon = koleksiyon, belgeId = belge, icerikAdi = icerik)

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

    @Test fun faydaliyaGoreSiralama() {
        val liste = listOf(d("a", 3, 300), d("b", 5, 100, faydali = listOf("x", "y")), d("ben", 4, 50), d("c", 4, 200, faydali = listOf("x")))
        assertEquals(listOf("ben", "b", "c", "a"), Degerlendirmeler.faydaliyaGoreSirala(liste, "ben").map { it.uid })
        assertEquals(true, liste[1].faydaliBulduMu("x"))
        assertEquals(false, liste[1].faydaliBulduMu(null))
    }

    @Test fun rozetMetni() {
        assertNull(Degerlendirmeler.rozetMetni(null))
        assertNull(Degerlendirmeler.rozetMetni(DegerlendirmeOzeti.BOS))
        assertEquals("★ 4,5 (2)", Degerlendirmeler.rozetMetni(Degerlendirmeler.ozetle(listOf(d("a", 5), d("b", 4)))))
    }

    @Test fun bayesTekYorumluTamPuanCokYorumluyuGecemez() {
        val tek = Degerlendirmeler.ozetle(listOf(d("a", 5)))
        val cok = Degerlendirmeler.ozetle(List(20) { d("u$it", if (it % 5 == 0) 4 else 5) })
        assert(Degerlendirmeler.siralamaSkoru(cok) > Degerlendirmeler.siralamaSkoru(tek))
        assertEquals(0f, Degerlendirmeler.siralamaSkoru(null), 0f)
    }

    @Test fun icerikOzetleriAnahtaraGoreGruplanir() {
        val o = Degerlendirmeler.icerikOzetleri(listOf(d("a", 5), d("b", 3), d("c", 4, koleksiyon = "Okullar", belge = "o1")))
        assertEquals(2, o["Yemekler/y1"]?.adet)
        assertEquals(4f, o["Yemekler/y1"]!!.ortalama, 0f)
        assertEquals(1, o["Okullar/o1"]?.adet)
    }

    @Test fun enSevilenler() {
        val liste = buildList {
            repeat(10) { add(d("u$it", 5, it.toLong(), belge = "cok", icerik = "Pancar Çorbası")) }
            add(d("x", 5, belge = "tek", icerik = "Mısır Ekmeği"))
            repeat(4) { add(d("k$it", 2, belge = "kotu", koleksiyon = "Muzik", icerik = "Türkü")) }
            add(d("adsiz", 5, belge = "adsiz", icerik = ""))
        }
        val s = Degerlendirmeler.enSevilenler(liste, 2)
        assertEquals(listOf("Pancar Çorbası", "Mısır Ekmeği"), s.map { it.ad })
        assertEquals(10, s[0].ozet.adet)
        assertEquals(3, Degerlendirmeler.enSevilenler(liste).size)
    }
}
