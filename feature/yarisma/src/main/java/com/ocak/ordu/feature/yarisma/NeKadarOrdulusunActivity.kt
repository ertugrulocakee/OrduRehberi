package com.ocak.ordu.feature.yarisma

import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.ortakOlay
import com.ocak.ordu.core.ui.menuyeGecisEkle
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.core.ui.yonlendirici
import com.ocak.ordu.feature.yarisma.databinding.ActivitySinavGirisBinding

import android.os.Bundle
import android.view.Menu
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

/** 10 soruluk "Ne kadar Ordulusun?" testi. */
@AndroidEntryPoint
class NeKadarOrdulusunActivity : TemelActivity() {

    private val vm: YarismaViewModel by viewModels()

    /** Bir sorunun gorunumleri: soru metni, sik metinleri, sik radyo dugmeleri ve grup. */
    private class SoruGorunumu(val metin: TextView?, val sikMetinleri: List<TextView?>, val grup: RadioGroup?, val siklar: List<Int>)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivitySinavGirisBinding.inflate(layoutInflater)
        setContentView(b.root)

        fun bul(ad: String) = resources.getIdentifier(ad, "id", packageName)
        val sorular = SIRA.map { n ->
            SoruGorunumu(
                metin = findViewById(bul("test$n")),
                sikMetinleri = HARFLER.map { findViewById<TextView>(bul("test$n${it}Text")) },
                grup = findViewById(bul("test${n}CevapAlani")),
                siklar = HARFLER.map { bul("test$n$it") },
            )
        }
        sorular.forEachIndexed { i, g ->
            g.grup?.setOnCheckedChangeListener { _, secili ->
                val harf = HARFLER.getOrNull(g.siklar.indexOf(secili)) ?: return@setOnCheckedChangeListener
                vm.cevapla(i, harf)
            }
        }
        b.sinavSonucButonu.setOnClickListener { vm.bitir() }

        topla(vm.sinav) { s ->
            s ?: return@topla
            s.sorular.zip(sorular).forEach { (soru, g) ->
                g.metin?.text = soru.metin
                soru.siklar.forEachIndexed { j, sik ->
                    g.sikMetinleri.getOrNull(j)?.text = sik
                    g.siklar.getOrNull(j)?.let { findViewById<TextView>(it)?.text = sik }
                }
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
        val SIRA = listOf("Bir", "Iki", "Uc", "Dort", "Bes", "Alti", "Yedi", "Sekiz", "Dokuz", "On")
        val HARFLER = listOf("A", "B", "C", "D")
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean =
        menuyeGecisEkle(menu, "Test oluştur", yonlendirici.testOlustur(this)) || super.onCreateOptionsMenu(menu)
}
