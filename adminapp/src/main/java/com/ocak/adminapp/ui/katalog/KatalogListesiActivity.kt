package com.ocak.adminapp.ui.katalog

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.ocak.adminapp.R
import com.ocak.adminapp.databinding.ActivityKatalogListesiBinding
import com.ocak.adminapp.domain.model.KatalogOgesi
import com.ocak.adminapp.domain.tekil
import com.ocak.adminapp.ui.ortak.KatalogGezinme
import com.ocak.adminapp.ui.ortak.TemelActivity
import com.ocak.adminapp.ui.ortak.kisaMesaj
import com.ocak.adminapp.ui.ortak.ortakOlay
import com.ocak.adminapp.ui.ortak.topla
import dagger.hilt.android.AndroidEntryPoint

/**
 * Tum icerik listeleri (yemekler, turkuler, oteller...) bu tek ekranla yonetilir:
 * arama, detay, silme ve "+" ile yeni kayit. Tur [EK_TUR] ile verilir.
 */
@AndroidEntryPoint
class KatalogListesiActivity : TemelActivity() {

    private lateinit var b: ActivityKatalogListesiBinding
    private val vm: KatalogListesiViewModel by viewModels()
    private val adapter = KatalogListesiAdapter(
        tikla = { KatalogGezinme.detayiAc(this, it.tur, it.id, it.ad) },
        sil = ::silmeyiOnayla,
    )
    private var sonHata: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityKatalogListesiBinding.inflate(layoutInflater)
        setContentView(b.root)
        title = vm.tur.baslik
        b.liste.layoutManager = LinearLayoutManager(this)
        b.liste.adapter = adapter
        // Liste canli dinlenir; cekip birakmak yalnizca gostergeyi kapatir.
        b.yenile.setOnRefreshListener { b.yenile.isRefreshing = false }

        topla(vm.durum) { d ->
            b.yenile.isRefreshing = d.yukleniyor
            adapter.siliniyor = d.siliniyor
            adapter.submitList(d.ogeler)
            b.bosMesaj.isVisible = d.bosMesaji != null
            b.bosMesaj.text = d.bosMesaji
            if (d.hata != null && d.hata != sonHata) kisaMesaj(d.hata)
            sonHata = d.hata
        }
        topla(vm.olaylar) { ortakOlay(it) }
    }

    private fun silmeyiOnayla(o: KatalogOgesi) {
        AlertDialog.Builder(this)
            .setTitle("${vm.tur.tekil} silinsin mi?")
            .setMessage("\"${o.ad}\" kalıcı olarak silinecek ve ziyaretçi uygulamasından kalkacak.")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Sil") { _, _ -> vm.sil(o) }
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.arama_menu, menu)
        menu.add(0, EKLE, 1, "Yeni ekle").setIcon(android.R.drawable.ic_input_add)
            .setShowAsActionFlags(MenuItem.SHOW_AS_ACTION_ALWAYS)
        val kutu = menu.findItem(R.id.menu_ara).actionView as SearchView
        kutu.queryHint = vm.tur.aramaIpucu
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
        if (item.itemId != EKLE) return super.onOptionsItemSelected(item)
        KatalogGezinme.yeniEkle(this, vm.tur)
        return true
    }

    companion object {
        const val EK_TUR = KatalogListesiViewModel.EK_TUR
        private const val EKLE = 2
    }
}
