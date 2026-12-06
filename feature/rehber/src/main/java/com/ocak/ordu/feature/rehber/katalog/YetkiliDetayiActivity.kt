package com.ocak.ordu.feature.rehber.katalog

import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.Yetkili
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.feature.rehber.databinding.ActivityYetkiliDetayiBinding

import android.os.Bundle
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class YetkiliDetayiActivity : KatalogDetayActivity<Yetkili>(KatalogTuru.YETKILI) {

    private lateinit var b: ActivityYetkiliDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityYetkiliDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)

        durumuBagla()
    }

    override fun goster(icerik: Yetkili) = with(b) {
        yetkiliDetayiAd.text = icerik.ad
        yetkiliDetayiUniversite.text = icerik.universite
        yetkiliDetayiBolum.text = icerik.bolum
        yetkiliDetayiAciklama.text = icerik.aciklama
        yetkiliDetayiMakam.text = icerik.makam
        yetkiliDetayiMemleket.text = "Memleketi: ${icerik.memleket}"
        yetkiliDetayiDogumYili.text = "Doğum tarihi: ${icerik.dogumTarihi}"
        yetkiliDetayiGorevBaslangic.text = "Göreve başlangıç: ${icerik.gorevBaslangici}"
        yetkiliDetayiResim.gorselYukle(icerik.gorsel)
    }
}
