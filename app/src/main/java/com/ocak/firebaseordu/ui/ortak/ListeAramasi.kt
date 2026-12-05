package com.ocak.firebaseordu.ui.ortak

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.data.repository.DegerlendirmeDepo
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.firebaseordu.ui.degerlendirme.PuanRozeti
import android.view.Menu
import android.view.MenuInflater
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.recyclerview.widget.RecyclerView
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

    /** Yorum puanlari baglandiysa: icerigin koleksiyonu ve kaydin belge kimligi. */
    private var koleksiyon: String? = null
    private var kimlik: ((T) -> String)? = null
    var siralama = Siralama.VARSAYILAN
        private set

    enum class Siralama(val etiket: String) {
        VARSAYILAN("Varsayılan sıra"), PUAN("En yüksek puan"), YORUM("En çok yorumlanan"), AD("A'dan Z'ye")
    }

    /**
     * Satirlara "★ 4,3 (12)" rozetini getirir ve menuye siralama secenegi ekler.
     * Ekran her one geldiginde puanlar tazelenir (kendi yorumundan donunce de guncel olur).
     */
    fun puanlariBagla(etkinlik: AppCompatActivity, koleksiyon: String, kimlik: (T) -> String) {
        this.koleksiyon = koleksiyon
        this.kimlik = kimlik
        baglam = etkinlik
        etkinlik.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                etkinlik.lifecycleScope.launch {
                    runCatching { DegerlendirmeDepo.ozetler() }.onSuccess {
                        PuanRozeti.ozetler = it
                        filtrele(sorgu)
                    }
                }
            }
        })
    }

    fun sirala(yeni: Siralama) {
        siralama = yeni
        filtrele(sorgu)
    }

    private fun sirali(liste: List<T>): List<T> {
        val k = koleksiyon ?: return liste
        val id = kimlik ?: return liste
        return when (siralama) {
            Siralama.VARSAYILAN -> liste
            Siralama.PUAN -> liste.sortedByDescending { Degerlendirmeler.siralamaSkoru(PuanRozeti.ozet(k, id(it))) }
            Siralama.YORUM -> liste.sortedByDescending { PuanRozeti.ozet(k, id(it))?.adet ?: 0 }
            Siralama.AD -> liste.sortedBy { normallestir(aranacakMetin(it)) }
        }
    }

    /** Veritabanindan yeni veri geldiginde cagrilir; mevcut arama korunur. */
    fun veriGuncellendi() {
        tumKayitlar.clear()
        tumKayitlar.addAll(gorunenListe)
        filtrele(sorgu)
    }

    fun filtrele(yeniSorgu: String) {
        sorgu = yeniSorgu.trim()
        val anahtar = normallestir(sorgu)
        val sonuc = if (anahtar.isEmpty()) tumKayitlar.toList()
        else tumKayitlar.filter { normallestir(aranacakMetin(it)).contains(anahtar) }
        gorunenListe.clear()
        gorunenListe.addAll(sirali(sonuc))
        @Suppress("NotifyDataSetChanged")
        adapter.notifyDataSetChanged()
    }

    /** Arama menusunu olusturur; Activity.onCreateOptionsMenu icinden cagrilir. */
    fun menuyeEkle(menu: Menu, inflater: MenuInflater, ipucu: String = "Ara…") {
        inflater.inflate(R.menu.arama_menu, menu)
        if (koleksiyon != null) {
            menu.add(0, R.id.menu_sirala, 1, "Sırala").setIcon(R.drawable.ic_k_sirala)
                .setShowAsActionFlags(android.view.MenuItem.SHOW_AS_ACTION_IF_ROOM)
                .setOnMenuItemClickListener { siralamaSor(); true }
        }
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

    private var baglam: android.content.Context? = null

    private fun siralamaSor() {
        val c = baglam ?: return
        val secenekler = Siralama.entries
        AlertDialog.Builder(c)
            .setTitle("Sırala")
            .setSingleChoiceItems(secenekler.map { it.etiket }.toTypedArray(), secenekler.indexOf(siralama)) { d, i ->
                sirala(secenekler[i]); d.dismiss()
            }.show()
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
