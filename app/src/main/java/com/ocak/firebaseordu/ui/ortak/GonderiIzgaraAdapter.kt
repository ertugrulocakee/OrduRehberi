package com.ocak.firebaseordu.ui.ortak

import com.ocak.firebaseordu.databinding.ItemProfilGonderiBinding
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.ordu.core.ui.gorselYukle

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

/** Instagram tarzi 3'lu fotograf izgarasi (Kesfet, profil). Dokununca gonderi detayi acilir. */
class GonderiIzgaraAdapter : ListAdapter<AkisGonderisi, GonderiIzgaraAdapter.Kare>(FARK) {

    class Kare(val b: ItemProfilGonderiBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Kare(ItemProfilGonderiBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: Kare, position: Int) {
        val g = getItem(position)
        if (g.gorselUrl.isNotBlank()) Picasso.get().load(g.gorselUrl).fit().centerCrop().into(h.b.gorsel)
        else h.b.gorsel.gorselYukle(null)
        h.b.gorsel.contentDescription = g.yorum.ifBlank { g.mekanAdi }
        h.b.gorsel.setOnClickListener { Gezinme.gonderiyiAc(it.context, g.id) }
    }

    private companion object {
        val FARK = object : DiffUtil.ItemCallback<AkisGonderisi>() {
            override fun areItemsTheSame(a: AkisGonderisi, b: AkisGonderisi) = a.id == b.id
            override fun areContentsTheSame(a: AkisGonderisi, b: AkisGonderisi) = a == b
        }
    }
}
