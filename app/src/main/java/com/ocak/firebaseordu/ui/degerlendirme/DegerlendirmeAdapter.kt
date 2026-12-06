package com.ocak.firebaseordu.ui.degerlendirme

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.ItemDegerlendirmeBinding
import com.ocak.firebaseordu.domain.Degerlendirme
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.firebaseordu.ui.ortak.KatalogGezinme
import com.ocak.firebaseordu.ui.ortak.etiket
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.gorselYukle

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/** Yorum satiri; detay ekranindaki bolumde, tum yorumlar ekraninda ve profilde kullanilir. */
class DegerlendirmeAdapter(
    private val vm: DegerlendirmeEylemViewModel,
    /** Profil gibi farkli iceriklerin karisik listelendigi yerlerde icerik adini basliga ekler. */
    private val icerikAdiGoster: Boolean = false,
) : ListAdapter<Degerlendirme, DegerlendirmeAdapter.Tutucu>(Fark) {

    class Tutucu(val b: ItemDegerlendirmeBinding) : RecyclerView.ViewHolder(b.root)

    private val benimUid get() = vm.benimUid

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Tutucu(ItemDegerlendirmeBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: Tutucu, position: Int) {
        val d = getItem(position)
        val benim = d.uid == benimUid
        h.b.ad.text = when {
            icerikAdiGoster && d.icerikAdi.isNotBlank() -> d.icerikAdi
            benim -> metin(MR.string.sen, d.ad)
            else -> d.ad
        }
        h.b.puan.rating = d.puan.toFloat()
        val tur = if (icerikAdiGoster) KatalogTuru.koleksiyondan(d.koleksiyon)?.etiket?.let { "$it · " }.orEmpty() else ""
        h.b.zaman.text = "$tur${Degerlendirmeler.puanEtiketi(d.puan)} · ${Hesaplamalar.zamanOnce(System.currentTimeMillis(), d.tarihMs)}"
        h.b.metin.text = d.metin
        h.b.metin.isVisible = d.metin.isNotBlank()
        if (d.resim.isNotBlank()) h.b.avatar.gorselYukle(d.resim) else h.b.avatar.setImageResource(R.drawable.ic_nav_profil)

        h.b.foto.isVisible = d.foto.isNotBlank()
        if (d.foto.isNotBlank()) {
            h.b.foto.gorselYukle(d.foto)
            h.b.foto.setOnClickListener { fotoyuBuyut(it.context, d.foto) }
        }

        val faydaliMi = d.faydaliBulduMu(benimUid)
        h.b.faydaliButonu.text = if (d.faydaliSayisi > 0) metin(MR.string.faydali_2, d.faydaliSayisi) else metin(MR.string.faydali)
        val renk = com.google.android.material.color.MaterialColors.getColor(
            h.b.root, if (faydaliMi) androidx.appcompat.R.attr.colorPrimary else com.google.android.material.R.attr.colorOnSurfaceVariant
        )
        h.b.faydaliButonu.setTextColor(renk)
        h.b.faydaliButonu.iconTint = android.content.res.ColorStateList.valueOf(renk)
        h.b.faydaliButonu.isEnabled = !benim
        h.b.faydaliButonu.setOnClickListener { vm.faydaliDegistir(d, !faydaliMi) }

        h.b.dahaButonu.setOnClickListener { v ->
            PopupMenu(v.context, v).apply {
                if (icerikAdiGoster) menu.add(0, 1, 0, metin(MR.string.icerigi_ac))
                menu.add(0, 2, 0, metin(MR.string.profili_gor))
                if (!benim) menu.add(0, 3, 0, metin(MR.string.sikayet_et))
                setOnMenuItemClickListener {
                    when (it.itemId) {
                        1 -> icerigiAc(v.context, d)
                        2 -> Gezinme.profiliAc(v.context, d.uid)
                        3 -> sikayetEt(v.context, d)
                    }
                    true
                }
            }.show()
        }
        val ac = android.view.View.OnClickListener {
            if (icerikAdiGoster) icerigiAc(it.context, d) else Gezinme.profiliAc(it.context, d.uid)
        }
        h.b.avatar.setOnClickListener(ac)
        h.b.ad.setOnClickListener(ac)
    }

    private fun icerigiAc(c: Context, d: Degerlendirme) {
        KatalogTuru.koleksiyondan(d.koleksiyon)?.let { KatalogGezinme.detayiAc(c, it, d.belgeId, d.icerikAdi) }
    }

    private fun sikayetEt(c: Context, d: Degerlendirme) {
        if (benimUid == null) return vm.sikayetEt(d, "")
        val sebepler = arrayOf(
            metin(MR.string.hakaret_kufur_ya_da_nefret_soylemi), metin(MR.string.reklam_veya_spam), metin(MR.string.yanlis_ya_da_yaniltici_bilgi),
            metin(MR.string.konuyla_ilgisiz), metin(MR.string.kisisel_bilgi_iceriyor),
        )
        var secilen = 0
        AlertDialog.Builder(c)
            .setTitle(metin(MR.string.yorumu_sikayet_et))
            .setSingleChoiceItems(sebepler, 0) { _, i -> secilen = i }
            .setNegativeButton(metin(MR.string.vazgec), null)
            .setPositiveButton(metin(MR.string.gonder)) { _, _ ->
                vm.sikayetEt(d, sebepler[secilen])
            }.show()
    }

    private fun fotoyuBuyut(c: Context, adres: String) {
        val resim = ImageView(c).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            gorselYukle(adres)
        }
        Dialog(c, android.R.style.Theme_Black_NoTitleBar_Fullscreen).apply {
            setContentView(resim)
            resim.setOnClickListener { dismiss() }
        }.show()
    }

    object Fark : DiffUtil.ItemCallback<Degerlendirme>() {
        override fun areItemsTheSame(a: Degerlendirme, b: Degerlendirme) = a.uid == b.uid && a.belgeId == b.belgeId
        override fun areContentsTheSame(a: Degerlendirme, b: Degerlendirme) = a == b
    }
}
