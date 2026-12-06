package com.ocak.firebaseordu.ui.kultur

import com.ocak.firebaseordu.databinding.ItemFavoriIcerikBinding
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.firebaseordu.domain.SevilenIcerik
import com.ocak.firebaseordu.ui.ortak.KatalogGezinme
import com.ocak.firebaseordu.ui.ortak.etiket
import com.ocak.firebaseordu.ui.ortak.ikon
import com.ocak.firebaseordu.ui.ortak.renk
import com.ocak.ordu.core.domain.model.KatalogTuru
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/** "Toplulugun Favorileri" vitrini: en cok sevilen icerikler, sira numarasiyla. */
class FavoriAdapter : ListAdapter<SevilenIcerik, FavoriAdapter.Tutucu>(Fark) {

    class Tutucu(val b: ItemFavoriIcerikBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Tutucu(ItemFavoriIcerikBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: Tutucu, position: Int) {
        val s = getItem(position)
        val k = h.b
        val tur = KatalogTuru.koleksiyondan(s.koleksiyon)
        k.sira.text = "#${position + 1}"
        k.ad.text = s.ad
        k.tur.text = tur?.etiket.orEmpty()
        k.puan.text = Degerlendirmeler.rozetMetni(s.ozet)
        if (tur != null) {
            val renk = ContextCompat.getColor(k.root.context, tur.renk)
            k.ikon.setImageResource(tur.ikon)
            k.ikon.imageTintList = ColorStateList.valueOf(renk)
            k.ikon.backgroundTintList = ColorStateList.valueOf(ColorUtils.setAlphaComponent(renk, 36))
        }
        k.root.setOnClickListener { tur?.let { t -> KatalogGezinme.detayiAc(it.context, t, s.belgeId, s.ad) } }
    }

    private object Fark : DiffUtil.ItemCallback<SevilenIcerik>() {
        override fun areItemsTheSame(a: SevilenIcerik, b: SevilenIcerik) = a.koleksiyon == b.koleksiyon && a.belgeId == b.belgeId
        override fun areContentsTheSame(a: SevilenIcerik, b: SevilenIcerik) = a == b
    }
}
