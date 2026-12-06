package com.ocak.firebaseordu

import com.ocak.firebaseordu.domain.MetinArama
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MetinAramaTest {

    private fun eslesir(kayit: String, sorgu: String) =
        MetinArama.normallestir(kayit).contains(MetinArama.normallestir(sorgu))

    @Test
    fun turkceKarakterlerSadelestirilir() {
        assertEquals("cgsiiou", MetinArama.normallestir("ÇĞŞIİÖÜ"))
        assertEquals("ordu findigi", MetinArama.normallestir("ORDU FINDIĞI"))
        assertEquals("cambasi yaylasi", MetinArama.normallestir("Çambaşı Yaylası"))
    }

    @Test
    fun aramaBuyukKucukVeTurkceKarakterDuyarsizdir() {
        assertTrue(eslesir("Boztepe Seyir Terası", "boztepe"))
        assertTrue(eslesir("Çambaşı Yaylası", "cambasi"))
        assertTrue(eslesir("Perşembe Yaylası", "PERSEMBE"))
        assertTrue(eslesir("Ünye Kalesi", "unye"))
        assertTrue(!eslesir("Yason Burnu", "kale"))
    }
}
