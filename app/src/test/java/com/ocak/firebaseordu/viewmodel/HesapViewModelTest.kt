package com.ocak.firebaseordu.viewmodel

import android.net.Uri
import com.ocak.firebaseordu.data.repository.EpostaDogrulanmadi
import com.ocak.firebaseordu.data.repository.OturumRepository
import com.ocak.firebaseordu.domain.model.Kullanici
import com.ocak.firebaseordu.ui.hesap.HesapOlayi
import com.ocak.firebaseordu.ui.hesap.HesapViewModel
import com.ocak.firebaseordu.ui.katalog.KatalogDetayViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Sahte depo: Firebase olmadan ViewModel davranisini sinar. */
private class SahteOturum : OturumRepository {
    override val kullanici = MutableStateFlow<Kullanici?>(null)
    var dogrulanmamis = false
    var hata: Throwable? = null
    val cagrilar = mutableListOf<String>()

    override fun mevcut() = kullanici.value
    override suspend fun girisYap(eposta: String, sifre: String): Kullanici {
        cagrilar += "giris:$eposta"
        hata?.let { throw it }
        if (dogrulanmamis) throw EpostaDogrulanmadi()
        return Kullanici("u1", "Ayşe", "", eposta, true).also { kullanici.value = it }
    }
    override suspend fun kayitOl(ad: String, eposta: String, sifre: String, foto: Uri?) { cagrilar += "kayit:$ad" }
    override suspend fun sifreSifirlamaGonder(eposta: String) { cagrilar += "sifirla" }
    override suspend fun epostaDegistir(yeniEposta: String) { cagrilar += "eposta" }
    override suspend fun sifreDegistir(yeniSifre: String) { cagrilar += "sifre" }
    override suspend fun hesabiSil() { cagrilar += "sil" }
    override suspend fun profiliKaydet() {}
    override fun cikisYap() { cagrilar += "cikis"; kullanici.value = null }
}

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HesapViewModelTest {

    private val depo = SahteOturum()

    @Before fun kur() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun temizle() = Dispatchers.resetMain()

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

    @Test
    fun ziyaretciYorumuDogrulamasi() {
        assertEquals("Lütfen yorumunuzu yazın", KatalogDetayViewModel.ziyaretciYorumuHatasi(" ", 4f))
        assertEquals("Lütfen yıldızlarla bir puan verin", KatalogDetayViewModel.ziyaretciYorumuHatasi("Güzel", 0f))
        assertNull(KatalogDetayViewModel.ziyaretciYorumuHatasi("Güzel", 4f))
    }
}
