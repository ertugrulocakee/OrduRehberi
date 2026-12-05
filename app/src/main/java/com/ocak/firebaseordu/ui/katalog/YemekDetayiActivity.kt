package com.ocak.firebaseordu.ui.katalog

import android.os.Bundle
import androidx.core.view.isVisible
import com.ocak.firebaseordu.domain.model.KatalogTuru
import com.ocak.firebaseordu.ui.ortak.gorselYukle
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.firebaseordu.databinding.ActivityYemekDetayiBinding
import com.ocak.firebaseordu.domain.model.Yemek

@AndroidEntryPoint
class YemekDetayiActivity : KatalogDetayActivity<Yemek>(KatalogTuru.YEMEK) {

    private lateinit var b: ActivityYemekDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityYemekDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)

        durumuBagla()
    }

    override fun goster(icerik: Yemek) {
        with(b) {
        yemekDetayiAd.text = icerik.ad
        yemekDetayiTuru.text = "Yemeğin çeşidi: ${icerik.cesit}"
        yemekDetayiMalzeme.text = icerik.malzemeler
        yemekDetayiTarif.text = icerik.tarif
        yemekDetayiResim.gorselYukle(icerik.gorsel)
    }
}
