package com.ocak.firebaseordu.ui.kesfet

import com.ocak.firebaseordu.data.repository.SosyalDepo
import com.ocak.firebaseordu.domain.Etiketler
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.ocak.firebaseordu.databinding.ActivityKesfetIzgarasiBinding
import com.ocak.firebaseordu.databinding.ItemProfilGonderiBinding
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch

/**
 * Instagram'daki Kesfet gibi: fotografli tum deneyimler 3'lu izgarada, populerlige gore.
 * Ustte arama (#etiket, mekan, kullanici) ve gundemdeki etiketler.
 */
class KesfetIzgarasiActivity : TemelActivity() {

    private lateinit var b: ActivityKesfetIzgarasiBinding
    private var tumu: List<AkisGonderisi> = emptyList()
    private var gorunen: List<AkisGonderisi> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityKesfetIzgarasiBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.izgara.layoutManager = GridLayoutManager(this, 3)
        b.izgara.adapter = adapter
        intent.getStringExtra(SORGU)?.let { b.arama.setText(it) }
        b.arama.doAfterTextChanged { filtrele() }
        yukle()
    }

    private fun yukle() {
        lifecycleScope.launch {
            val liste = runCatching { SosyalDepo.sonGonderiler() }.getOrDefault(emptyList())
            tumu = Etiketler.populerSirala(liste.filter { it.gorselUrl.isNotBlank() })
            b.yukleniyor.isVisible = false
            gundemiGoster(liste)
            filtrele()
        }
    }

    private fun gundemiGoster(liste: List<AkisGonderisi>) {
        b.gundem.removeAllViews()
        Etiketler.gundem(liste).forEach { (etiket, adet) ->
            b.gundem.addView(Chip(this).apply {
                text = "#$etiket · $adet"
                setChipIconResource(com.ocak.firebaseordu.R.drawable.ic_k_etiket)
                isChipIconVisible = false
                setOnClickListener { b.arama.setText("#$etiket"); b.arama.setSelection(b.arama.length()) }
            })
        }
        b.gundem.isVisible = b.gundem.childCount > 0
    }

    private fun filtrele() {
        val sorgu = b.arama.text?.toString().orEmpty()
        gorunen = Etiketler.ara(tumu, sorgu)
        @Suppress("NotifyDataSetChanged")
        adapter.notifyDataSetChanged()
        b.sonucBasligi.text = when {
            sorgu.isBlank() -> "Popüler deneyimler"
            sorgu.trim().startsWith("#") -> "${sorgu.trim()} · ${gorunen.size} gönderi"
            else -> "\"${sorgu.trim()}\" için ${gorunen.size} sonuç"
        }
        b.bosMesaj.isVisible = gorunen.isEmpty() && !b.yukleniyor.isVisible
        b.bosMesaj.text = if (sorgu.isBlank()) "Henüz fotoğraflı deneyim yok.\nİlk paylaşan sen ol!"
            else "Sonuç bulunamadı.\nPaylaşımlarına #etiket ekleyerek burada görünmesini sağlayabilirsin."
    }

    private val adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        override fun getItemCount() = gorunen.size
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val v = ItemProfilGonderiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return object : RecyclerView.ViewHolder(v.root) {}.also { it.itemView.tag = v }
        }
        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val v = holder.itemView.tag as ItemProfilGonderiBinding
            val g = gorunen[position]
            Picasso.get().load(g.gorselUrl).fit().centerCrop().into(v.gorsel)
            v.gorsel.contentDescription = g.yorum.ifBlank { g.mekanAdi }
            v.gorsel.setOnClickListener { Gezinme.gonderiyiAc(it.context, g.id) }
        }
    }

    companion object {
        const val SORGU = "sorgu"
    }
}
