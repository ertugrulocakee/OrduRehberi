package com.ocak.adminapp.ui.katalog

import android.os.Bundle
import androidx.core.view.isVisible
import com.ocak.adminapp.domain.model.KatalogTuru
import com.ocak.adminapp.ui.ortak.gorselYukle
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.adminapp.databinding.ActivitySporDetayiBinding
import com.ocak.adminapp.domain.model.Spor

@AndroidEntryPoint
class SporDetayiActivity : KatalogDetayActivity<Spor>(KatalogTuru.SPOR) {

    private lateinit var b: ActivitySporDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySporDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)

        durumuBagla()
    }

    override fun goster(icerik: Spor) = with(b) {
        sporDetayiAd.text = icerik.ad
        sporDetayiTuru.text = icerik.sporTuru
        sporDetayiAlan.text = "İlgilenilen spor dalı: ${icerik.alan}"
        sporDetayiAciklama.text = icerik.aciklama
        sporDetayiResim.gorselYukle(icerik.gorsel)
    }
}
