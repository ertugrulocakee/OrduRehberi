package com.ocak.ordu.feature.rehber.seyahat

import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.yonlendirici
import com.ocak.ordu.feature.rehber.databinding.ActivityLokasyonlarBinding

import android.os.Bundle

/** Seyahat kategorileri: gezi yerleri, istasyonlar, oteller, restoranlar. */
class OrduSeyahatActivity : TemelActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityLokasyonlarBinding.inflate(layoutInflater)
        setContentView(b.root)
        mapOf(
            b.imageButton4 to KatalogTuru.MEKAN, b.imageButtonBus to KatalogTuru.ISTASYON,
            b.imageButtonHotel to KatalogTuru.OTEL, b.imageButtonRestaurant to KatalogTuru.RESTORAN,
        ).forEach { (dugme, tur) -> dugme.setOnClickListener { startActivity(yonlendirici.katalogListesi(this, tur)) } }
    }
}
