package com.ocak.ordu.feature.rehber.katalog

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.Hayvan
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.feature.rehber.databinding.ActivityHayvanDetayiBinding

import android.os.Bundle
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HayvanIsiDetayiActivity : KatalogDetayActivity<Hayvan>(KatalogTuru.HAYVAN) {

    private lateinit var b: ActivityHayvanDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityHayvanDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)

        durumuBagla()
    }

    override fun goster(icerik: Hayvan) = with(b) {
        hayvanDetayiTuru.text = metin(MR.string.hayvanin_turu, icerik.ad)
        hayvanDetayiBakim.text = icerik.bakim
        hayvanDetayiResim.gorselYukle(icerik.gorsel)
    }
}
