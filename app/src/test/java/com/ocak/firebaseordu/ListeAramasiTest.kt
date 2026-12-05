package com.ocak.firebaseordu

import com.ocak.firebaseordu.ui.ortak.ListeAramasi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ListeAramasiTest {

    private fun eslesir(kayit: String, sorgu: String) =
        ListeAramasi.normallestir(kayit).contains(ListeAramasi.normallestir(sorgu))

    @Test
    fun turkceKarakterlerSadelestirilir() {
        assertEquals("cgsiiou", ListeAramasi.normallestir("ÇĞŞIİÖÜ"))
        assertEquals("ordu findigi", ListeAramasi.normallestir("ORDU FINDIĞI"))
        assertEquals("cambasi yaylasi", ListeAramasi.normallestir("Çambaşı Yaylası"))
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
