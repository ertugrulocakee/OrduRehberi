package com.ocak.firebaseordu.ui.seyahat

import android.os.Bundle
import androidx.activity.viewModels
import com.ocak.firebaseordu.databinding.ActivityUlasimBinding
import com.ocak.firebaseordu.domain.model.KatalogTuru
import com.ocak.firebaseordu.ui.ortak.KatalogGezinme
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import com.ocak.firebaseordu.ui.ortak.gorselYukle
import com.ocak.firebaseordu.ui.ortak.kisaMesaj
import com.ocak.firebaseordu.ui.ortak.topla
import dagger.hilt.android.AndroidEntryPoint

/** "Ordu'ya nasil gidilir" bilgisi ve istasyon listesine gecis. */
@AndroidEntryPoint
class UlasimActivity : TemelActivity() {

    private val vm: UlasimViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityUlasimBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.istasyonlaraGitButon.setOnClickListener { KatalogGezinme.listeyiAc(this, KatalogTuru.ISTASYON) }
        topla(vm.durum) { d ->
            b.orduNasilGidilirText.text = d.bilgi?.yazi.orEmpty()
            b.orduNasilGidilirResim.gorselYukle(d.bilgi?.gorsel)
            d.hata?.let { kisaMesaj(it) }
        }
    }
}
