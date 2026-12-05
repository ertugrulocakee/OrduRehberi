package com.ocak.firebaseordu.ui.bildirim

import com.ocak.firebaseordu.ui.ortak.gorselYukle

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.data.repository.BildirimDepo
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.model.Bildirim
import com.ocak.firebaseordu.domain.model.BildirimTuru
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.firebaseordu.ui.ortak.IcerikTuru
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.ListenerRegistration
import com.ocak.firebaseordu.databinding.ActivityBildirimlerBinding
import com.ocak.firebaseordu.databinding.ItemBildirimBinding
import kotlinx.coroutines.launch

/** Begeni, yorum, takip ve "faydali" bildirimleri. Ekran acilinca hepsi okundu sayilir. */
class BildirimlerActivity : TemelActivity() {

    private lateinit var b: ActivityBildirimlerBinding
    private var dinleyici: ListenerRegistration? = null
    private val adapter = Adapter()
    private var okunduIsaretlendi = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityBildirimlerBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.liste.layoutManager = LinearLayoutManager(this)
        b.liste.adapter = adapter
        dinleyici = BildirimDepo.dinle { liste ->
            adapter.submitList(liste)
            b.bos.isVisible = liste.isEmpty()
            if (!okunduIsaretlendi && liste.isNotEmpty()) {
                okunduIsaretlendi = true
                lifecycleScope.launch { runCatching { BildirimDepo.hepsiniOkunduYap(liste) } }
            }
        }
        if (dinleyici == null) b.bos.isVisible = true
    }

    private fun ac(n: Bildirim) {
        when (n.tur) {
            BildirimTuru.BEGENI, BildirimTuru.YORUM -> Gezinme.yorumlariAc(this, n.hedef)
            BildirimTuru.TAKIP -> Gezinme.profiliAc(this, n.kimden)
            BildirimTuru.FAYDALI -> {
                val parca = n.hedef.split('/')
                val tur = IcerikTuru.bul(parca.getOrNull(0).orEmpty())
                if (tur != null && parca.size == 2) tur.detayiAc(this, n.metin, parca[1])
            }
        }
    }

    private fun silmeyiSor(n: Bildirim) {
        AlertDialog.Builder(this)
            .setMessage("Bu bildirim silinsin mi?")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Sil") { _, _ -> lifecycleScope.launch { runCatching { BildirimDepo.sil(n.id) } } }
            .show()
    }

    override fun onDestroy() {
        dinleyici?.remove()
        super.onDestroy()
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
