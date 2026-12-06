package com.ocak.ordu.feature.rehber.seyahat

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.Istasyon
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.feature.rehber.R
import com.ocak.ordu.feature.rehber.databinding.ActivityIstasyonDetayBinding
import com.ocak.ordu.feature.rehber.katalog.KatalogDetayActivity

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.core.view.isVisible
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
        istasyonKapasite.text = metin(MR.string.istasyonun_yolcu_kapasitesi, icerik.kapasite)
        istasyonFaaliyet.text = metin(MR.string.istasyonun_faaliyete_giris_tarihi, icerik.faaliyetTarihi)
        istasyonTipi.text = metin(MR.string.istasyonun_tipi, icerik.istasyonTipi)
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
