package com.ocak.adminapp.ui.seyahat

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.core.view.isVisible
import com.ocak.adminapp.R
import com.ocak.adminapp.databinding.ActivityIstasyonDetayBinding
import com.ocak.adminapp.domain.model.Istasyon
import com.ocak.adminapp.domain.model.KatalogTuru
import com.ocak.adminapp.ui.katalog.KatalogDetayActivity
import com.ocak.adminapp.ui.ortak.gorselYukle
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class IstasyonDetayActivity : KatalogDetayActivity<Istasyon>(KatalogTuru.ISTASYON) {

    private lateinit var b: ActivityIstasyonDetayBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityIstasyonDetayBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.istasyonaRotaYap.setOnClickListener { rotaOlustur() }
        b.buttonIstasyonArama.setOnClickListener { ara() }
        b.istasyonDetayiWebButonu.setOnClickListener { webiAc() }
        ziyaretciFormuBagla(b.istasyonYorumYapText, b.ratingBarIstasyon, b.istasyonaYorumYapButton)
        durumuBagla()
    }

    override fun goster(icerik: Istasyon) = with(b) {
        istasyonAd.text = icerik.ad
        istasyonKapasite.text = "İstasyonun yolcu kapasitesi: ${icerik.kapasite}"
        istasyonFaaliyet.text = "İstasyonun faaliyete giriş tarihi: ${icerik.faaliyetTarihi}"
        istasyonTipi.text = "İstasyonun tipi: ${icerik.istasyonTipi}"
        buttonIstasyonArama.isVisible = icerik.telefon.isNotBlank()
        istasyonDetayiWebButonu.isVisible = icerik.web.isNotBlank()
        istasyonaRotaYap.isVisible = icerik.konum != null
        imageIstasyon.gorselYukle(icerik.gorsel)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.istasyon_yorum, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId != R.id.istasyonYorum) return super.onOptionsItemSelected(item)
        ziyaretciYorumlariniAc()
        return true
    }
}
