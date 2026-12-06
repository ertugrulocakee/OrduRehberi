package com.ocak.ordu.feature.rehber

import androidx.lifecycle.SavedStateHandle
import com.ocak.ordu.core.data.repository.GoogleRotaRepository
import com.ocak.ordu.core.data.repository.RotaBulunamadi
import com.ocak.ordu.core.domain.model.Konum
import com.ocak.ordu.core.testing.AnaDispatcherKurali
import com.ocak.ordu.core.testing.SahteRotaRepository
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.feature.rehber.seyahat.RotaViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RotaTest {

    @get:Rule val anaDispatcher = AnaDispatcherKurali()

    private val ekler = mapOf(
        RotaViewModel.EK_VARIS_ADI to "Boztepe",
        RotaViewModel.EK_VARIS_ENLEM to "40.97", RotaViewModel.EK_VARIS_BOYLAM to "37.86",
        RotaViewModel.EK_BASLANGIC_ENLEM to "40.98", RotaViewModel.EK_BASLANGIC_BOYLAM to "37.88",
    )

    @Test
    fun rotaYuklenir() {
        val yol = listOf(Konum(40.98, 37.88), Konum(40.97, 37.86))
        val depo = SahteRotaRepository(Result.success(yol))
        val vm = RotaViewModel(SavedStateHandle(ekler), depo)
        assertEquals(yol, vm.durum.value.yol)
        assertEquals("Boztepe", vm.durum.value.varisAdi)
        assertFalse(vm.durum.value.yukleniyor)
        assertEquals(listOf(Konum(40.98, 37.88) to Konum(40.97, 37.86)), depo.istekler)
    }

    @Test
    fun rotaBulunamazsaMesaj() = runTest {
        val vm = RotaViewModel(SavedStateHandle(ekler), SahteRotaRepository(Result.failure(RotaBulunamadi("Rota yok"))))
        assertEquals(EkranOlayi.Mesaj("Rota yok"), vm.olaylar.first())
        assertTrue(vm.durum.value.yol.isEmpty())
    }

    @Test
    fun konumEksikseIstekYapilmaz() = runTest {
        val depo = SahteRotaRepository()
        val vm = RotaViewModel(SavedStateHandle(mapOf(RotaViewModel.EK_VARIS_ADI to "Boztepe")), depo)
        assertEquals(EkranOlayi.Mesaj("Rota için konum bilgisi eksik"), vm.olaylar.first())
        assertTrue(depo.istekler.isEmpty())
    }

    @Test
    fun directionsYanitiCozulur() {
        val json = JSONObject("""
            {"status":"OK","routes":[{"legs":[{"steps":[
              {"polyline":{"points":"_p~iF~ps|U_ulLnnqC"}},
              {"polyline":{"points":"_mqNvxq`@"}}
            ]}]}]}
        """)
        val yol = GoogleRotaRepository.coz(json)
        assertEquals(Konum(38.5, -120.2), yol.first())
        assertEquals(3, yol.size)
    }

    @Test(expected = RotaBulunamadi::class)
    fun sonucYoksaHata() {
        GoogleRotaRepository.coz(JSONObject("""{"status":"ZERO_RESULTS","routes":[]}"""))
    }
}
