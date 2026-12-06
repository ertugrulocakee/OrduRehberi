package com.ocak.adminapp.ui.katalog

import android.os.Bundle
import androidx.core.view.isVisible
import com.ocak.adminapp.domain.model.KatalogTuru
import com.ocak.adminapp.ui.ortak.gorselYukle
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.adminapp.databinding.ActivityEtkinlikDetayiBinding
import com.ocak.adminapp.domain.model.Etkinlik

@AndroidEntryPoint
class EtkinlikDetayiActivity : KatalogDetayActivity<Etkinlik>(KatalogTuru.ETKINLIK) {

    private lateinit var b: ActivityEtkinlikDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityEtkinlikDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.etkinligeRotaYap.setOnClickListener { rotaOlustur() }
        durumuBagla()
    }

    override fun goster(icerik: Etkinlik) = with(b) {
        etkinlikdetayiAd.text = icerik.ad
        etkinlikdetayiAlani.text = "Etkinliğin alanı: ${icerik.alan}"
        etkinlikdetayiAciklama.text = icerik.aciklama
        etkinlikdetayiBaslangic.text = "Etkinliğin başlangıç tarihi: ${icerik.baslangic}"
        etkinlikdetayiBitis.text = "Etkinliğin bitiş tarihi: ${icerik.bitis}"
        etkinligeRotaYap.isVisible = icerik.konum != null
        etkinlikDetayiResim.gorselYukle(icerik.gorsel)
    }
}
