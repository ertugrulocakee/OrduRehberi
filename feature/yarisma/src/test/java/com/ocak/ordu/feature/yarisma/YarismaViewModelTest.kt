package com.ocak.ordu.feature.yarisma

import com.ocak.ordu.core.ui.sinavUnvani

import androidx.lifecycle.SavedStateHandle
import com.ocak.ordu.core.domain.model.Sinav
import com.ocak.ordu.core.domain.model.Soru
import com.ocak.ordu.core.testing.AnaDispatcherKurali
import com.ocak.ordu.core.testing.SahteYarismaRepository
import com.ocak.ordu.core.ui.EkranOlayi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class YarismaViewModelTest {

    @get:Rule val anaDispatcher = AnaDispatcherKurali()

    private val sinav = Sinav(listOf(
        Soru("Ordu'nun simgesi?", listOf("Fındık", "Çay", "Elma", "Kiraz"), "A"),
        Soru("Boztepe nerede?", listOf("Trabzon", "Ordu", "Rize", "Giresun"), "B"),
    ))
    private val kayitli = SavedStateHandle()

    private fun vm() = YarismaViewModel(kayitli, SahteYarismaRepository(sinav))

    @Test
    fun eksikCevaplaBitirilemez() = runTest {
        val vm = vm()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.sinav.collect {} }
        vm.cevapla(0, "A")
        vm.bitir()
        assertEquals(EkranOlayi.Mesaj("Çözülmemiş soru var!"), vm.olaylar.first())
        assertNull(vm.sonuc.value)
    }

    @Test
    fun puanVeUnvanHesaplanir() = runTest {
        val vm = vm()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.sinav.collect {} }
        vm.cevapla(0, "A")
        vm.cevapla(1, "C")
        vm.bitir()
        assertEquals("50 / 100\n${sinavUnvani(50)}", vm.sonuc.value)
    }

    @Test
    fun secimlerEkranDonuncaKorunur() {
        vm().cevapla(1, "D")
        // Ayni SavedStateHandle ile yeniden kurulan ViewModel secimi hatirlar.
        assertEquals(mapOf(1 to "D"), vm().secimler)
    }
}
