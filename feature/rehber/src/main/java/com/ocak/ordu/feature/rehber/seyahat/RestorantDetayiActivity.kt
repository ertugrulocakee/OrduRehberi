package com.ocak.ordu.feature.rehber.seyahat

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.Restoran
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.feature.rehber.R
import com.ocak.ordu.feature.rehber.databinding.ActivityRestorantDetayiBinding
import com.ocak.ordu.feature.rehber.katalog.KatalogDetayActivity

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.core.view.isVisible
import com.ocak.ordu.core.data.repository.FirebaseKatalogRepository.Companion.GUNLER
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RestorantDetayiActivity : KatalogDetayActivity<Restoran>(KatalogTuru.RESTORAN) {

    private lateinit var b: ActivityRestorantDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityRestorantDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.restorantaRotaYap.setOnClickListener { rotaOlustur() }
        b.restorantDetayiTelefonButonu.setOnClickListener { ara() }
        ziyaretciFormuBagla(b.restorantYorumYapText, b.ratingBarRestorant, b.restorantaYorumYapButton)
        durumuBagla()
    }

    override fun goster(icerik: Restoran) = with(b) {
        val o = icerik.olanaklar
        val s = icerik.saatler
        restorantDetayiAd.text = icerik.ad
        restorantDetayiTipi.text = metin(MR.string.mutfak_turu, icerik.restoranTipi)
        restorantDetayiOrtalamaTutar.text = metin(MR.string.m_2_kisi_icin_ortalama_tutar_tl, icerik.ortalamaTutar)
        listOf(restorantDetayiPazartesi to metin(MR.string.pazartesi), restorantDetayiSali to metin(MR.string.sali), restorantDetayiCarsamba to metin(MR.string.carsamba),
            restorantDetayiPersembe to metin(MR.string.persembe), restorantDetayiCuma to metin(MR.string.cuma), restorantDetayiCumartesi to metin(MR.string.cumartesi),
            restorantDetayiPazar to metin(MR.string.pazar)).forEachIndexed { i, (v, gun) -> v.text = "$gun: ${s[GUNLER[i]].orEmpty()}" }
        restorantDetayiCocukAlani.text = o["cocukalani"].orEmpty()
        restorantDetayiDisMekan.text = o["dismekan"].orEmpty()
        restorantDetayiGelAl.text = o["gelal"].orEmpty()
        restorantDetayiIcMekan.text = o["icmekan"].orEmpty()
        restorantDetayiPaketServis.text = o["paketservis"].orEmpty()
        restorantDetayiSigaraAlani.text = o["sigaraalani"].orEmpty()
        restorantDetayiWifi.text = o["wifi"].orEmpty()
        restorantDetayiYerindeServis.text = o["yerindeservis"].orEmpty()
        restorantDetayiTelefonButonu.isVisible = icerik.telefon.isNotBlank()
        restorantaRotaYap.isVisible = icerik.konum != null
        restorantDetayiMenu.gorselYukle(icerik.menuGorseli)
        restorantDetayiResim.gorselYukle(icerik.gorsel)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.restorant_yorum, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId != R.id.restorantYorum) return super.onOptionsItemSelected(item)
        ziyaretciYorumlariniAc()
        return true
    }
}
