package com.ocak.firebaseordu.ui.katalog

import android.os.Bundle
import androidx.core.view.isVisible
import com.ocak.firebaseordu.domain.model.KatalogTuru
import com.ocak.firebaseordu.ui.ortak.gorselYukle
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.firebaseordu.databinding.ActivityYetkiliDetayiBinding
import com.ocak.firebaseordu.domain.model.Yetkili

@AndroidEntryPoint
class YetkiliDetayiActivity : KatalogDetayActivity<Yetkili>(KatalogTuru.YETKILI) {

    private lateinit var b: ActivityYetkiliDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityYetkiliDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)

        durumuBagla()
    }

    override fun goster(icerik: Yetkili) {
        with(b) {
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
