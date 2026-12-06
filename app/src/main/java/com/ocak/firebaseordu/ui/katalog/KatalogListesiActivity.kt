package com.ocak.firebaseordu.ui.katalog

import com.ocak.ordu.core.ui.aramaIpucuMetni
import com.ocak.ordu.core.ui.baslikMetni

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.databinding.ActivityKatalogListesiBinding
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.domain.ListeSiralamasi
import com.ocak.firebaseordu.ui.ortak.KatalogGezinme
import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.kisaMesaj
import com.ocak.ordu.core.ui.topla

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint

/**
 * Rehberdeki tum listeler (yemekler, turkuler, oteller, gezi yerleri...) bu tek ekranla gosterilir.
 * Hangi turun listelenecegi [EK_TUR] ile verilir; durum [KatalogListesiViewModel]'den gelir.
 */
@AndroidEntryPoint
class KatalogListesiActivity : TemelActivity() {

    private lateinit var b: ActivityKatalogListesiBinding
    private val vm: KatalogListesiViewModel by viewModels()
    private val adapter = KatalogListesiAdapter { KatalogGezinme.detayiAc(this, it.tur, it.id, it.ad) }
    private var sonHata: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityKatalogListesiBinding.inflate(layoutInflater)
        setContentView(b.root)
        title = vm.tur.baslikMetni
        b.liste.layoutManager = LinearLayoutManager(this)
        b.liste.adapter = adapter
        b.yenile.setOnRefreshListener { vm.puanlariYenile(zorla = true); b.yenile.isRefreshing = false }

        topla(vm.durum) { d ->
            b.yenile.isRefreshing = d.yukleniyor
            adapter.submitList(d.satirlar)
            b.bosMesaj.isVisible = d.bosMesaji != null
            b.bosMesaj.text = d.bosMesaji
            if (d.hata != null && d.hata != sonHata) kisaMesaj(d.hata)
            sonHata = d.hata
        }
    }

    override fun onStart() {
        super.onStart()
        vm.puanlariYenile()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.arama_menu, menu)
        if (vm.durum.value.siralanabilir) {
            menu.add(0, R.id.menu_sirala, 1, metin(MR.string.sirala)).setIcon(R.drawable.ic_k_sirala)
                .setShowAsActionFlags(MenuItem.SHOW_AS_ACTION_IF_ROOM)
        }
        val kutu = menu.findItem(R.id.menu_ara).actionView as SearchView
        kutu.queryHint = vm.tur.aramaIpucuMetni
        vm.durum.value.sorgu.takeIf { it.isNotBlank() }?.let {
            menu.findItem(R.id.menu_ara).expandActionView(); kutu.setQuery(it, false)
        }
        kutu.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(q: String?): Boolean { kutu.clearFocus(); return true }
            override fun onQueryTextChange(q: String?): Boolean { vm.ara(q.orEmpty()); return true }
        })
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId != R.id.menu_sirala) return super.onOptionsItemSelected(item)
        val secenekler = ListeSiralamasi.entries
        AlertDialog.Builder(this)
            .setTitle(metin(MR.string.sirala))
            .setSingleChoiceItems(secenekler.map { it.etiket }.toTypedArray(), secenekler.indexOf(vm.durum.value.siralama)) { d, i ->
                vm.sirala(secenekler[i]); d.dismiss()
            }.show()
        return true
    }

    companion object {
        const val EK_TUR = KatalogListesiViewModel.EK_TUR
    }
}
