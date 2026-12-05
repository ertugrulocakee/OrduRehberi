package com.ocak.firebaseordu.ui.hikaye

import com.ocak.firebaseordu.ui.ortak.gorselYukle

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.domain.HikayeGrubu
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.ocak.firebaseordu.databinding.ItemHikayeBinding

/**
 * Akisin ustundeki hikaye halkalari. Ilk halka her zaman "Hikayen"dir:
 * hikayen yoksa dokununca yenisi eklenir, varsa izlenir; "+" rozeti her zaman ekler.
 */
class HikayeSatiriAdapter(
    private val izle: (HikayeGrubu) -> Unit,
    private val ekle: () -> Unit,
) : RecyclerView.Adapter<HikayeSatiriAdapter.Tutucu>() {

    class Tutucu(val b: ItemHikayeBinding) : RecyclerView.ViewHolder(b.root)

    private var gruplar: List<HikayeGrubu> = emptyList()
    private val benimUid get() = FirebaseAuth.getInstance().currentUser?.uid
    private val benim get() = FirebaseAuth.getInstance().currentUser

    /** Kendi halkam (giris yapmissam) + digerleri. */
    private val ilkHalkaBenim get() = benimUid != null

    fun guncelle(yeni: List<HikayeGrubu>) {
        gruplar = yeni
        @Suppress("NotifyDataSetChanged")
        notifyDataSetChanged()
    }

    private val digerleri get() = gruplar.filter { it.uid != benimUid }
    private val benimGrubum get() = gruplar.firstOrNull { it.uid == benimUid }

    override fun getItemCount() = digerleri.size + if (ilkHalkaBenim) 1 else 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Tutucu(ItemHikayeBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: Tutucu, position: Int) {
        if (ilkHalkaBenim && position == 0) {
            val grup = benimGrubum
            h.b.ad.text = "Hikâyen"
            h.b.ekle.isVisible = true
            val resim = benim?.photoUrl?.toString().orEmpty().ifBlank { grup?.resim.orEmpty() }
            if (resim.isNotBlank()) h.b.avatar.gorselYukle(resim) else h.b.avatar.setImageResource(R.drawable.ic_nav_profil)
            h.b.halka.setBackgroundResource(if (grup == null) 0 else R.drawable.halka_gorulmus)
            h.b.root.setOnClickListener { if (grup != null) izle(grup) else ekle() }
            h.b.ekle.setOnClickListener { ekle() }
            return
        }
        val grup = digerleri[position - if (ilkHalkaBenim) 1 else 0]
        h.b.ad.text = grup.ad.substringBefore(' ').ifBlank { grup.ad }
        h.b.ekle.isVisible = false
        if (grup.resim.isNotBlank()) h.b.avatar.gorselYukle(grup.resim) else h.b.avatar.setImageResource(R.drawable.ic_nav_profil)
        h.b.halka.setBackgroundResource(if (grup.hepsiGoruldu) R.drawable.halka_gorulmus else R.drawable.halka_yeni)
        h.b.root.setOnClickListener { izle(grup) }
    }
}
