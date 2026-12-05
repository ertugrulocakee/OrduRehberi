package com.ocak.firebaseordu.ui.katalog

import android.os.Bundle
import androidx.core.view.isVisible
import com.ocak.firebaseordu.domain.model.KatalogTuru
import com.ocak.firebaseordu.ui.ortak.gorselYukle
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.firebaseordu.databinding.ActivityOkulDetayiBinding
import com.ocak.firebaseordu.domain.model.Okul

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

    override fun goster(icerik: Okul) {
        with(b) {
        okuldetayiAd.text = icerik.ad
        okuldetayiSeviye.text = "Okulun eğitim seviyesi: ${icerik.seviye}"
        okuldetayiTur.text = "Okulun tipi: ${icerik.okulTuru}"
        okuldetayiAciklama.text = icerik.aciklama
        okuldetayiTelefon.isVisible = icerik.telefon.isNotBlank()
        okuldetayiWeb.isVisible = icerik.web.isNotBlank()
        okulaRotaYap.isVisible = icerik.konum != null
        okulDetayiResim.gorselYukle(icerik.gorsel)
    }
}
