package com.ocak.ordu.core.data

import com.ocak.ordu.core.data.repository.GoogleRotaRepository
import com.ocak.ordu.core.data.repository.HavaServisiYapilandirilmadi
import com.ocak.ordu.core.data.repository.OpenWeatherHavaRepository
import com.ocak.ordu.core.data.repository.RotaBulunamadi
import com.ocak.ordu.core.data.sunucu.Sunucu
import com.ocak.ordu.core.data.sunucu.SunucuHatasi
import com.ocak.ordu.core.domain.model.Konum
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Hava ve rota istekleri sunucu fonksiyonlarina dogru veriyle gider, yanit ve hatalar dogru cevrilir. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SunucuRepositoryTest {

    private class SahteSunucu(private val yanit: () -> JSONObject) : Sunucu {
        val cagrilar = mutableListOf<Pair<String, Map<String, Any?>>>()
        override suspend fun cagir(fonksiyon: String, veri: Map<String, Any?>): JSONObject {
            cagrilar += fonksiyon to veri
            return yanit()
        }
    }

    // Sunucunun dondurdugu yanit Map'tir; FirebaseSunucu onu JSONObject(Map) ile cevirir.
    private val havaYaniti = JSONObject(mapOf(
        "name" to "Ordu", "dt" to 1_700_000_000L,
        "main" to mapOf("temp" to 21.4, "feels_like" to 20.6, "temp_min" to 15.0, "temp_max" to 24.2, "pressure" to 1013, "humidity" to 60),
        "sys" to mapOf("country" to "TR", "sunrise" to 1_699_990_000L, "sunset" to 1_700_030_000L),
        "weather" to listOf(mapOf("description" to "açık")),
        "wind" to mapOf("speed" to 3.5),
    ))

    @Test
    fun havaSunucudanGelir() = runTest {
        val sunucu = SahteSunucu { havaYaniti }
        val hava = OpenWeatherHavaRepository(sunucu).orduHavasi()
        assertEquals("havaDurumu", sunucu.cagrilar.single().first)
        assertEquals("Ordu, TR", hava.yer)
        assertEquals("Açık", hava.aciklama)
        assertEquals(21, hava.sicaklik)
        assertEquals(13, hava.ruzgarKmSa)
    }

    @Test
    fun fonksiyonYoksaHavaYapilandirilmamisSayilir() = runTest {
        val repo = OpenWeatherHavaRepository(SahteSunucu { throw SunucuHatasi("NOT_FOUND", "yok") })
        assertThrows(HavaServisiYapilandirilmadi::class.java) { kotlinx.coroutines.runBlocking { repo.orduHavasi() } }
    }

    @Test
    fun rotaKonumlariGonderirVeCizgiyiCozer() = runTest {
        val sunucu = SahteSunucu {
            JSONObject(mapOf("status" to "OK", "routes" to listOf(mapOf("legs" to listOf(mapOf(
                "steps" to listOf(mapOf("polyline" to mapOf("points" to "_p~iF~ps|U_ulLnnqC_mqNvxq`@"))),
            ))))))
        }
        val yol = GoogleRotaRepository(sunucu).rota(Konum(40.98, 37.88), Konum(41.0, 37.9))
        val (ad, veri) = sunucu.cagrilar.single()
        assertEquals("rota", ad)
        assertEquals(mapOf("enlem" to 40.98, "boylam" to 37.88), veri["baslangic"])
        assertEquals(3, yol.size)
        assertEquals(38.5, yol.first().enlem, 1e-5)
    }

    @Test
    fun rotaYoksaAnlasilirHata() = runTest {
        val repo = GoogleRotaRepository(SahteSunucu { JSONObject(mapOf("status" to "ZERO_RESULTS", "routes" to emptyList<Any>())) })
        val hata = assertThrows(RotaBulunamadi::class.java) { kotlinx.coroutines.runBlocking { repo.rota(Konum(0.0, 0.0), Konum(1.0, 1.0)) } }
        assertEquals("Bu iki nokta arasında rota bulunamadı", hata.message)
    }
}
