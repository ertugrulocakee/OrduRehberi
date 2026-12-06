package com.ocak.firebaseordu

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

import com.ocak.firebaseordu.domain.OrdusporMantigi
import com.ocak.firebaseordu.domain.model.Mac
import com.ocak.firebaseordu.domain.model.Sonuc
import com.ocak.firebaseordu.domain.model.Tahmin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OrdusporMantigiTest {

    private val gun = 86_400_000L
    private val simdi = 1_000 * gun

    private fun mac(id: String, gunFarki: Long, o: Int? = null, r: Int? = null, ic: Boolean = true, lig: String = "3. Lig") =
        Mac(id, "Rakip $id", simdi + gunFarki * gun, ic, lig, "Yeni Ordu Stadyumu", o, r)

    private val maclar = listOf(
        mac("a", -21, 2, 0), mac("b", -14, 1, 1), mac("c", -7, 0, 1, ic = false),
        mac("d", -3, 3, 2), mac("e", 4), mac("f", 11), mac("eski", -400, 5, 0, lig = "Eski Lig"),
    )

    @Test
    fun sonucVeFormHesaplanir() {
        assertEquals(Sonuc.GALIBIYET, OrdusporMantigi.sonuc(maclar[0]))
        assertEquals(Sonuc.BERABERLIK, OrdusporMantigi.sonuc(maclar[1]))
        assertEquals(Sonuc.MAGLUBIYET, OrdusporMantigi.sonuc(maclar[2]))
        assertNull(OrdusporMantigi.sonuc(maclar[4]))
        assertEquals("GMBGG", OrdusporMantigi.form(maclar).joinToString("") { it.kisa })
    }

    @Test
    fun deplasmandaEvSahibiRakiptir() {
        val m = maclar[2]
        assertEquals("Rakip c", m.evSahibi)
        assertEquals(1, m.evGol)
        assertEquals(0, m.deplasmanGol)
    }

    @Test
    fun siradakiMacEnYakinOynanmamisMactir() {
        assertEquals("e", OrdusporMantigi.siradakiMac(maclar, simdi)?.id)
        assertNull(OrdusporMantigi.siradakiMac(maclar.filter { it.oynandi }, simdi))
    }

    @Test
    fun sezonOzetiLigeGoreHesaplanir() {
        val o = OrdusporMantigi.sezonOzeti(maclar, "3. Lig")
        assertEquals(4, o.oynanan)
        assertEquals(2, o.galibiyet); assertEquals(1, o.beraberlik); assertEquals(1, o.maglubiyet)
        assertEquals(6, o.atilan); assertEquals(4, o.yenilen)
        assertEquals(7, o.puan); assertEquals(2, o.averaj)
        assertEquals(5, OrdusporMantigi.sezonOzeti(maclar).oynanan)
    }

    @Test
    fun tahminDagilimiVeEnCokSkor() {
        val d = OrdusporMantigi.tahminDagilimi(listOf(
            Tahmin("1", 2, 1), Tahmin("2", 2, 1), Tahmin("3", 1, 1), Tahmin("4", 0, 2),
        ))
        assertEquals(4, d.toplam)
        assertEquals(2, d.galibiyet); assertEquals(1, d.beraberlik); assertEquals(1, d.maglubiyet)
        assertEquals(50, d.yuzde(d.galibiyet))
        assertEquals("2-1", d.enCokSkor)
        assertEquals(0, OrdusporMantigi.tahminDagilimi(emptyList()).yuzde(0))
    }

    @Test
    fun tahminPuaniTamSkorVeSonucaGore() {
        val m = maclar[3] // 3-2 galibiyet
        assertEquals(3, OrdusporMantigi.tahminPuani(Tahmin("x", 3, 2), m))
        assertEquals(1, OrdusporMantigi.tahminPuani(Tahmin("x", 1, 0), m))
        assertEquals(0, OrdusporMantigi.tahminPuani(Tahmin("x", 1, 1), m))
        assertEquals(0, OrdusporMantigi.tahminPuani(Tahmin("x", 1, 0), maclar[4]))
    }

    @Test
    fun tahminMacBaslayincaKapanir() {
        val m = maclar[4]
        assertTrue(OrdusporMantigi.tahminAcik(m, simdi))
        assertFalse(OrdusporMantigi.tahminAcik(m, m.tarihMs + 1))
        assertFalse(OrdusporMantigi.tahminAcik(maclar[0], simdi - 30 * gun))
    }

    @Test
    fun geriSayimTurkceYazilir() {
        val dk = 60_000L
        assertEquals("3 gün 4 saat", OrdusporMantigi.geriSayim(0, 3 * gun + 4 * 60 * dk))
        assertEquals("2 gün", OrdusporMantigi.geriSayim(0, 2 * gun))
        assertEquals("2 saat 15 dk", OrdusporMantigi.geriSayim(0, 135 * dk))
        assertEquals("12 dk", OrdusporMantigi.geriSayim(0, 12 * dk))
        assertEquals("Maç başladı", OrdusporMantigi.geriSayim(10 * dk, 5 * dk))
    }
}
