package com.ocak.ordu.core.data.repository

import com.ocak.ordu.core.data.di.HaritaAnahtari
import com.ocak.ordu.core.data.di.IoDispatcher
import com.ocak.ordu.core.domain.Polyline
import com.ocak.ordu.core.domain.model.Konum
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

class RotaBulunamadi(mesaj: String) : IllegalStateException(mesaj)

/** Iki nokta arasindaki surus rotasi. */
interface RotaRepository {
    /** Rotanin noktalari (baslangictan varisa); bulunamazsa [RotaBulunamadi] firlatir. */
    suspend fun rota(baslangic: Konum, varis: Konum): List<Konum>
}

/** Google Directions API; anahtar uygulamanin google_maps_key kaynagindan gelir. */
@Singleton
class GoogleRotaRepository @Inject constructor(
    @HaritaAnahtari private val anahtar: String,
    @IoDispatcher private val io: CoroutineDispatcher,
) : RotaRepository {

    override suspend fun rota(baslangic: Konum, varis: Konum): List<Konum> {
        if (anahtar.isBlank() || anahtar == "YOUR_KEY_HERE") throw RotaBulunamadi("Harita servisi yapılandırılmamış")
        val json = withContext(io) {
            val adres = "https://maps.googleapis.com/maps/api/directions/json" +
                "?origin=${baslangic.enlem},${baslangic.boylam}&destination=${varis.enlem},${varis.boylam}" +
                "&mode=driving&key=$anahtar"
            val baglanti = URL(adres).openConnection() as HttpURLConnection
            try {
                baglanti.connectTimeout = 10_000
                baglanti.readTimeout = 10_000
                check(baglanti.responseCode == HttpURLConnection.HTTP_OK) { "HTTP ${baglanti.responseCode}" }
                baglanti.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
                baglanti.disconnect()
            }
        }
        return coz(JSONObject(json))
    }

    companion object {
        /** Directions yanitindaki ilk rotanin adimlarini tek cizgiye cevirir. */
        fun coz(json: JSONObject): List<Konum> {
            val durum = json.optString("status")
            if (durum != "OK") throw RotaBulunamadi(if (durum == "ZERO_RESULTS") "Bu iki nokta arasında rota bulunamadı" else "Rota alınamadı ($durum)")
            val adimlar = json.getJSONArray("routes").getJSONObject(0)
                .getJSONArray("legs").getJSONObject(0).getJSONArray("steps")
            return buildList {
                for (i in 0 until adimlar.length()) {
                    val adim = adimlar.getJSONObject(i)
                    addAll(Polyline.coz(adim.getJSONObject("polyline").getString("points")))
                }
            }
        }
    }
}
