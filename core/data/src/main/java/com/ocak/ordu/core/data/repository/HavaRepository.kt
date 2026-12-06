package com.ocak.ordu.core.data.repository

import com.ocak.ordu.core.data.R
import com.ocak.ordu.core.data.metin.metin

import com.ocak.ordu.core.data.sunucu.Sunucu
import com.ocak.ordu.core.data.sunucu.SunucuHatasi
import com.ocak.ordu.core.domain.model.HavaDurumu

import org.json.JSONObject
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

class HavaServisiYapilandirilmadi : IllegalStateException() {
    override val message: String get() = metin(R.string.veri_hava_servisi_yok)
}

interface HavaRepository {
    suspend fun orduHavasi(): HavaDurumu
}

/**
 * OpenWeather verisi sunucudaki `havaDurumu` fonksiyonundan gelir; API anahtari uygulamada bulunmaz.
 * Fonksiyon OpenWeather'in yanitini oldugu gibi dondurur, burada [coz] ile cozulur.
 */
@Singleton
class OpenWeatherHavaRepository @Inject constructor(private val sunucu: Sunucu) : HavaRepository {

    override suspend fun orduHavasi(): HavaDurumu = try {
        coz(sunucu.cagir("havaDurumu"))
    } catch (e: SunucuHatasi) {
        // NOT_FOUND: fonksiyon deploy edilmemis; FAILED_PRECONDITION: anahtar tanimlanmamis.
        if (e.kod == "NOT_FOUND" || e.kod == "FAILED_PRECONDITION") throw HavaServisiYapilandirilmadi() else throw e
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
