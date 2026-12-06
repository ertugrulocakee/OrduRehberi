package com.ocak.adminapp.ui.katalog

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ocak.adminapp.databinding.ItemKatalogBinding
import com.ocak.adminapp.domain.model.KatalogOgesi
import com.ocak.adminapp.ui.ortak.gorselYukle

/** Yonetici liste satiri: dokununca detay, cop kutusuyla silme (onayi ekran sorar). */
class KatalogListesiAdapter(
    private val tikla: (KatalogOgesi) -> Unit,
    private val sil: (KatalogOgesi) -> Unit,
) : ListAdapter<KatalogOgesi, KatalogListesiAdapter.Satir>(FARK) {

    class Satir(val b: ItemKatalogBinding) : RecyclerView.ViewHolder(b.root)

    /** Silinmekte olan kayitlar. */
    var siliniyor: Set<String> = emptySet()
        set(v) {
            if (field == v) return
            field = v
            @Suppress("NotifyDataSetChanged") notifyDataSetChanged()
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Satir(ItemKatalogBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: Satir, position: Int) {
        val o = getItem(position)
        val silinen = o.id in siliniyor
        h.b.ad.text = o.ad
        h.b.gorsel.gorselYukle(o.gorsel)
        h.b.root.alpha = if (silinen) 0.4f else 1f
        h.b.sil.isEnabled = !silinen
        h.b.root.setOnClickListener { tikla(o) }
        h.b.sil.setOnClickListener { sil(o) }
    }

    private companion object {
        val FARK = object : DiffUtil.ItemCallback<KatalogOgesi>() {
            override fun areItemsTheSame(a: KatalogOgesi, b: KatalogOgesi) = a.id == b.id
            override fun areContentsTheSame(a: KatalogOgesi, b: KatalogOgesi) = a == b
        }
    }
}
