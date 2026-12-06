package com.ocak.firebaseordu.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.ocak.firebaseordu.domain.model.KullaniciProfili
import com.ocak.firebaseordu.ui.profil.ProfilFragment
import com.ocak.firebaseordu.ui.profil.ProfilViewModel
import com.ocak.ordu.core.testing.AnaDispatcherKurali
import com.ocak.ordu.core.testing.SahteOturumRepository
import com.ocak.ordu.core.ui.EkranOlayi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ProfilViewModelTest {

    @get:Rule val anaDispatcher = AnaDispatcherKurali()

    private val sosyal = SahteSosyalRepository()
    private val oturum = SahteOturumRepository(SahteOturumRepository.AYSE)

    private fun vm(uid: String?) = ProfilViewModel(
        SavedStateHandle(listOfNotNull(uid?.let { ProfilFragment.UID to it }).toMap()),
        sosyal, SahteDegerlendirmeRepository(), oturum,
    )

    @Test
    fun uidVerilmezseKendiProfilimAcilir() = runTest {
        sosyal.gonderiler.value = listOf(gonderi("g1", "u1"), gonderi("g2", "u2"))
        val vm = vm(null)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.durum.collect {} }
        assertTrue(vm.durum.value.kendiProfilim)
        assertEquals(listOf("g1"), vm.durum.value.gonderiler.map { it.id })
    }

    @Test
    fun oturumYoksaGirisIstenir() {
        oturum.kullanici.value = null
        assertTrue(vm(null).durum.value.girisYok)
    }

    @Test
    fun baskasiTakipEdilir() = runTest {
        sosyal.profiller.value = mapOf("u2" to KullaniciProfili("u2", "Ali", "", emptyList(), emptyList()))
        val vm = vm("u2")
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.durum.collect {} }
        assertFalse(vm.durum.value.kendiProfilim)
        vm.takipDegistir()
        assertEquals(listOf("takip:u2:true"), sosyal.cagrilar)
        assertEquals(EkranOlayi.Mesaj("Ali takip ediliyor"), vm.olaylar.first())
        assertFalse(vm.durum.value.takipIslemi)
    }

    @Test
    fun kendiniTakipEdemezsin() = runTest {
        val vm = vm("u1")
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.durum.collect {} }
        vm.takipDegistir()
        assertTrue(sosyal.cagrilar.isEmpty())
    }
}
