package com.ocak.ordu.feature.yarisma

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.ortakOlay
import com.ocak.ordu.core.ui.menuyeGecisEkle
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.core.ui.yonlendirici
import com.ocak.ordu.feature.yarisma.databinding.ActivitySinavGirisBinding
import com.ocak.ordu.feature.yarisma.databinding.ItemSinavSorusuBinding

import android.os.Bundle
import android.view.View
import android.view.Menu
import androidx.activity.viewModels
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

/** 10 soruluk "Ne kadar Ordulusun?" testi. */
@AndroidEntryPoint
class NeKadarOrdulusunActivity : TemelActivity() {

    private val vm: YarismaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivitySinavGirisBinding.inflate(layoutInflater)
        setContentView(b.root)

        // Her soru icin bir kart; secilen sikkin harfi ViewModel'e gider. Ayni yerlesim 10 kez
        // sisirildigi icin kimlikler tekillestirilir; secimler ekran donunce ViewModel'den gelir.
        val sorular = List(SORU_SAYISI) { i ->
            ItemSinavSorusuBinding.inflate(layoutInflater, b.sorular, true).apply {
                numara.text = metin(MR.string.soru, i + 1, SORU_SAYISI)
                val siklar = listOf(sikA, sikB, sikC, sikD)
                (siklar + cevaplar).forEach { it.id = View.generateViewId() }
                vm.secimler[i]?.let { harf -> siklar.getOrNull(HARFLER.indexOf(harf))?.isChecked = true }
                cevaplar.setOnCheckedChangeListener { _, secili ->
                    val j = siklar.indexOfFirst { it.id == secili }
                    if (j >= 0) vm.cevapla(i, HARFLER[j])
                }
            }
        }
        b.sinavSonucButonu.setOnClickListener { vm.bitir() }

        topla(vm.sinav) { s ->
            s ?: return@topla
            s.sorular.zip(sorular).forEach { (soru, g) ->
                g.metin.text = soru.metin
                listOf(g.sikA, g.sikB, g.sikC, g.sikD).zip(soru.siklar).forEach { (dugme, sik) -> dugme.text = sik }
            }
        }
        topla(vm.sonuc) { metin ->
            b.sinavSonucBilgisi.isVisible = metin != null
            b.sinavSonucBilgisi.text = metin
            if (metin != null) b.root.post { b.root.smoothScrollTo(0, b.sinavSonucBilgisi.top) }
        }
        topla(vm.olaylar) { ortakOlay(it) }
    }

    private companion object {
        const val SORU_SAYISI = 10
        val HARFLER = listOf("A", "B", "C", "D")
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean =
        menuyeGecisEkle(menu, metin(MR.string.test_olustur), yonlendirici.testOlustur(this)) || super.onCreateOptionsMenu(menu)
}
