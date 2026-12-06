package com.ocak.ordu.feature.rehber.katalog

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.Spor
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.feature.rehber.databinding.ActivitySporDetayiBinding

import android.os.Bundle
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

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
        sporDetayiAlan.text = metin(MR.string.ilgilenilen_spor_dali, icerik.alan)
        sporDetayiAciklama.text = icerik.aciklama
        sporDetayiResim.gorselYukle(icerik.gorsel)
    }
}
