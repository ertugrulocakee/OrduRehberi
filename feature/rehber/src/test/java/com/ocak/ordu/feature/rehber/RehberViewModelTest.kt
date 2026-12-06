package com.ocak.ordu.feature.rehber

import androidx.lifecycle.SavedStateHandle
import com.ocak.ordu.core.domain.model.Konum
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.Otel
import com.ocak.ordu.core.domain.model.UlasimBilgisi
import com.ocak.ordu.core.domain.model.ZiyaretciYorumTuru
import com.ocak.ordu.core.domain.model.ZiyaretciYorumu
import com.ocak.ordu.core.testing.AnaDispatcherKurali
import com.ocak.ordu.core.testing.SahteKatalogRepository
import com.ocak.ordu.core.testing.SahteKonumSaglayici
import com.ocak.ordu.core.testing.SahteOturumRepository
import com.ocak.ordu.core.testing.SahteZiyaretciYorumRepository
import com.ocak.ordu.feature.rehber.katalog.DetayOlayi
import com.ocak.ordu.feature.rehber.katalog.KatalogDetayViewModel
import com.ocak.ordu.feature.rehber.seyahat.UlasimViewModel
import com.ocak.ordu.feature.rehber.seyahat.ZiyaretciYorumlariViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
class RehberViewModelTest {

    @get:Rule val anaDispatcher = AnaDispatcherKurali()

    private val katalog = SahteKatalogRepository()
    private val yorumlar = SahteZiyaretciYorumRepository()
    private val oturum = SahteOturumRepository()
    private val konum = SahteKonumSaglayici()

    private val otel = Otel("o1", "Deniz Otel", "", "4", "", "", "", Konum(41.0, 37.9), emptyMap())

    private fun detay(vararg ekler: Pair<String, Any?>) = KatalogDetayViewModel(
        SavedStateHandle(mapOf(KatalogDetayViewModel.EK_TUR to KatalogTuru.OTEL.name, *ekler)),
        katalog, yorumlar, oturum, konum,
    )

