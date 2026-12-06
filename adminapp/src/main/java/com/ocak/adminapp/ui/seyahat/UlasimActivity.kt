package com.ocak.adminapp.ui.seyahat

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import com.ocak.adminapp.R
import androidx.activity.viewModels
import com.ocak.adminapp.databinding.ActivityUlasimBinding
import com.ocak.adminapp.domain.model.KatalogTuru
import com.ocak.adminapp.ui.ortak.KatalogGezinme
import com.ocak.adminapp.ui.ortak.TemelActivity
import com.ocak.adminapp.ui.ortak.gorselYukle
import com.ocak.adminapp.ui.ortak.kisaMesaj
import com.ocak.adminapp.ui.ortak.topla
import dagger.hilt.android.AndroidEntryPoint

/** "Ordu'ya nasil gidilir" bilgisi, istasyon listesine gecis ve bilginin duzenlenmesi. */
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

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.ulasim_guncelle, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId != R.id.ulasimGuncelle) return super.onOptionsItemSelected(item)
        startActivity(Intent(this, UlasimOlusturGuncelleActivity::class.java))
        return true
    }
}
