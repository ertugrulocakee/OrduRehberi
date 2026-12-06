package com.ocak.ordu.feature.rehber.seyahat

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
        restorantDetayiTipi.text = "Mutfak türü: ${icerik.restoranTipi}"
        restorantDetayiOrtalamaTutar.text = "2 kişi için ortalama tutar ${icerik.ortalamaTutar} TL."
        listOf(restorantDetayiPazartesi to "Pazartesi", restorantDetayiSali to "Salı", restorantDetayiCarsamba to "Çarşamba",
            restorantDetayiPersembe to "Perşembe", restorantDetayiCuma to "Cuma", restorantDetayiCumartesi to "Cumartesi",
            restorantDetayiPazar to "Pazar").forEachIndexed { i, (v, gun) -> v.text = "$gun: ${s[GUNLER[i]].orEmpty()}" }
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
