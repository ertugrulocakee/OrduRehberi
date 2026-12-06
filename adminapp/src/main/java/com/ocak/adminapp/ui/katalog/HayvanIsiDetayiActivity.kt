package com.ocak.adminapp.ui.katalog

import android.os.Bundle
import androidx.core.view.isVisible
import com.ocak.adminapp.domain.model.KatalogTuru
import com.ocak.adminapp.ui.ortak.gorselYukle
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.adminapp.databinding.ActivityHayvanDetayiBinding
import com.ocak.adminapp.domain.model.Hayvan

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
        hayvanDetayiTuru.text = "Hayvanın türü: ${icerik.ad}"
        hayvanDetayiBakim.text = icerik.bakim
        hayvanDetayiResim.gorselYukle(icerik.gorsel)
    }
}
