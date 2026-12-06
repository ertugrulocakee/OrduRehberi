package com.ocak.adminapp.ui.katalog

import android.os.Bundle
import androidx.core.view.isVisible
import com.ocak.adminapp.domain.model.KatalogTuru
import com.ocak.adminapp.ui.ortak.gorselYukle
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.adminapp.databinding.ActivityYemekDetayiBinding
import com.ocak.adminapp.domain.model.Yemek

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
