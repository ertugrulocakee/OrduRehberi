package com.ocak.ordu.feature.rehber.katalog

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.Sanayi
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.feature.rehber.databinding.ActivitySanayiDetayiBinding

import android.os.Bundle
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SanayiDetayiActivity : KatalogDetayActivity<Sanayi>(KatalogTuru.SANAYI) {

    private lateinit var b: ActivitySanayiDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySanayiDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.sanayiyeRotaYap.setOnClickListener { rotaOlustur() }
        b.sanayidetayiTelefon.setOnClickListener { ara() }
        b.sanayidetayiWeb.setOnClickListener { webiAc() }
        durumuBagla()
    }

    override fun goster(icerik: Sanayi) = with(b) {
        sanayidetayiAd.text = icerik.ad
        sanayidetayiAlani.text = metin(MR.string.firmanin_icraat_alani, icerik.alan)
        sanayidetayiAciklama.text = icerik.aciklama
        sanayidetayiTelefon.isVisible = icerik.telefon.isNotBlank()
        sanayidetayiWeb.isVisible = icerik.web.isNotBlank()
        sanayiyeRotaYap.isVisible = icerik.konum != null
        sanayiDetayiResim.gorselYukle(icerik.gorsel)
    }
}
