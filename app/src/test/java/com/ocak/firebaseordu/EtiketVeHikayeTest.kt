package com.ocak.firebaseordu

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

import com.ocak.firebaseordu.domain.Etiketler
import com.ocak.firebaseordu.domain.Hikaye
import com.ocak.firebaseordu.domain.HikayeMantigi
import com.ocak.firebaseordu.domain.model.AkisGonderisi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EtiketVeHikayeTest {

    private fun g(id: String, yorum: String, begeni: Int = 0, yorumSayisi: Long = 0, tarih: Long = 0, mekan: String = "") =
        AkisGonderisi(id, "u", "Ali Veli", "", "https://x/$id.jpg", yorum, 4f, false, "Gezi Kitabı", mekan, tarih,
            List(begeni) { "b$it" }, yorumSayisi)

    @Test fun etiketleriBulur() {
        assertEquals(listOf("fındık", "boztepe2024", "ordu_gezi"),
            Etiketler.bul("Harika! #Fındık #fındık #Boztepe2024 ve #ordu_gezi. # tek #a"))
        assertEquals(emptyList<String>(), Etiketler.bul(null))
    }

    @Test fun etiketAramasiTurkceKarakterDuyarsiz() {
        val liste = listOf(g("1", "Bahçede #Fındık hasadı"), g("2", "#karadeniz sabahı"), g("3", "fındık ama etiketsiz"))
        assertEquals(listOf("1"), Etiketler.ara(liste, "#findik").map { it.id })
        assertEquals(listOf("1", "3"), Etiketler.ara(liste, "FINDIK").map { it.id })
        assertEquals(3, Etiketler.ara(liste, "  ").size)
        assertEquals(listOf("2"), Etiketler.ara(listOf(g("2", "x", mekan = "Yason Burnu")) + liste.drop(1).take(0), "yason").map { it.id })
    }

    @Test fun gundemEnCokKullanilanlar() {
        val liste = listOf(g("1", "#fındık #ordu"), g("2", "#ordu"), g("3", "#Ordu #yayla"))
        assertEquals(listOf("ordu" to 3, "fındık" to 1, "yayla" to 1), Etiketler.gundem(liste))
    }

    @Test fun populerlikEtkilesimVeTazelik() {
        val simdi = 100L * 3_600_000
        val eskiPopuler = g("eski", "", begeni = 50, tarih = simdi - 72 * 3_600_000)
        val yeniSessiz = g("yeni", "", tarih = simdi - 3_600_000)
        val yeniPopuler = g("yp", "", begeni = 10, yorumSayisi = 3, tarih = simdi - 2 * 3_600_000)
        assertEquals(listOf("yp", "eski", "yeni"), Etiketler.populerSirala(listOf(eskiPopuler, yeniSessiz, yeniPopuler), simdi).map { it.id })
    }

    private fun h(id: String, uid: String, tarih: Long, gorenler: List<String> = emptyList()) =
        Hikaye(id, uid, uid, "", "https://x/$id.jpg", "", tarih, gorenler)

    @Test fun hikayeGruplari() {
        val simdi = 48L * 3_600_000
        val liste = listOf(
            h("a1", "ali", simdi - 5_000, gorenler = listOf("ben")),
            h("z1", "zey", simdi - 9_000), h("z2", "zey", simdi - 1_000),
            h("b1", "ben", simdi - 2_000),
            h("c1", "can", simdi - 3_000),
            h("eski", "veli", simdi - 25L * 3_600_000),
        )
        val gruplar = HikayeMantigi.grupla(liste, "ben", simdi)
        assertEquals(listOf("ben", "zey", "can", "ali"), gruplar.map { it.uid })
        assertEquals(listOf("z1", "z2"), gruplar[1].hikayeler.map { it.id })
        assertTrue(gruplar[3].hepsiGoruldu)
        assertTrue(gruplar[0].hepsiGoruldu) // kendi hikayem gorulmus sayilir
        val yarim = HikayeMantigi.grupla(listOf(h("1", "x", 1, listOf("ben")), h("2", "x", 2)), "ben", 10)[0]
        assertEquals(1, yarim.baslangicSirasi("ben"))
    }
}
