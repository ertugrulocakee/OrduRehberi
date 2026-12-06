package com.ocak.firebaseordu.ui.bildirim

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.ActivityBildirimlerBinding
import com.ocak.firebaseordu.databinding.ItemBildirimBinding
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.model.Bildirim
import com.ocak.firebaseordu.domain.model.BildirimTuru
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.firebaseordu.ui.ortak.KatalogGezinme
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.core.ui.ortakOlay
import com.ocak.ordu.core.ui.topla

import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/** Begeni, yorum, takip ve "faydali" bildirimleri. Ekran acilinca hepsi okundu sayilir. */
@AndroidEntryPoint
class BildirimlerActivity : TemelActivity() {

    private lateinit var b: ActivityBildirimlerBinding
    private val vm: BildirimlerViewModel by viewModels()
    private val adapter = Adapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityBildirimlerBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.liste.layoutManager = LinearLayoutManager(this)
        b.liste.adapter = adapter
        topla(vm.durum) { d ->
            adapter.submitList(d.liste)
            b.bos.isVisible = d.bos
        }
        topla(vm.olaylar) { ortakOlay(it) }
    }

    private fun ac(n: Bildirim) {
        when (n.tur) {
            BildirimTuru.BEGENI, BildirimTuru.YORUM -> Gezinme.yorumlariAc(this, n.hedef)
            BildirimTuru.TAKIP -> Gezinme.profiliAc(this, n.kimden)
            BildirimTuru.FAYDALI -> {
                val parca = n.hedef.split('/')
                val tur = KatalogTuru.koleksiyondan(parca.getOrNull(0).orEmpty())
                if (tur != null && parca.size == 2) KatalogGezinme.detayiAc(this, tur, parca[1], n.metin)
            }
        }
    }

    private fun silmeyiSor(n: Bildirim) {
        AlertDialog.Builder(this)
            .setMessage(metin(MR.string.bu_bildirim_silinsin_mi))
            .setNegativeButton(metin(MR.string.vazgec), null)
            .setPositiveButton(metin(MR.string.sil_2)) { _, _ -> vm.sil(n) }
            .show()
    }

    private inner class Adapter : ListAdapter<Bildirim, Adapter.Tutucu>(Fark) {
        inner class Tutucu(val b: ItemBildirimBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            Tutucu(ItemBildirimBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(h: Tutucu, position: Int) {
            val n = getItem(position)
            h.b.cumle.text = n.cumle
            h.b.zaman.text = Hesaplamalar.zamanOnce(System.currentTimeMillis(), n.tarihMs)
            h.b.okunmadi.isVisible = !n.okundu
            h.b.turIkonu.setImageResource(
                when (n.tur) {
                    BildirimTuru.BEGENI -> R.drawable.ic_begen_dolu
                    BildirimTuru.YORUM -> R.drawable.ic_k_yorum
                    BildirimTuru.TAKIP -> R.drawable.ic_k_hesap
                    BildirimTuru.FAYDALI -> R.drawable.ic_k_faydali
                }
            )
            if (n.resim.isNotBlank()) h.b.avatar.gorselYukle(n.resim) else h.b.avatar.setImageResource(R.drawable.ic_nav_profil)
            h.b.avatar.setOnClickListener { Gezinme.profiliAc(it.context, n.kimden) }
            h.b.root.setOnClickListener { ac(n) }
            h.b.root.setOnLongClickListener { silmeyiSor(n); true }
        }
    }

    private object Fark : DiffUtil.ItemCallback<Bildirim>() {
        override fun areItemsTheSame(a: Bildirim, b: Bildirim) = a.id == b.id
        override fun areContentsTheSame(a: Bildirim, b: Bildirim) = a == b
    }
}
