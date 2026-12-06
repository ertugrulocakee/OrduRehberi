package com.ocak.ordu.feature.rehber.katalog

import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.yonlendirici
import com.ocak.ordu.feature.hava.HavaActivity
import com.ocak.ordu.feature.rehber.databinding.ActivityInformationBinding
import com.ocak.ordu.feature.rehber.seyahat.UlasimActivity

import android.content.Intent
import android.os.Bundle

/** Ordu'yu tanitan kategoriler; her dugme ortak liste ekranini ilgili turle acar. */
class OrduTanitimActivity : TemelActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityInformationBinding.inflate(layoutInflater)
        setContentView(b.root)
        mapOf(
            b.imageButton to KatalogTuru.YEMEK, b.imageButton3 to KatalogTuru.MUZIK,
            b.imageButton5 to KatalogTuru.HAYVAN, b.imageButton6 to KatalogTuru.TARIM,
            b.imageButton7 to KatalogTuru.MEDYA, b.imageButton10 to KatalogTuru.SPOR,
            b.imageButton13 to KatalogTuru.YETKILI, b.imageButton14 to KatalogTuru.SANAYI,
            b.imageButton16 to KatalogTuru.OKUL, b.imageButton17 to KatalogTuru.ETKINLIK,
        ).forEach { (dugme, tur) -> dugme.setOnClickListener { startActivity(yonlendirici.katalogListesi(this, tur)) } }
        b.imageButton8.setOnClickListener { startActivity(Intent(this, UlasimActivity::class.java)) }
        b.imageButton19.setOnClickListener { startActivity(Intent(this, HavaActivity::class.java)) }
    }
}
