package com.ocak.adminapp.ui.denetim

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ocak.adminapp.R
import com.ocak.adminapp.databinding.ActivityYorumDenetimiBinding
import com.ocak.adminapp.databinding.ItemDenetimBinding
import com.ocak.adminapp.domain.Zaman
import com.ocak.adminapp.domain.model.DenetimKaydi
import com.ocak.adminapp.ui.ortak.TemelActivity
import com.ocak.adminapp.ui.ortak.ortakOlay
import com.ocak.adminapp.ui.ortak.topla
import dagger.hilt.android.AndroidEntryPoint

/** Sikayetler ve son yorumlar; yorum silinir ya da sikayet kapatilir. */
@AndroidEntryPoint
class YorumDenetimiActivity : TemelActivity() {

    private val vm: YorumDenetimiViewModel by viewModels()
    private val adapter = DenetimAdapter(sil = ::silmeyiOnayla, kapat = { vm.sikayetiKapat(it) })

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityYorumDenetimiBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.liste.layoutManager = LinearLayoutManager(this)
        b.liste.adapter = adapter
        b.sekmeler.check(if (vm.durum.value.sikayetModu) R.id.sekmeSikayetler else R.id.sekmeTumu)
        b.sekmeler.setOnCheckedStateChangeListener { _, secili -> vm.modSec(secili.firstOrNull() != R.id.sekmeTumu) }
        b.yenile.setOnRefreshListener { vm.yenile() }

        topla(vm.durum) { d ->
            b.yenile.isRefreshing = d.yukleniyor
            adapter.submitList(d.kayitlar)
            b.bosMesaj.isVisible = d.bosMesaji != null
            b.bosMesaj.text = d.bosMesaji
            b.sekmeSikayetler.text = d.sikayetSekmesi
        }
        topla(vm.olaylar) { ortakOlay(it) }
    }

    private fun silmeyiOnayla(k: DenetimKaydi) {
        AlertDialog.Builder(this)
            .setTitle("Yorum silinsin mi?")
            .setMessage("\"${k.metin.take(120)}\"\n\n${k.ad} kullanıcısının bu yorumu kalıcı olarak kaldırılacak.")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Sil") { _, _ -> vm.yorumuSil(k) }
            .show()
    }
}

private class DenetimAdapter(
    private val sil: (DenetimKaydi) -> Unit,
    private val kapat: (DenetimKaydi) -> Unit,
) : ListAdapter<DenetimKaydi, DenetimAdapter.Satir>(FARK) {

    class Satir(val b: ItemDenetimBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Satir(ItemDenetimBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: Satir, position: Int) {
        val k = getItem(position)
        val v = h.b
        v.baslik.text = listOf(k.icerikAdi.ifBlank { k.belgeId }, k.koleksiyon).joinToString(" · ")
        val yildiz = if (k.puan in 1..5) " · " + "★".repeat(k.puan) + "☆".repeat(5 - k.puan) else ""
        v.yazar.text = "${k.ad.ifBlank { "İsimsiz" }}$yildiz · ${Zaman.once(System.currentTimeMillis(), k.tarihMs)}"
        v.metin.text = k.metin
        v.sebep.isVisible = k.sikayet
        v.sebep.text = "Şikâyet: ${k.sebep}"
        v.kapat.isVisible = k.sikayet
        v.kapat.setOnClickListener { kapat(k) }
        v.sil.setOnClickListener { sil(k) }
    }

    private companion object {
        val FARK = object : DiffUtil.ItemCallback<DenetimKaydi>() {
            override fun areItemsTheSame(a: DenetimKaydi, b: DenetimKaydi) = a.sikayetId == b.sikayetId && a.ayniYorum(b)
            override fun areContentsTheSame(a: DenetimKaydi, b: DenetimKaydi) = a == b
        }
    }
}
