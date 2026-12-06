package com.ocak.ordu.feature.rehber.katalog

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.Okul
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.feature.rehber.databinding.ActivityOkulDetayiBinding

import android.os.Bundle
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OkulDetayiActivity : KatalogDetayActivity<Okul>(KatalogTuru.OKUL) {

    private lateinit var b: ActivityOkulDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityOkulDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.okulaRotaYap.setOnClickListener { rotaOlustur() }
        b.okuldetayiTelefon.setOnClickListener { ara() }
        b.okuldetayiWeb.setOnClickListener { webiAc() }
        durumuBagla()
    }

    override fun goster(icerik: Okul) = with(b) {
        okuldetayiAd.text = icerik.ad
        okuldetayiSeviye.text = metin(MR.string.okulun_egitim_seviyesi, icerik.seviye)
        okuldetayiTur.text = metin(MR.string.okulun_tipi, icerik.okulTuru)
        okuldetayiAciklama.text = icerik.aciklama
        okuldetayiTelefon.isVisible = icerik.telefon.isNotBlank()
        okuldetayiWeb.isVisible = icerik.web.isNotBlank()
        okulaRotaYap.isVisible = icerik.konum != null
        okulDetayiResim.gorselYukle(icerik.gorsel)
    }
}
