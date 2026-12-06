package com.ocak.firebaseordu.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.ocak.firebaseordu.domain.Siralama
import com.ocak.firebaseordu.domain.model.KullaniciProfili
import com.ocak.firebaseordu.domain.model.Mekan
import com.ocak.firebaseordu.domain.model.MekanKategorisi
import com.ocak.firebaseordu.ui.akis.AkisViewModel
import com.ocak.firebaseordu.ui.kesfet.KesfetViewModel
import com.ocak.ordu.core.domain.model.Konum
import com.ocak.ordu.core.testing.AnaDispatcherKurali
import com.ocak.ordu.core.testing.SahteKonumSaglayici
import com.ocak.ordu.core.testing.SahteOturumRepository
import com.ocak.ordu.core.ui.EkranOlayi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
class SosyalViewModelTest {

    @get:Rule val anaDispatcher = AnaDispatcherKurali()

    private val sosyal = SahteSosyalRepository()
    private val oturum = SahteOturumRepository()
    private val hikayeler = SahteHikayeRepository()
    private val konum = SahteKonumSaglayici()

    private fun TestScope.dinle(blok: suspend () -> Unit) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { blok() }
    }

    private fun akis() = AkisViewModel(SavedStateHandle(), sosyal, oturum, hikayeler)
    private fun kesfet() = KesfetViewModel(SavedStateHandle(), sosyal, konum)

    // --- Akis ---

    @Test
    fun akisFiltreleri() = runTest {
        oturum.kullanici.value = SahteOturumRepository.AYSE
        sosyal.profiller.value = mapOf("u1" to KullaniciProfili("u1", "Ayşe", "", emptyList(), listOf("u2")))
        sosyal.gonderiler.value = listOf(gonderi("g1", "u1"), gonderi("g2", "u2", "Restorant"), gonderi("g3", "u3"))
        val vm = akis()
        dinle { vm.durum.collect {} }
        assertEquals(listOf("g1", "g2", "g3"), vm.durum.value.liste.map { it.id })

        vm.filtrele(AkisViewModel.TAKIP)
        assertEquals("kendi gonderilerim ve takip ettiklerim", listOf("g1", "g2"), vm.durum.value.liste.map { it.id })

        vm.filtrele("Restorant")
        assertEquals(listOf("g2"), vm.durum.value.liste.map { it.id })
    }

    @Test
    fun takipListesiBosseYonlendirenMesaj() = runTest {
        oturum.kullanici.value = SahteOturumRepository.AYSE
        sosyal.gonderiler.value = listOf(gonderi("g2", "u2"))
        val vm = akis()
        dinle { vm.durum.collect {} }
        vm.filtrele(AkisViewModel.TAKIP)
        assertTrue(vm.durum.value.bosMesaji!!.contains("takip etmiyorsun"))
    }

    @Test
    fun girisYapmadanBegeniUyarir() = runTest {
        val vm = akis()
        vm.begen(gonderi("g1", "u2"), true)
        assertEquals(EkranOlayi.Mesaj("Beğenmek için giriş yapmalısınız"), vm.olaylar.first())
        assertTrue(sosyal.cagrilar.isEmpty())
    }

    @Test
    fun hikayelerYalnizcaGirisliKullaniciya() = runTest {
        val vm = akis()
        dinle { vm.hikayeGruplari.collect {} }
        assertNull(vm.hikayeGruplari.value)
        oturum.kullanici.value = SahteOturumRepository.AYSE
        assertNotNull(vm.hikayeGruplari.value)
    }

    // --- Kesfet ---

    private val yakin = Mekan("m1", "Yakın Otel", "", MekanKategorisi.OTEL, 40.99, 37.88, listOf(3f))
    private val uzak = Mekan("m2", "Uzak Otel", "", MekanKategorisi.OTEL, 41.20, 38.50, listOf(5f, 5f))
    private val istasyon = Mekan("m3", "Otogar", "", MekanKategorisi.ISTASYON, 40.98, 37.87, listOf(4f))

    @Test
    fun kesfetKategoriVeAramayaGoreSuzer() = runTest {
        sosyal.mekanlar = listOf(yakin, uzak, istasyon)
        val vm = kesfet()
        dinle { vm.durum.collect {} }
        assertEquals("en iyi puan once", listOf("m2", "m3", "m1"), vm.durum.value.sonuc.map { it.id })
        vm.kategoriSec(MekanKategorisi.OTEL)
        vm.ara("yakin")
        assertEquals(listOf("m1"), vm.durum.value.sonuc.map { it.id })
    }

    @Test
    fun yakinimdaKonumlaSiralanir() = runTest {
        sosyal.mekanlar = listOf(uzak, yakin)
        konum.konum = Konum(40.98, 37.88)
        val vm = kesfet()
        dinle { vm.durum.collect {} }
        vm.siralamaSec(Siralama.YAKINIMDA)
        assertTrue(vm.durum.value.konumGerekli)
        vm.konumuAl()
        assertEquals(listOf("m1", "m2"), vm.durum.value.sonuc.map { it.id })
    }

    @Test
    fun konumAlinamazsaEnIyiyeDoner() = runTest {
        konum.konum = null
        val vm = kesfet()
        dinle { vm.durum.collect {} }
        vm.siralamaSec(Siralama.YAKINIMDA)
        vm.konumuAl()
        assertTrue((vm.olaylar.first() as EkranOlayi.Mesaj).metin.startsWith("Konum alınamadı"))
        assertEquals(Siralama.EN_IYI, vm.durum.value.siralama)
    }

    @Test
    fun favoriEklenirVeBildirilir() = runTest {
        val vm = kesfet()
        dinle { vm.favoriler.collect {} }
        vm.favoriDegistir(yakin, true)
        assertEquals(setOf(yakin.anahtar), vm.favoriler.value)
        assertEquals(EkranOlayi.Mesaj("Yakın Otel favorilerine eklendi"), vm.olaylar.first())
    }
}
