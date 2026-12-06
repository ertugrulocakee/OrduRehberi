package com.ocak.firebaseordu.ui.hava

import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.view.isVisible
import com.ocak.firebaseordu.databinding.ActivityHavaBinding
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import com.ocak.firebaseordu.ui.ortak.topla
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@AndroidEntryPoint
class HavaActivity : TemelActivity() {

    private val vm: HavaViewModel by viewModels()
    private val turkce = Locale("tr", "TR")
    private val istanbulSaati = TimeZone.getTimeZone("Europe/Istanbul")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityHavaBinding.inflate(layoutInflater)
        setContentView(b.root)
        supportActionBar?.title = "Ordu Hava Durumu"
        b.errorText.setOnClickListener { vm.yukle() }

        val tarihBicimi = SimpleDateFormat("d MMMM yyyy, HH:mm", turkce).apply { timeZone = istanbulSaati }
        val saatBicimi = SimpleDateFormat("HH:mm", turkce).apply { timeZone = istanbulSaati }

        topla(vm.durum) { d ->
            b.loader.isVisible = d is HavaDurumuEkrani.Yukleniyor
            b.mainContainer.isVisible = d is HavaDurumuEkrani.Hazir
            b.errorText.isVisible = d is HavaDurumuEkrani.Hata
            when (d) {
                is HavaDurumuEkrani.Hata -> b.errorText.text = d.mesaj
                is HavaDurumuEkrani.Hazir -> with(d.hava) {
                    b.address.text = yer
                    b.updatedAt.text = "Son güncelleme: ${tarihBicimi.format(Date(guncellemeMs))}"
                    b.status.text = hissedilen?.let { "$aciklama • Hissedilen ${it}°C" } ?: aciklama
                    b.temp.text = "$sicaklik°C"
                    b.tempMin.text = "En düşük: $enDusuk°C"
                    b.tempMax.text = "En yüksek: $enYuksek°C"
                    b.sunrise.text = saatBicimi.format(Date(gunDogumuMs))
                    b.sunset.text = saatBicimi.format(Date(gunBatimiMs))
                    b.wind.text = "$ruzgarKmSa km/sa"
                    b.pressure.text = "$basincHpa hPa"
                    b.humidity.text = "%$nemYuzde"
                }
                HavaDurumuEkrani.Yukleniyor -> Unit
            }
        }
    }
}
