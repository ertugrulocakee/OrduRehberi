package com.ocak.firebaseordu.ui.orduspor

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.data.repository.OrdusporDepo
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.model.TribunMesaji
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ocak.firebaseordu.databinding.ItemTribunMesajiBinding
import com.squareup.picasso.Picasso

class TribunAdapter(
    private val begen: (TribunMesaji, Boolean) -> Unit,
    private val sil: (TribunMesaji) -> Unit,
    private val profil: (String) -> Unit,
) : ListAdapter<TribunMesaji, TribunAdapter.T>(object : DiffUtil.ItemCallback<TribunMesaji>() {
    override fun areItemsTheSame(a: TribunMesaji, b: TribunMesaji) = a.id == b.id
    override fun areContentsTheSame(a: TribunMesaji, b: TribunMesaji) = a == b
}) {
    class T(val b: ItemTribunMesajiBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        T(ItemTribunMesajiBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: T, position: Int) {
        val m = getItem(position)
        val b = holder.b
        val benim = OrdusporDepo.aktifUid
        val begendi = benim != null && benim in m.begenenler
        b.baslik.text = "${m.ad} · ${Hesaplamalar.zamanOnce(System.currentTimeMillis(), m.tarihMs)}"
        b.metin.text = m.metin
        if (m.resim.startsWith("http")) Picasso.get().load(m.resim).placeholder(R.drawable.ic_nav_profil).into(b.avatar)
        else b.avatar.setImageResource(R.drawable.ic_nav_profil)
        b.begen.setImageResource(if (begendi) R.drawable.ic_begen_dolu else R.drawable.ic_begen)
        b.begen.imageTintList = ColorStateList.valueOf(
            ContextCompat.getColor(b.root.context, if (begendi) R.color.ordu_kalp else R.color.ordu_gri)
        )
        b.begeniSayisi.text = if (m.begenenler.isEmpty()) "" else m.begenenler.size.toString()
        b.begen.setOnClickListener { if (benim != null) begen(m, !begendi) }
        b.avatar.setOnClickListener { profil(m.uid) }
        b.root.setOnLongClickListener { if (m.uid == benim) sil(m); m.uid == benim }
    }
}
