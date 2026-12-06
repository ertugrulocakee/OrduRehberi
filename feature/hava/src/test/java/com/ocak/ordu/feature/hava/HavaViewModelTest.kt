package com.ocak.ordu.feature.hava

import com.ocak.ordu.core.data.repository.HavaServisiYapilandirilmadi
import com.ocak.ordu.core.domain.model.HavaDurumu
import com.ocak.ordu.core.testing.AnaDispatcherKurali
import com.ocak.ordu.core.testing.SahteHavaRepository
import org.json.JSONException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HavaViewModelTest {

    @get:Rule val anaDispatcher = AnaDispatcherKurali()

    private val hava = HavaDurumu("Ordu", "açık", 21, 20, 15, 24, 0L, 0L, 12, 1013, 60, 0L)

    @Test
    fun basariliYuklemeHazirOlur() {
        val vm = HavaViewModel(SahteHavaRepository(Result.success(hava)))
        assertEquals(HavaDurumuEkrani.Hazir(hava), vm.durum.value)
    }

    @Test
    fun anahtarYoksaAciklayiciHata() {
        val vm = HavaViewModel(SahteHavaRepository(Result.failure(HavaServisiYapilandirilmadi())))
        assertTrue((vm.durum.value as HavaDurumuEkrani.Hata).mesaj.contains("OPENWEATHER_API_KEY"))
    }

    @Test
    fun bozukYanitVeAgHatasiAyriMesajVerir() {
        val bozuk = HavaViewModel(SahteHavaRepository(Result.failure(JSONException("x"))))
        assertTrue((bozuk.durum.value as HavaDurumuEkrani.Hata).mesaj.startsWith("Hava bilgisi okunamadı"))
        val ag = HavaViewModel(SahteHavaRepository(Result.failure(IOException("yok"))))
        assertTrue((ag.durum.value as HavaDurumuEkrani.Hata).mesaj.contains("İnternet"))
    }

    @Test
    fun tekrarDenemeYenidenYukler() {
        val depo = SahteHavaRepository(Result.failure(IOException("yok")))
        val vm = HavaViewModel(depo)
        depo.sonuc = Result.success(hava)
        vm.yukle()
        assertEquals(HavaDurumuEkrani.Hazir(hava), vm.durum.value)
        assertEquals(2, depo.cagri)
    }
}
