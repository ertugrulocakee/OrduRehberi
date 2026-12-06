package com.ocak.ordu.feature.rehber.katalog

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.Etkinlik
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.feature.rehber.databinding.ActivityEtkinlikDetayiBinding

import android.os.Bundle
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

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
        etkinlikdetayiAlani.text = metin(MR.string.etkinligin_alani, icerik.alan)
        etkinlikdetayiAciklama.text = icerik.aciklama
        etkinlikdetayiBaslangic.text = metin(MR.string.etkinligin_baslangic_tarihi, icerik.baslangic)
        etkinlikdetayiBitis.text = metin(MR.string.etkinligin_bitis_tarihi, icerik.bitis)
        etkinligeRotaYap.isVisible = icerik.konum != null
        etkinlikDetayiResim.gorselYukle(icerik.gorsel)
    }
}
