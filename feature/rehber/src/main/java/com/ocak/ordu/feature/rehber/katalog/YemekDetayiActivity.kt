package com.ocak.ordu.feature.rehber.katalog

import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.Yemek
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.feature.rehber.databinding.ActivityYemekDetayiBinding

import android.os.Bundle
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class YemekDetayiActivity : KatalogDetayActivity<Yemek>(KatalogTuru.YEMEK) {

    private lateinit var b: ActivityYemekDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityYemekDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)

        durumuBagla()
    }

    override fun goster(icerik: Yemek) = with(b) {
        yemekDetayiAd.text = icerik.ad
        yemekDetayiTuru.text = "Yemeğin çeşidi: ${icerik.cesit}"
        yemekDetayiMalzeme.text = icerik.malzemeler
        yemekDetayiTarif.text = icerik.tarif
        yemekDetayiResim.gorselYukle(icerik.gorsel)
    }
}
