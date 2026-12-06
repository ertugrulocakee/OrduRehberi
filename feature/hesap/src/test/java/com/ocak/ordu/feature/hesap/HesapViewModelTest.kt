package com.ocak.ordu.feature.hesap

import com.ocak.ordu.core.testing.AnaDispatcherKurali
import com.ocak.ordu.core.testing.SahteOturumRepository

import android.net.Uri
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HesapViewModelTest {

    @get:Rule val anaDispatcher = AnaDispatcherKurali()

    private val depo = SahteOturumRepository()

    private suspend fun HesapViewModel.ilkOlaylar(n: Int, blok: HesapViewModel.() -> Unit): List<HesapOlayi> {
        blok()
        return olaylar.take(n).toList()
    }

    @Test
    fun bosAlanlaGirisDepoyaGitmez() = runTest {
        val o = HesapViewModel(depo).ilkOlaylar(1) { girisYap("", "x") }
        assertTrue(o.single() is HesapOlayi.Mesaj)
        assertTrue(depo.cagrilar.isEmpty())
    }

    @Test
    fun basariliGirisAnaSayfayaGecer() = runTest {
        val vm = HesapViewModel(depo)
        val o = vm.ilkOlaylar(2) { girisYap("a@b.c", "123456") }
        assertEquals("Hoşgeldiniz Ayşe !", (o[0] as HesapOlayi.Mesaj).metin)
        assertEquals(HesapOlayi.AnaSayfayaGec, o[1])
        assertFalse(vm.mesgul.value)
    }

    @Test
    fun dogrulanmamisHesapUyarilir() = runTest {
        depo.dogrulanmamis = true
        val o = HesapViewModel(depo).ilkOlaylar(1) { girisYap("a@b.c", "123456") }
        assertTrue((o.single() as HesapOlayi.Mesaj).metin.contains("doğrulanmış değil"))
    }

    @Test
    fun depoHatasiMesajaDonusur() = runTest {
        depo.hata = IllegalStateException("Ağ yok")
        val vm = HesapViewModel(depo)
        val o = vm.ilkOlaylar(1) { girisYap("a@b.c", "123456") }
        assertEquals(HesapOlayi.Mesaj("Ağ yok"), o.single())
        assertFalse("hata sonrasi mesgul kalmamali", vm.mesgul.value)
    }

    @Test
    fun sifreDegisimiKapatir() = runTest {
        val o = HesapViewModel(depo).ilkOlaylar(2) { sifreDegistir("123456", "123456") }
        assertEquals(HesapOlayi.Kapat, o[1])
        assertEquals(listOf("sifre"), depo.cagrilar)
    }

    @Test
    fun kayitAdVeSoyadiBirlestirir() = runTest {
        HesapViewModel(depo).ilkOlaylar(2) {
            kayitOl(" Ayşe ", "Yılmaz ", "a@b.c", "123456", "123456", Uri.parse("content://foto/1"))
        }
        assertEquals(listOf("kayit:Ayşe Yılmaz"), depo.cagrilar)
    }

    @Test
    fun cikisGiriseDoner() = runTest {
        val o = HesapViewModel(depo).ilkOlaylar(1) { cikisYap() }
        assertEquals(HesapOlayi.GiriseDon, o.single())
        assertNull(depo.kullanici.value)
    }

    @Test
    fun dogrulamaKurallari() {
        assertEquals("Şifreler birbiriyle aynı değil", HesapViewModel.sifreHatasi("123456", "123457"))
        assertTrue(HesapViewModel.sifreHatasi("123", "123")!!.contains("en az"))
        assertNull(HesapViewModel.sifreHatasi("123456", "123456"))
        assertEquals("Boş yer bırakmayınız!", HesapViewModel.kayitHatasi("", "b", "c@d", "123456", "123456", true))
        assertEquals("Lütfen bir profil fotoğrafı seçin", HesapViewModel.kayitHatasi("a", "b", "c@d", "123456", "123456", false))
        assertEquals("Geçerli bir e-posta adresi yazın", HesapViewModel.kayitHatasi("a", "b", "cd", "123456", "123456", true))
        assertNull(HesapViewModel.kayitHatasi("a", "b", "c@d", "123456", "123456", true))
    }
}
