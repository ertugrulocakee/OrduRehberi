package com.ocak.adminapp.viewmodel

import com.ocak.ordu.core.domain.model.DosyaAlani
import com.ocak.adminapp.domain.IcerikBicimleri
import com.ocak.adminapp.domain.IcerikSablonlari
import com.ocak.adminapp.domain.model.Mac
import com.ocak.adminapp.ui.icerik.IcerikOlusturViewModel
import com.ocak.adminapp.ui.icerik.OlusturmaOlayi
import com.ocak.adminapp.ui.yarisma.TestOlusturViewModel
import com.ocak.ordu.core.data.repository.KatalogRepository
import com.ocak.ordu.core.domain.model.KatalogIcerigi
import com.ocak.ordu.core.domain.model.KatalogOgesi
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.Konum
import com.ocak.ordu.core.domain.model.Sinav
import com.ocak.ordu.core.domain.model.Soru
import com.ocak.ordu.core.domain.model.UlasimBilgisi

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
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

/** Firebase olmadan yazma cagrilarini kaydeden sahte depo. */
private class SahteKatalog : KatalogRepository {
    val olusturulan = mutableListOf<Triple<KatalogTuru, Map<String, Any>, Map<DosyaAlani, Uri>>>()
    override fun liste(tur: KatalogTuru): Flow<List<KatalogOgesi>> = emptyFlow()
    override fun icerik(tur: KatalogTuru, id: String): Flow<KatalogIcerigi?> = emptyFlow()
    override suspend fun idBul(tur: KatalogTuru, ad: String): String? = null
    override fun ulasimBilgileri(): Flow<List<UlasimBilgisi>> = emptyFlow()
    override suspend fun olustur(tur: KatalogTuru, alanlar: Map<String, Any>, dosyalar: Map<DosyaAlani, Uri>): String {
        olusturulan += Triple(tur, alanlar, dosyalar); return "yeni"
    }
    override suspend fun sil(tur: KatalogTuru, id: String) {}
    override suspend fun ulasimKaydet(id: String?, yazi: String, gorsel: Uri?) {}
}

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class YoneticiViewModelTest {

    private val depo = SahteKatalog()

    @Before fun kur() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun temizle() = Dispatchers.resetMain()

    private fun vm(tur: KatalogTuru, kayitli: Map<String, Any?> = emptyMap()) =
        IcerikOlusturViewModel(SavedStateHandle(mapOf(IcerikOlusturViewModel.EK_TUR to tur.name) + kayitli), depo)

    private suspend fun IcerikOlusturViewModel.olaylar(n: Int, blok: IcerikOlusturViewModel.() -> Unit): List<OlusturmaOlayi> {
        blok(); return olaylar.take(n).toList()
    }

    @Test
    fun bosAlanKaydetmez() = runTest {
        val v = vm(KatalogTuru.YEMEK)
        val o = v.olaylar(1) { kaydet(mapOf("yemekadi" to "Pancar çorbası", "yemekturu" to " ")) }
        assertEquals(OlusturmaOlayi.Mesaj(IcerikSablonlari.Eksik.ALAN.mesaj), o.single())
        assertTrue(depo.olusturulan.isEmpty())
    }

    @Test
    fun gorselSecilmedenKaydetmez() = runTest {
        val o = vm(KatalogTuru.YEMEK).olaylar(1) { kaydet(mapOf("yemekadi" to "Pancar çorbası")) }
        assertEquals(OlusturmaOlayi.Mesaj(IcerikSablonlari.Eksik.GORSEL.mesaj), o.single())
    }

    @Test
    fun yalnizcaKonumEksikseHaritaIstenir() = runTest {
        val v = vm(KatalogTuru.OTEL)
        v.bekleyenDosya = "otelGorseli"
        v.dosyaSec(Uri.parse("content://galeri/1"))
        val o = v.olaylar(1) { kaydet(mapOf("otelAdi" to "Deniz Otel")) }
        assertEquals(OlusturmaOlayi.KonumSec, o.single())
    }

    @Test
    fun eksiksizFormKonumlaYuklenir() = runTest {
        val v = vm(KatalogTuru.OTEL)
        v.bekleyenDosya = "otelGorseli"
        v.dosyaSec(Uri.parse("content://galeri/1"))
        v.konumSec(Konum(40.98, 37.88))
        val o = v.olaylar(2) { kaydet(mapOf("otelAdi" to "Deniz Otel")) }
        assertEquals(OlusturmaOlayi.Kaydedildi, o[1])
        val (tur, alanlar, dosyalar) = depo.olusturulan.single()
        assertEquals(KatalogTuru.OTEL, tur)
        assertEquals("40.98", alanlar["latitude"])
        assertEquals("37.88", alanlar["longitude"])
        assertEquals("OtelGorselleri", dosyalar.keys.single().klasor)
        assertFalse(v.durum.value.kaydediliyor)
    }

    @Test
    fun seciciDurumuEkranDonmesindeKorunur() {
        val kayitli = SavedStateHandle(mapOf(IcerikOlusturViewModel.EK_TUR to KatalogTuru.ETKINLIK.name))
        IcerikOlusturViewModel(kayitli, depo).apply {
            secim("etkinlikbaslangic", "1/6/2027")
            konumSec(Konum(41.0, 37.9))
        }
        val yeni = IcerikOlusturViewModel(kayitli, depo).durum.value
        assertEquals("1/6/2027", yeni.secimler["etkinlikbaslangic"])
        assertEquals(Konum(41.0, 37.9), yeni.konum)
    }

    @Test
    fun istegeBagliAlanBosKalabilir() {
        val s = IcerikSablonlari.sablon(KatalogTuru.MEDYA)
        val alanlar = mapOf("medyaadi" to "Ordu Gazetesi", "medyafrekans" to "")
        assertEquals(IcerikSablonlari.Eksik.ALAN, IcerikSablonlari.eksik(s, alanlar, setOf("medyagorseli"), false))
        assertNull(IcerikSablonlari.eksik(s, alanlar, setOf("medyagorseli"), false, istegeBagli = setOf("medyafrekans")))
    }

    @Test
    fun restoranIkiGorselIster() {
        val s = IcerikSablonlari.sablon(KatalogTuru.RESTORAN)
        assertEquals(IcerikSablonlari.Eksik.GORSEL, IcerikSablonlari.eksik(s, emptyMap(), setOf("restorantGorseli"), true))
        assertNull(IcerikSablonlari.eksik(s, emptyMap(), setOf("restorantGorseli", "menuGorseli"), true))
        assertEquals(IcerikSablonlari.Eksik.DOSYA, IcerikSablonlari.eksik(IcerikSablonlari.sablon(KatalogTuru.MUZIK), emptyMap(), emptySet(), false))
    }

    @Test
    fun bicimler() {
        assertEquals("7/1/2027", IcerikBicimleri.tarih(2027, 0, 7))
        assertEquals("09:05", IcerikBicimleri.saat(9, 5))
        assertEquals("Kapalı", IcerikBicimleri.calismaSaati(IcerikBicimleri.KAPALI, IcerikBicimleri.KAPALI))
        assertEquals("Başlangıç:09:00 Bitiş:22:00", IcerikBicimleri.calismaSaati("09:00", "22:00"))
        assertEquals("", IcerikBicimleri.tvFrekansi("11.0", "", "FEC:3/4", "V"))
        assertEquals("Frekans: 11.0 SR: 27500 FEC:3/4 V", IcerikBicimleri.tvFrekansi("11.0", "27500", "FEC:3/4", "V"))
    }

    @Test
    fun sinavDogrulamasi() {
        val tam = Soru("Ordu'nun simgesi?", listOf("Fındık", "Çay", "Elma", "Kivi"), "A")
        assertNull(TestOlusturViewModel.eksik(Sinav(List(10) { tam })))
        assertEquals("3. sorunun doğru cevabını işaretleyin",
            TestOlusturViewModel.eksik(Sinav(List(10) { if (it == 2) tam.copy(dogruCevap = "") else tam })))
        assertEquals("1. sorunun dört şıkkını da yazın",
            TestOlusturViewModel.eksik(Sinav(listOf(tam.copy(siklar = listOf("a", "b", "", "d"))))))
    }

    @Test
    fun macSkorMetni() {
        val m = Mac("1", "Samsunspor", "TFF 3. Lig", "", icSaha = false, tarihMs = 0, ordusporGol = 2, rakipGol = 1)
        assertEquals("Samsunspor 1 - 2 Orduspor", m.skorMetni)
        assertEquals("Orduspor - Samsunspor", m.copy(icSaha = true, ordusporGol = null).skorMetni)
    }
}
