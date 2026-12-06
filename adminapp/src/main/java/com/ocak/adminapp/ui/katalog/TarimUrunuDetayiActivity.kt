package com.ocak.adminapp.ui.katalog

import android.os.Bundle
import androidx.core.view.isVisible
import com.ocak.adminapp.domain.model.KatalogTuru
import com.ocak.adminapp.ui.ortak.gorselYukle
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.adminapp.databinding.ActivityTarimUrunuDetayiBinding
import com.ocak.adminapp.domain.model.TarimUrunu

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
        tarimDetayiTuru.text = "Tarım ürününün türü: ${icerik.ad}"
        tarimDetayiBakim.text = icerik.bakim
        tarimDetayiResim.gorselYukle(icerik.gorsel)
    }
}
