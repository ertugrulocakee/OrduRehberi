package com.ocak.ordu.feature.rehber.katalog

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.TarimUrunu
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.feature.rehber.databinding.ActivityTarimUrunuDetayiBinding

import android.os.Bundle
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TarimUrunuDetayiActivity : KatalogDetayActivity<TarimUrunu>(KatalogTuru.TARIM) {

    private lateinit var b: ActivityTarimUrunuDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTarimUrunuDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)

        durumuBagla()
    }

    override fun goster(icerik: TarimUrunu) = with(b) {
        tarimDetayiTuru.text = metin(MR.string.tarim_urununun_turu, icerik.ad)
        tarimDetayiBakim.text = icerik.bakim
        tarimDetayiResim.gorselYukle(icerik.gorsel)
    }
}
