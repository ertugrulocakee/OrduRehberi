package com.ocak.adminapp.ui.katalog

import com.ocak.adminapp.databinding.ItemKatalogBinding
import com.ocak.ordu.core.domain.model.KatalogOgesi
import com.ocak.ordu.core.ui.gorselYukle

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/** Yonetici liste satiri: dokununca detay, cop kutusuyla silme (onayi ekran sorar). */
class KatalogListesiAdapter(
    private val tikla: (KatalogOgesi) -> Unit,
    private val sil: (KatalogOgesi) -> Unit,
) : ListAdapter<KatalogSatiri, KatalogListesiAdapter.Satir>(FARK) {

    class Satir(val b: ItemKatalogBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Satir(ItemKatalogBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: Satir, position: Int) {
        val (o, silinen) = getItem(position)
        h.b.ad.text = o.ad
        h.b.gorsel.gorselYukle(o.gorsel)
        h.b.root.alpha = if (silinen) 0.4f else 1f
        h.b.sil.isEnabled = !silinen
        h.b.root.setOnClickListener { tikla(o) }
        h.b.sil.setOnClickListener { sil(o) }
    }

    private companion object {
        val FARK = object : DiffUtil.ItemCallback<KatalogSatiri>() {
            override fun areItemsTheSame(a: KatalogSatiri, b: KatalogSatiri) = a.oge.id == b.oge.id
            override fun areContentsTheSame(a: KatalogSatiri, b: KatalogSatiri) = a == b
        }
    }
}
