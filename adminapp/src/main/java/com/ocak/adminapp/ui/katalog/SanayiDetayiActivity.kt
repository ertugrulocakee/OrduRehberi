package com.ocak.adminapp.ui.katalog

import android.os.Bundle
import androidx.core.view.isVisible
import com.ocak.adminapp.domain.model.KatalogTuru
import com.ocak.adminapp.ui.ortak.gorselYukle
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.adminapp.databinding.ActivitySanayiDetayiBinding
import com.ocak.adminapp.domain.model.Sanayi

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
        sanayidetayiAlani.text = "Firmanın icraat alanı: ${icerik.alan}"
        sanayidetayiAciklama.text = icerik.aciklama
        sanayidetayiTelefon.isVisible = icerik.telefon.isNotBlank()
        sanayidetayiWeb.isVisible = icerik.web.isNotBlank()
        sanayiyeRotaYap.isVisible = icerik.konum != null
        sanayiDetayiResim.gorselYukle(icerik.gorsel)
    }
}
