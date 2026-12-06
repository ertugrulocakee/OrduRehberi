package com.ocak.adminapp.ui.deneyim

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ocak.adminapp.R
import com.ocak.adminapp.databinding.RecyclerRowShareBinding
import com.ocak.adminapp.domain.model.Deneyim
import com.ocak.adminapp.ui.ortak.gorselYukle

/** Deneyim karti; ust kosedeki menuden silinir (onayi ekran sorar). */
class DeneyimAdapter(private val sil: (Deneyim) -> Unit) : ListAdapter<Deneyim, DeneyimAdapter.Kart>(FARK) {

    class Kart(val b: RecyclerRowShareBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Kart(RecyclerRowShareBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: Kart, position: Int) {
        val d = getItem(position)
        h.b.kullaniciadirecycler.text = d.kullaniciAdi
        h.b.puanrecycler.text = "Deneyim puanım: ${d.puan}"
        h.b.onayrecycler.text = d.onay
        h.b.yorumrecycler.text = d.yorum
        h.b.gorselrecycler.gorselYukle(d.gorselUrl)
        h.b.userPicture.gorselYukle(d.kullaniciResmi)
        h.b.recyclerGuncelle.setOnClickListener { v ->
            PopupMenu(v.context, v).apply {
                menuInflater.inflate(R.menu.deneyim_menu, menu)
                setOnMenuItemClickListener { if (it.itemId == R.id.sildeneyimitem) { sil(d); true } else false }
            }.show()
        }
    }

    private companion object {
        val FARK = object : DiffUtil.ItemCallback<Deneyim>() {
            override fun areItemsTheSame(a: Deneyim, b: Deneyim) = a.id == b.id
            override fun areContentsTheSame(a: Deneyim, b: Deneyim) = a == b
        }
    }
}
