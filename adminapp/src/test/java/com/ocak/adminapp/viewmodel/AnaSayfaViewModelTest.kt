package com.ocak.adminapp.viewmodel

import com.ocak.adminapp.data.repository.OrnekVeriRepository
import com.ocak.adminapp.data.repository.YoneticiYetkisi
import com.ocak.adminapp.ui.deneyim.AnaSayfaOlayi
import com.ocak.adminapp.ui.deneyim.AnaSayfaViewModel
import com.ocak.ordu.core.testing.AnaDispatcherKurali
import com.ocak.ordu.core.testing.SahteOturumRepository

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AnaSayfaViewModelTest {

    @get:Rule val anaDispatcher = AnaDispatcherKurali()

    private class SahteYetki(private val yonetici: Boolean) : YoneticiYetkisi {
        var hesaplanan = 0
        override suspend fun tazele() = yonetici
        override suspend fun puanOzetleriniYenile() = 12.also { hesaplanan++ }
    }

    private object BosOrnekVeri : OrnekVeriRepository {
        override suspend fun yukle(ilerleme: (String) -> Unit) = ""
        override suspend fun kaldir(ilerleme: (String) -> Unit) = ""
    }

    private fun vm(yetki: YoneticiYetkisi) = AnaSayfaViewModel(SahteOturumRepository(), BosOrnekVeri, yetki)

    @Test
    fun yetkisizHesapUyarilir() = runTest {
        assertEquals(AnaSayfaOlayi.YetkiYok, vm(SahteYetki(false)).olaylar.first())
    }

    @Test
    fun yoneticiyeUyariGosterilmez() = runTest {
        assertNull(withTimeoutOrNull(200) { vm(SahteYetki(true)).olaylar.first() })
    }

    @Test
    fun puanOzetleriHesaplatilir() = runTest {
        val yetki = SahteYetki(true)
        val v = vm(yetki)
        v.puanOzetleriniYenile()
        assertEquals(AnaSayfaOlayi.Mesaj("Puanlar hesaplanıyor…"), v.olaylar.first())
        assertEquals(AnaSayfaOlayi.Mesaj("12 mekanın puanı güncellendi"), v.olaylar.first())
        assertEquals(1, yetki.hesaplanan)
    }
}
