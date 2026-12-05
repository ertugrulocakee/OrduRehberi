package com.ocak.firebaseordu.ui.katalog

import android.os.Bundle
import androidx.core.view.isVisible
import com.ocak.firebaseordu.domain.model.KatalogTuru
import com.ocak.firebaseordu.ui.ortak.gorselYukle
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.firebaseordu.databinding.ActivitySanayiDetayiBinding
import com.ocak.firebaseordu.domain.model.Sanayi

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

    override fun goster(icerik: Sanayi) {
        with(b) {
        sanayidetayiAd.text = icerik.ad
        sanayidetayiAlani.text = "Firmanın icraat alanı: ${icerik.alan}"
        sanayidetayiAciklama.text = icerik.aciklama
        sanayidetayiTelefon.isVisible = icerik.telefon.isNotBlank()
        sanayidetayiWeb.isVisible = icerik.web.isNotBlank()
        sanayiyeRotaYap.isVisible = icerik.konum != null
        sanayiDetayiResim.gorselYukle(icerik.gorsel)
    }
}
