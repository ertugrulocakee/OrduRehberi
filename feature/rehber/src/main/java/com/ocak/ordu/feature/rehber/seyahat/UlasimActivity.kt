package com.ocak.ordu.feature.rehber.seyahat

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.yonlendirici
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.core.ui.kisaMesaj
import com.ocak.ordu.core.ui.menuyeGecisEkle
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.feature.rehber.databinding.ActivityUlasimBinding

import android.os.Bundle
import android.view.Menu
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint

/** "Ordu'ya nasil gidilir" bilgisi ve istasyon listesine gecis; yoneticide bilgiyi duzenleme menusu. */
@AndroidEntryPoint
class UlasimActivity : TemelActivity() {

    private val vm: UlasimViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityUlasimBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.istasyonlaraGitButon.setOnClickListener { startActivity(yonlendirici.katalogListesi(this, KatalogTuru.ISTASYON)) }
        topla(vm.durum) { d ->
            b.orduNasilGidilirText.text = d.bilgi?.yazi.orEmpty()
            b.orduNasilGidilirResim.gorselYukle(d.bilgi?.gorsel)
            d.hata?.let { kisaMesaj(it) }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean =
        menuyeGecisEkle(menu, metin(MR.string.guncelle), yonlendirici.ulasimDuzenle(this)) || super.onCreateOptionsMenu(menu)
}