    /** WhileSubscribed akislarini canli tutar. */
    private fun TestScope.dinle(blok: suspend () -> Unit) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { blok() }
    }

    @Test
    fun icerikKimlikleYuklenir() = runTest {
        katalog.icerikler.value = listOf(otel)
        val vm = detay(KatalogDetayViewModel.EK_ID to "o1")
        dinle { vm.durum.collect {} }
        assertEquals(otel, vm.durum.value.icerik)
        assertNull(vm.durum.value.hata)
    }

    @Test
    fun eskiBaglantiAdlaBulunur() = runTest {
        katalog.icerikler.value = listOf(otel)
        val vm = detay(KatalogDetayViewModel.EK_AD to "Deniz Otel")
        dinle { vm.durum.collect {} }
        assertEquals("o1", vm.durum.value.icerik?.id)
    }

    @Test
    fun olmayanIcerikHataGosterir() = runTest {
        val vm = detay(KatalogDetayViewModel.EK_ID to "yok")
        dinle { vm.durum.collect {} }
        assertEquals(KatalogDetayViewModel.BULUNAMADI, vm.durum.value.hata)
    }

    @Test
    fun oturumYoksaYorumIcinGirisIstenir() = runTest {
        katalog.icerikler.value = listOf(otel)
        val vm = detay(KatalogDetayViewModel.EK_ID to "o1")
        dinle { vm.durum.collect {} }
        vm.ziyaretciYorumuGonder("Çok güzel", 5f)
        assertEquals(DetayOlayi.GirisGerekli, vm.olaylar.first())
        assertTrue(yorumlar.eklenenler.isEmpty())
    }

    @Test
    fun yorumGonderilirVeFormTemizlenir() = runTest {
        oturum.kullanici.value = SahteOturumRepository.AYSE
        katalog.icerikler.value = listOf(otel)
        val vm = detay(KatalogDetayViewModel.EK_ID to "o1")
        dinle { vm.durum.collect {} }
        vm.ziyaretciYorumuGonder("Çok güzel", 5f)
        assertEquals(listOf(Triple("o1", "Çok güzel", 5f)), yorumlar.eklenenler)
        assertTrue(vm.olaylar.first() is DetayOlayi.Mesaj)
        assertEquals(DetayOlayi.YorumGonderildi, vm.olaylar.first())
        assertFalse(vm.form.value.gonderiliyor)
    }

    @Test
    fun bosYorumFormdaHataGosterir() = runTest {
        oturum.kullanici.value = SahteOturumRepository.AYSE
        katalog.icerikler.value = listOf(otel)
        val vm = detay(KatalogDetayViewModel.EK_ID to "o1")
        dinle { vm.durum.collect {} }
        vm.ziyaretciYorumuGonder("", 3f)
        assertEquals("Lütfen yorumunuzu yazın", vm.form.value.metinHatasi)
        assertTrue(yorumlar.eklenenler.isEmpty())
    }

    @Test
    fun rotaIcinKonumVeAdresBulunur() = runTest {
        katalog.icerikler.value = listOf(otel)
        val vm = detay(KatalogDetayViewModel.EK_ID to "o1")
        dinle { vm.durum.collect {} }
        vm.rotaHazirla()
        val o = vm.olaylar.first() as DetayOlayi.RotaOnayi
        assertEquals("Deniz Otel", o.hedefAd)
        assertEquals(otel.konum, o.varis)
        assertEquals("Altınordu, Ordu", o.adres)
    }

    @Test
    fun konumAlinamazsaRotaIptal() = runTest {
        konum.konum = null
        katalog.icerikler.value = listOf(otel)
        val vm = detay(KatalogDetayViewModel.EK_ID to "o1")
        dinle { vm.durum.collect {} }
        vm.rotaHazirla()
        assertEquals(DetayOlayi.Mesaj("Konumunuz alınamadı"), vm.olaylar.first())
    }

    @Test
    fun adresYoksaKoordinatGosterilir() = runTest {
        konum.adres = null
        katalog.icerikler.value = listOf(otel)
        val vm = detay(KatalogDetayViewModel.EK_ID to "o1")
        dinle { vm.durum.collect {} }
        vm.rotaHazirla()
        assertEquals("40.9800, 37.8800", (vm.olaylar.first() as DetayOlayi.RotaOnayi).adres)
    }

    @Test
    fun ziyaretciYorumuDogrulamasi() {
        assertEquals("Lütfen yorumunuzu yazın", KatalogDetayViewModel.ziyaretciYorumuHatasi(" ", 4f))
        assertEquals("Lütfen yıldızlarla bir puan verin", KatalogDetayViewModel.ziyaretciYorumuHatasi("Güzel", 0f))
        assertNull(KatalogDetayViewModel.ziyaretciYorumuHatasi("Güzel", 4f))
    }

    @Test
    fun ulasimAnaBelgeyiTercihEder() = runTest {
        katalog.ulasim.value = listOf(UlasimBilgisi("baska", "", "Eski"), UlasimBilgisi(UlasimViewModel.ANA_BELGE, "", "Güncel"))
        val vm = UlasimViewModel(katalog)
        dinle { vm.durum.collect {} }
        assertEquals("Güncel", vm.durum.value.bilgi?.yazi)
        assertFalse(vm.durum.value.yukleniyor)
    }

    @Test
    fun yalnizcaKendiYorumumSilinebilir() = runTest {
        oturum.kullanici.value = SahteOturumRepository.AYSE
        yorumlar.yorumlar.value = listOf(
            "o1" to ZiyaretciYorumu("y1", "u1", "Ayşe", "Güzel", "5", 1L),
            "o1" to ZiyaretciYorumu("y2", "u2", "Ali", "İyi", "4", 2L),
        )
        val vm = ZiyaretciYorumlariViewModel(
            SavedStateHandle(mapOf(ZiyaretciYorumlariViewModel.EK_TUR to ZiyaretciYorumTuru.OTEL.name, ZiyaretciYorumlariViewModel.EK_ID to "o1")),
            yorumlar, oturum,
        )
        dinle { vm.durum.collect {} }
        assertEquals(listOf(true, false), vm.durum.value.satirlar.map { it.silinebilir })
        vm.sil(vm.durum.value.satirlar.first().yorum)
        assertEquals(listOf("y2"), vm.durum.value.satirlar.map { it.yorum.id })
    }
}
