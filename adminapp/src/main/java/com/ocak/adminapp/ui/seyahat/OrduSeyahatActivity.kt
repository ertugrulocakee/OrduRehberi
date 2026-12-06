package com.ocak.adminapp.ui.seyahat

import android.os.Bundle
import com.ocak.adminapp.databinding.ActivityLokasyonlarBinding
import com.ocak.adminapp.domain.model.KatalogTuru
import com.ocak.adminapp.ui.ortak.KatalogGezinme
import com.ocak.adminapp.ui.ortak.TemelActivity

/** Seyahat kategorileri: gezi yerleri, istasyonlar, oteller, restoranlar. */
class OrduSeyahatActivity : TemelActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityLokasyonlarBinding.inflate(layoutInflater)
        setContentView(b.root)
        mapOf(
            b.imageButton4 to KatalogTuru.MEKAN, b.imageButtonBus to KatalogTuru.ISTASYON,
            b.imageButtonHotel to KatalogTuru.OTEL, b.imageButtonRestaurant to KatalogTuru.RESTORAN,
        ).forEach { (dugme, tur) -> dugme.setOnClickListener { KatalogGezinme.listeyiAc(this, tur) } }
    }
}
