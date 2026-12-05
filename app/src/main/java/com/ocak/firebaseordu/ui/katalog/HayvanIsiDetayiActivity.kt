package com.ocak.firebaseordu.ui.katalog

import android.os.Bundle
import androidx.core.view.isVisible
import com.ocak.firebaseordu.domain.model.KatalogTuru
import com.ocak.firebaseordu.ui.ortak.gorselYukle
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.firebaseordu.databinding.ActivityHayvanDetayiBinding
import com.ocak.firebaseordu.domain.model.Hayvan

@AndroidEntryPoint
class HayvanIsiDetayiActivity : KatalogDetayActivity<Hayvan>(KatalogTuru.HAYVAN) {

    private lateinit var b: ActivityHayvanDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityHayvanDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)

        durumuBagla()
    }

    override fun goster(icerik: Hayvan) {
        with(b) {
        hayvanDetayiTuru.text = "Hayvanın türü: ${icerik.ad}"
        hayvanDetayiBakim.text = icerik.bakim
        hayvanDetayiResim.gorselYukle(icerik.gorsel)
    }
}
