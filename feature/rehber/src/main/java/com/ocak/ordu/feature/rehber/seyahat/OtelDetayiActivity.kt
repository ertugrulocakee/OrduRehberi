package com.ocak.ordu.feature.rehber.seyahat

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.Otel
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.feature.rehber.R
import com.ocak.ordu.feature.rehber.databinding.ActivityOtelDetayiBinding
import com.ocak.ordu.feature.rehber.katalog.KatalogDetayActivity

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OtelDetayiActivity : KatalogDetayActivity<Otel>(KatalogTuru.OTEL) {

    private lateinit var b: ActivityOtelDetayiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityOtelDetayiBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.oteleRotaYap.setOnClickListener { rotaOlustur() }
        b.otelDetayiTelefonButonu.setOnClickListener { ara() }
        b.otelDetayiWebButonu.setOnClickListener { webiAc() }
        ziyaretciFormuBagla(b.oteleYorumYapText, b.ratingBarOtel, b.oteleYorumYapButton)
        durumuBagla()
    }

    override fun goster(icerik: Otel) = with(b) {
        val o = icerik.olanaklar
        otelDetayiAd.text = icerik.ad
        otelDetayiAciklama.text = icerik.aciklama
        otelDetayiYildiz.text = metin(MR.string.otel_yildizli_bir_oteldir, icerik.yildiz)
        otelDetayiHavuz.text = o["otelhavuz"].orEmpty()
        otelDetayiAcikBufeKahvalti.text = o["otelacikbufekahvalti"].orEmpty()
        otelDetayiBar.text = o["otelbar"].orEmpty()
        otelDetayiCamasirhane.text = o["otelcamasirhane"].orEmpty()
        otelDetayiCocukBilgisi.text = o["otelcocuk"].orEmpty()
        otelDetayiEngelliUygunluk.text = o["otelcocuk"].orEmpty()
        otelDetayiEvcilHayvanUygunluk.text = o["otelevcilhayvan"].orEmpty()
        otelDetayiParkAlani.text = o["otelpark"].orEmpty()
        otelDetayiRestorant.text = o["otelrestorant"].orEmpty()
        otelDetayiSauna.text = o["otelsauna"].orEmpty()
        otelDetayiSpaMasaj.text = o["otelspamasaj"].orEmpty()
        otelDetayiSporSalonu.text = o["otelsporsalonu"].orEmpty()
        otelDetayiToplantiOdasi.text = o["oteltoplantiodasi"].orEmpty()
        otelDetayiWifi.text = o["otelwifi"].orEmpty()
        otelDetayiTelefonButonu.isVisible = icerik.telefon.isNotBlank()
        otelDetayiWebButonu.isVisible = icerik.web.isNotBlank()
        oteleRotaYap.isVisible = icerik.konum != null
        otelDetayiGorseli.gorselYukle(icerik.gorsel)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.otel_yorum, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId != R.id.otelYorum) return super.onOptionsItemSelected(item)
        ziyaretciYorumlariniAc()
        return true
    }
}
