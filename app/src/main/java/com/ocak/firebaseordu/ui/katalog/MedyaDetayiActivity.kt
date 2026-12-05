package com.ocak.firebaseordu.ui.katalog

import android.os.Bundle
import androidx.core.view.isVisible
import com.ocak.firebaseordu.domain.model.KatalogTuru
import com.ocak.firebaseordu.ui.ortak.gorselYukle
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.firebaseordu.databinding.ActivityMedyaDetayiBinding
import com.ocak.firebaseordu.domain.model.Medya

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

    override fun goster(icerik: Medya) {
        with(b) {
        medyaDetayiAd.text = icerik.ad
        medyaDetayiTuru.text = "Medyanın türü: ${icerik.medyaTuru}"
        medyaDetayiFrekans.isVisible = icerik.medyaTuru == "Televizyon" || icerik.medyaTuru == "Radyo"
        medyaDetayiFrekans.text = "${icerik.ad} ${icerik.frekans}"
        medyaDetayiAciklama.text = icerik.aciklama
        medyaDetayiWeb.isVisible = icerik.web.isNotBlank()
        medyaDetayiResim.gorselYukle(icerik.gorsel)
    }
}
