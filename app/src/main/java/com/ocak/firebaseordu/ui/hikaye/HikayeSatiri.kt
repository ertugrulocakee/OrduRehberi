package com.ocak.firebaseordu.ui.hikaye

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.ItemHikayeBinding
import com.ocak.firebaseordu.domain.HikayeGrubu
import com.ocak.ordu.core.ui.profilResmiYukle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/** Hikaye satirindaki bir halka: ilki her zaman (giris yapilmissa) "Hikayen"dir. */
sealed interface HikayeHalkasi {
    val anahtar: String

    /** Kendi halkam; [grup] null ise henuz hikayem yok. */
    data class Benim(val grup: HikayeGrubu?) : HikayeHalkasi {
        override val anahtar get() = "benim"
    }

    data class Diger(val grup: HikayeGrubu) : HikayeHalkasi {
        override val anahtar get() = grup.uid
    }

    companion object {
        /** Gruplari halkalara cevirir: kendi halkam basta, digerleri gelis sirasiyla. */
        fun listele(gruplar: List<HikayeGrubu>, benimUid: String?): List<HikayeHalkasi> = buildList {
            if (benimUid != null) add(Benim(gruplar.firstOrNull { it.uid == benimUid }))
            gruplar.filter { it.uid != benimUid }.forEach { add(Diger(it)) }
        }
    }
}

/**
 * Akisin ustundeki hikaye halkalari. Kendi halkamda hikayem yoksa dokununca yenisi eklenir,
 * varsa izlenir; "+" rozeti her zaman ekler.
 */
class HikayeSatiriAdapter(
    private val benim: () -> String?,
    private val izle: (HikayeGrubu) -> Unit,
    private val ekle: () -> Unit,
) : ListAdapter<HikayeHalkasi, HikayeSatiriAdapter.Tutucu>(Fark) {

    class Tutucu(val b: ItemHikayeBinding) : RecyclerView.ViewHolder(b.root)

    fun guncelle(gruplar: List<HikayeGrubu>) = submitList(HikayeHalkasi.listele(gruplar, benim()))

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Tutucu(ItemHikayeBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: Tutucu, position: Int) {
        when (val halka = getItem(position)) {
            is HikayeHalkasi.Benim -> {
                val grup = halka.grup
                h.b.ad.text = metin(MR.string.hikayen)
                h.b.ekle.isVisible = true
                h.b.avatar.profilResmiYukle(grup?.resim)
                h.b.halka.setBackgroundResource(if (grup == null) 0 else R.drawable.halka_gorulmus)
                h.b.root.setOnClickListener { if (grup != null) izle(grup) else ekle() }
                h.b.ekle.setOnClickListener { ekle() }
            }
            is HikayeHalkasi.Diger -> {
                val grup = halka.grup
                h.b.ad.text = grup.ad.substringBefore(' ').ifBlank { grup.ad }
                h.b.ekle.isVisible = false
                h.b.ekle.setOnClickListener(null)
                h.b.avatar.profilResmiYukle(grup.resim)
                h.b.halka.setBackgroundResource(if (grup.hepsiGoruldu) R.drawable.halka_gorulmus else R.drawable.halka_yeni)
                h.b.root.setOnClickListener { izle(grup) }
            }
        }
    }

    private object Fark : DiffUtil.ItemCallback<HikayeHalkasi>() {
        override fun areItemsTheSame(a: HikayeHalkasi, b: HikayeHalkasi) = a.anahtar == b.anahtar
        override fun areContentsTheSame(a: HikayeHalkasi, b: HikayeHalkasi) = a == b
    }
}
