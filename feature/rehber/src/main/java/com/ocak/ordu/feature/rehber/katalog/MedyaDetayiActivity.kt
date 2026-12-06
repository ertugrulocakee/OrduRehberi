package com.ocak.ordu.feature.rehber.katalog

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.Medya
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.feature.rehber.databinding.ActivityMedyaDetayiBinding

import android.os.Bundle
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MedyaDetayiActivity : KatalogDetayActivity<Medya>(KatalogTuru.MEDYA) {

    private lateinit var b: ActivityMedyaDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMedyaDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.medyaDetayiWeb.setOnClickListener { webiAc() }
        durumuBagla()
    }

    override fun goster(icerik: Medya) = with(b) {
        medyaDetayiAd.text = icerik.ad
        medyaDetayiTuru.text = metin(MR.string.medyanin_turu, icerik.medyaTuru)
        medyaDetayiFrekans.isVisible = icerik.medyaTuru == "Televizyon" || icerik.medyaTuru == "Radyo"
        medyaDetayiFrekans.text = "${icerik.ad} ${icerik.frekans}"
        medyaDetayiAciklama.text = icerik.aciklama
        medyaDetayiWeb.isVisible = icerik.web.isNotBlank()
        medyaDetayiResim.gorselYukle(icerik.gorsel)
    }
}
