package com.ocak.firebaseordu.ui.katalog

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ocak.firebaseordu.databinding.ItemKatalogBinding
import com.ocak.firebaseordu.domain.model.KatalogOgesi
import com.ocak.firebaseordu.ui.ortak.gorselYukle

/** Tum rehber listelerinin ortak satiri; yalnizca ekrana cizer, tiklamayi disari bildirir. */
class KatalogListesiAdapter(
    private val tikla: (KatalogOgesi) -> Unit,
) : ListAdapter<KatalogSatiri, KatalogListesiAdapter.Satir>(FARK) {

    class Satir(val b: ItemKatalogBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Satir(ItemKatalogBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: Satir, position: Int) {
        val s = getItem(position)
        h.b.ad.text = s.oge.ad
        h.b.satirPuan.isVisible = s.puanRozeti != null
        h.b.satirPuan.text = s.puanRozeti
        h.b.gorsel.gorselYukle(s.oge.gorsel)
        h.b.root.setOnClickListener { tikla(s.oge) }
    }

    private companion object {
        val FARK = object : DiffUtil.ItemCallback<KatalogSatiri>() {
            override fun areItemsTheSame(a: KatalogSatiri, b: KatalogSatiri) = a.oge.id == b.oge.id
            override fun areContentsTheSame(a: KatalogSatiri, b: KatalogSatiri) = a == b
        }
    }
}
