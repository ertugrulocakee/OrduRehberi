package com.ocak.firebaseordu.util

import android.view.Menu
import android.view.MenuInflater
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.RecyclerView
import com.ocak.firebaseordu.R
import java.util.Locale

/**
 * Liste ekranlarina anlik arama ozelligi kazandirir.
 *
 * Firestore'dan gelen tum kayitlar [tumKayitlar]'da saklanir; ekranda gosterilen
 * [gorunenListe] (adapter'in kullandigi liste) her aramada yeniden doldurulur.
 * Arama Turkce karakterlere duyarsizdir: "cay" yazmak "Çay"i, "ordu" yazmak "ORDU"yu bulur.
 */
class ListeAramasi<T>(
    private val gorunenListe: MutableList<T>,
    private val adapter: RecyclerView.Adapter<*>,
    private val aranacakMetin: (T) -> String,
) {
    private val tumKayitlar = ArrayList<T>()
    private var sorgu = ""

    /** Veritabanindan yeni veri geldiginde cagrilir; mevcut arama korunur. */
    fun veriGuncellendi() {
        tumKayitlar.clear()
        tumKayitlar.addAll(gorunenListe)
        filtrele(sorgu)
    }

    fun filtrele(yeniSorgu: String) {
        sorgu = yeniSorgu.trim()
        val anahtar = normallestir(sorgu)
        gorunenListe.clear()
        if (anahtar.isEmpty()) {
            gorunenListe.addAll(tumKayitlar)
        } else {
            tumKayitlar.filterTo(gorunenListe) { normallestir(aranacakMetin(it)).contains(anahtar) }
        }
        @Suppress("NotifyDataSetChanged")
        adapter.notifyDataSetChanged()
    }

    /** Arama menusunu olusturur; Activity.onCreateOptionsMenu icinden cagrilir. */
    fun menuyeEkle(menu: Menu, inflater: MenuInflater, ipucu: String = "Ara…") {
        inflater.inflate(R.menu.arama_menu, menu)
        val aramaKutusu = menu.findItem(R.id.menu_ara).actionView as SearchView
        aramaKutusu.queryHint = ipucu
        aramaKutusu.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                aramaKutusu.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filtrele(newText.orEmpty())
                return true
            }
        })
    }

    companion object {
        private val turkce = Locale("tr", "TR")
        private val donusum = mapOf(
            'ç' to 'c', 'ğ' to 'g', 'ı' to 'i', 'i' to 'i', 'ö' to 'o', 'ş' to 's', 'ü' to 'u',
            'â' to 'a', 'î' to 'i', 'û' to 'u',
        )

        fun normallestir(metin: String): String =
            metin.lowercase(turkce).map { donusum[it] ?: it }.joinToString("")
    }
}
