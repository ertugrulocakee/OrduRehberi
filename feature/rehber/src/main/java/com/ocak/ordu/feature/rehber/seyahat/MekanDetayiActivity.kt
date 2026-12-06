package com.ocak.ordu.feature.rehber.seyahat

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.GeziMekani
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.feature.rehber.R
import com.ocak.ordu.feature.rehber.databinding.ActivityMekanDetayiBinding
import com.ocak.ordu.feature.rehber.katalog.KatalogDetayActivity

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MekanDetayiActivity : KatalogDetayActivity<GeziMekani>(KatalogTuru.MEKAN) {

    private lateinit var b: ActivityMekanDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMekanDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.mekanaRotaYap.setOnClickListener { rotaOlustur() }
        ziyaretciFormuBagla(b.mekanYorumYapText, b.ratingBarMekan, b.mekanaYorumYapButton)
        durumuBagla()
    }

    override fun goster(icerik: GeziMekani) = with(b) {
        mekanDetayiAd.text = icerik.ad
        mekanDetayiTip.text = metin(MR.string.mekanin_niteligi, icerik.mekanTipi)
        mekanDetayiAciklama.text = icerik.aciklama
        mekanaRotaYap.isVisible = icerik.konum != null
        mekanDetayiResim.gorselYukle(icerik.gorsel)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.mekan_yorum, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId != R.id.mekanYorum) return super.onOptionsItemSelected(item)
        ziyaretciYorumlariniAc()
        return true
    }
}
