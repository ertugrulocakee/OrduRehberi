package com.ocak.firebaseordu.data.repository

import com.ocak.firebaseordu.BuildConfig
import com.ocak.firebaseordu.di.IoDispatcher
import com.ocak.firebaseordu.domain.model.HavaDurumu
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

class HavaServisiYapilandirilmadi : IllegalStateException("Hava durumu servisi yapılandırılmamış.\n(OPENWEATHER_API_KEY eksik)")

interface HavaRepository {
    suspend fun orduHavasi(): HavaDurumu
}

/** OpenWeather anahtari local.properties dosyasindaki OPENWEATHER_API_KEY ile BuildConfig'e gelir. */
@Singleton
class OpenWeatherHavaRepository @Inject constructor(
    @IoDispatcher private val io: CoroutineDispatcher,
) : HavaRepository {

    override suspend fun orduHavasi(): HavaDurumu {
        val anahtar = BuildConfig.OPENWEATHER_API_KEY
        if (anahtar.isBlank()) throw HavaServisiYapilandirilmadi()
        val json = withContext(io) {
            val baglanti = URL("https://api.openweathermap.org/data/2.5/weather?q=Ordu,TR&units=metric&lang=tr&appid=$anahtar")
                .openConnection() as HttpURLConnection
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
        private val turkce = Locale("tr", "TR")

        fun coz(json: JSONObject): HavaDurumu {
            val main = json.getJSONObject("main")
            val sys = json.getJSONObject("sys")
            val hissedilen = main.optDouble("feels_like", Double.NaN)
            return HavaDurumu(
                yer = "${json.getString("name")}, ${sys.getString("country")}",
                aciklama = json.getJSONArray("weather").getJSONObject(0).getString("description")
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(turkce) else it.toString() },
                sicaklik = main.getDouble("temp").roundToInt(),
                hissedilen = if (hissedilen.isNaN()) null else hissedilen.roundToInt(),
                enDusuk = main.getDouble("temp_min").roundToInt(),
                enYuksek = main.getDouble("temp_max").roundToInt(),
                gunDogumuMs = sys.getLong("sunrise") * 1000,
                gunBatimiMs = sys.getLong("sunset") * 1000,
                ruzgarKmSa = (json.getJSONObject("wind").getDouble("speed") * 3.6).roundToInt(),
                basincHpa = main.getInt("pressure"),
                nemYuzde = main.getInt("humidity"),
                guncellemeMs = json.getLong("dt") * 1000,
            )
        }
    }
}
