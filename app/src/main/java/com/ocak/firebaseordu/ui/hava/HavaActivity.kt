package com.ocak.firebaseordu.ui.hava

import com.ocak.firebaseordu.BuildConfig
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ocak.firebaseordu.databinding.ActivityHavaBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

/**
 * Ordu icin anlik hava durumunu OpenWeatherMap uzerinden gosterir.
 *
 * API anahtari kaynak koda gomulu degildir; proje kokundeki local.properties
 * dosyasina `OPENWEATHER_API_KEY=...` satiri eklenerek BuildConfig'e aktarilir.
 */
class HavaActivity : TemelActivity() {

    private lateinit var binding: ActivityHavaBinding

    private val turkce = Locale("tr", "TR")
    private val istanbulSaati = TimeZone.getTimeZone("Europe/Istanbul")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHavaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "Ordu Hava Durumu"

        binding.errorText.setOnClickListener { havaDurumunuYukle() }
        havaDurumunuYukle()
    }

    private fun havaDurumunuYukle() {
        binding.loader.visibility = View.VISIBLE
        binding.mainContainer.visibility = View.GONE
        binding.errorText.visibility = View.GONE

        if (BuildConfig.OPENWEATHER_API_KEY.isBlank()) {
            hataGoster("Hava durumu servisi yapılandırılmamış.\n(OPENWEATHER_API_KEY eksik)")
            return
        }

        lifecycleScope.launch {
            val sonuc = runCatching { withContext(Dispatchers.IO) { veriIndir() } }
            sonuc.onSuccess { json ->
                runCatching { ekranaYaz(json) }
                    .onFailure { hataGoster("Hava bilgisi okunamadı.\nTekrar denemek için dokunun.") }
            }.onFailure {
                hataGoster("Hava bilgisi alınamadı!\nİnternet bağlantınızı kontrol edip tekrar denemek için dokunun.")
            }
        }
    }

    private fun veriIndir(): JSONObject {
        val adres = "https://api.openweathermap.org/data/2.5/weather" +
                "?q=Ordu,TR&units=metric&lang=tr&appid=${BuildConfig.OPENWEATHER_API_KEY}"
        val baglanti = URL(adres).openConnection() as HttpURLConnection
        try {
            baglanti.connectTimeout = 10_000
            baglanti.readTimeout = 10_000
            if (baglanti.responseCode != HttpURLConnection.HTTP_OK) {
                throw IllegalStateException("HTTP ${baglanti.responseCode}")
            }
            return JSONObject(baglanti.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
        } finally {
            baglanti.disconnect()
        }
    }

    private fun ekranaYaz(json: JSONObject) {
        val main = json.getJSONObject("main")
        val sys = json.getJSONObject("sys")
        val wind = json.getJSONObject("wind")
        val weather = json.getJSONArray("weather").getJSONObject(0)

        val tarihBicimi = SimpleDateFormat("d MMMM yyyy, HH:mm", turkce).apply { timeZone = istanbulSaati }
        val saatBicimi = SimpleDateFormat("HH:mm", turkce).apply { timeZone = istanbulSaati }

        val aciklama = weather.getString("description")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(turkce) else it.toString() }
        val hissedilen = main.optDouble("feels_like", Double.NaN)

        binding.address.text = "${json.getString("name")}, ${sys.getString("country")}"
        binding.updatedAt.text = "Son güncelleme: ${tarihBicimi.format(Date(json.getLong("dt") * 1000))}"
        binding.status.text = if (hissedilen.isNaN()) aciklama
        else "$aciklama • Hissedilen ${hissedilen.roundToInt()}°C"
        binding.temp.text = "${main.getDouble("temp").roundToInt()}°C"
        binding.tempMin.text = "En düşük: ${main.getDouble("temp_min").roundToInt()}°C"
        binding.tempMax.text = "En yüksek: ${main.getDouble("temp_max").roundToInt()}°C"
        binding.sunrise.text = saatBicimi.format(Date(sys.getLong("sunrise") * 1000))
        binding.sunset.text = saatBicimi.format(Date(sys.getLong("sunset") * 1000))
        binding.wind.text = "${(wind.getDouble("speed") * 3.6).roundToInt()} km/sa"
        binding.pressure.text = "${main.getInt("pressure")} hPa"
        binding.humidity.text = "%${main.getInt("humidity")}"

        binding.loader.visibility = View.GONE
        binding.mainContainer.visibility = View.VISIBLE
    }

    private fun hataGoster(mesaj: String) {
        binding.loader.visibility = View.GONE
        binding.mainContainer.visibility = View.GONE
        binding.errorText.text = mesaj
        binding.errorText.visibility = View.VISIBLE
    }
}
