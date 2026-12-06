package com.ocak.firebaseordu.ui.seyahat

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.ui.gorselYukle

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.ItemMekanBinding
import com.ocak.firebaseordu.databinding.ItemMekanVitrinBinding
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.KesfetMantigi
import com.ocak.firebaseordu.domain.model.Mekan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

private object MekanFarki : DiffUtil.ItemCallback<Mekan>() {
    override fun areItemsTheSame(a: Mekan, b: Mekan) = a.anahtar == b.anahtar
    override fun areContentsTheSame(a: Mekan, b: Mekan) = a == b
}

private fun yorumMetni(m: Mekan) = if (m.yorumSayisi == 0) metin(MR.string.henuz_yorum_yok) else metin(MR.string.yorum_2, m.yorumSayisi)

/** TripAdvisor tarzi mekan satiri: puan, yorum sayisi, mesafe ve favori butonu. */
class MekanAdapter(
    private val tiklandi: (Mekan) -> Unit,
    private val favoriDegisti: ((Mekan, Boolean) -> Unit)?,
) : ListAdapter<Mekan, MekanAdapter.T>(MekanFarki) {

    var favoriler: Set<String> = emptySet()
        set(value) { field = value; notifyItemRangeChanged(0, itemCount) }
    var konum: Pair<Double, Double>? = null
    var siraGoster = false

    class T(val b: ItemMekanBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        T(ItemMekanBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: T, position: Int) {
        val m = getItem(position)
        val b = holder.b
        b.ad.text = m.ad
        b.sira.isVisible = siraGoster && m.yorumSayisi > 0
        b.sira.text = "#${position + 1} · ${m.kategori.baslik}"
        b.puan.isVisible = m.yorumSayisi > 0
        b.puan.rating = m.ortalamaPuan
        b.puanMetni.text = if (m.yorumSayisi > 0) Hesaplamalar.puanMetni(m.ortalamaPuan) else ""
        b.yorumSayisi.text = yorumMetni(m)
        val mesafe = KesfetMantigi.mesafe(m, konum)
        b.altBilgi.text = listOfNotNull(
            m.kategori.baslik.takeUnless { siraGoster && m.yorumSayisi > 0 },
            mesafe?.let { metin(MR.string.uzakta, Hesaplamalar.mesafeMetni(it)) },
        ).joinToString(" · ")
        b.gorsel.gorselYukle(m.gorsel, kirp = true)

        val favori = m.anahtar in favoriler
        b.favori.isVisible = favoriDegisti != null
        b.favori.setImageResource(if (favori) R.drawable.ic_favori_dolu else R.drawable.ic_favori)
        b.favori.contentDescription = if (favori) metin(MR.string.favorilerden_cikar) else metin(MR.string.favorilere_ekle)
        b.favori.setOnClickListener { favoriDegisti?.invoke(m, !favori) }
        b.root.setOnClickListener { tiklandi(m) }
    }
}

/** "Ordu'nun En Iyileri" yatay vitrini. */
class VitrinAdapter(private val tiklandi: (Mekan) -> Unit) : ListAdapter<Mekan, VitrinAdapter.T>(MekanFarki) {
    class T(val b: ItemMekanVitrinBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        T(ItemMekanVitrinBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: T, position: Int) {
        val m = getItem(position)
        holder.b.sira.text = "#${position + 1}"
        holder.b.ad.text = m.ad
        holder.b.puanMetni.text = "★ ${Hesaplamalar.puanMetni(m.ortalamaPuan)}  ${yorumMetni(m)}"
        holder.b.gorsel.gorselYukle(m.gorsel, kirp = true)
        holder.b.root.setOnClickListener { tiklandi(m) }
    }
}
