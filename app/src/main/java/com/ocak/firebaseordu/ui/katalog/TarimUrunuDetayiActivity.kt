package com.ocak.firebaseordu.ui.katalog

import android.os.Bundle
import androidx.core.view.isVisible
import com.ocak.firebaseordu.domain.model.KatalogTuru
import com.ocak.firebaseordu.ui.ortak.gorselYukle
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.firebaseordu.databinding.ActivityTarimUrunuDetayiBinding
import com.ocak.firebaseordu.domain.model.TarimUrunu

@AndroidEntryPoint
class TarimUrunuDetayiActivity : KatalogDetayActivity<TarimUrunu>(KatalogTuru.TARIM) {

    private lateinit var b: ActivityTarimUrunuDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTarimUrunuDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)

        durumuBagla()
    }

    override fun goster(icerik: TarimUrunu) {
        with(b) {
        tarimDetayiTuru.text = "Tarım ürününün türü: ${icerik.ad}"
        tarimDetayiBakim.text = icerik.bakim
        tarimDetayiResim.gorselYukle(icerik.gorsel)
    }
}
