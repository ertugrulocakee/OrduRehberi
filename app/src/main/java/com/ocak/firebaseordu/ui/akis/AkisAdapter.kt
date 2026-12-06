package com.ocak.firebaseordu.ui.akis

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.ui.gorselYukle

import com.ocak.ordu.core.ui.profilResmiYukle

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.ItemAkisGonderiBinding
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.ui.ortak.EtiketMetni
import com.ocak.firebaseordu.ui.ortak.Gezinme

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/** Akis kartlari: begeni (cift dokunma dahil), yorum, paylasim ve sahibine ozel silme. */
class AkisAdapter(
    private val olaylar: Olaylar,
) : ListAdapter<AkisGonderisi, AkisAdapter.Tutucu>(Fark) {

    interface Olaylar {
        val benimUid: String?
        fun begen(gonderi: AkisGonderisi, begen: Boolean)
        fun yorumlar(gonderi: AkisGonderisi)
        fun paylas(gonderi: AkisGonderisi)
        fun profil(uid: String)
        fun sil(gonderi: AkisGonderisi)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Tutucu(ItemAkisGonderiBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Tutucu, position: Int) = holder.bagla(getItem(position))

    inner class Tutucu(private val b: ItemAkisGonderiBinding) : RecyclerView.ViewHolder(b.root) {
        private var sonDokunma = 0L

        fun bagla(g: AkisGonderisi) {
            val ctx = b.root.context
            val benim = olaylar.benimUid
            val begendi = g.begendiMi(benim)

            b.kullaniciAdi.text = g.kullaniciAdi
            b.altBilgi.text = listOfNotNull(
                g.tarihMs.takeIf { it > 0 }?.let { Hesaplamalar.zamanOnce(System.currentTimeMillis(), it) },
                g.deneyimTuru.ifBlank { null },
            ).joinToString(" · ")
            b.avatar.profilResmiYukle(g.kullaniciResmi)
            b.mekanAdi.isVisible = g.mekanAdi.isNotBlank()
            b.mekanAdi.text = g.mekanAdi

            b.gorsel.isVisible = g.gorselUrl.isNotBlank()
            if (g.gorselUrl.isNotBlank()) b.gorsel.gorselYukle(g.gorselUrl, kirp = true)

            b.puan.isVisible = g.puan > 0
            b.puan.rating = g.puan
            b.yorum.text = EtiketMetni.tiklanabilir(
                g.yorum, com.google.android.material.color.MaterialColors.getColor(b.yorum, androidx.appcompat.R.attr.colorPrimary)
            ) { Gezinme.etiketiAc(b.root.context, it) }
            b.yorum.movementMethod = android.text.method.LinkMovementMethod.getInstance()
            b.yorum.isVisible = g.yorum.isNotBlank()
            b.tekrarRozeti.isVisible = g.tekrarYasamakIster

            b.begenButonu.setImageResource(if (begendi) R.drawable.ic_begen_dolu else R.drawable.ic_begen)
            b.begenButonu.imageTintList = ColorStateList.valueOf(
                ContextCompat.getColor(ctx, if (begendi) R.color.ordu_kalp else R.color.ordu_gri)
            )
            b.begeniSayisi.text = if (g.begenenler.isEmpty()) "" else Hesaplamalar.sayiKisalt(g.begenenler.size.toLong())
            b.yorumSayisi.text = if (g.yorumSayisi <= 0) "" else Hesaplamalar.sayiKisalt(g.yorumSayisi)
            b.yorumlariGor.text = if (g.yorumSayisi > 0) metin(MR.string.yorumun_tumunu_gor, g.yorumSayisi) else metin(MR.string.ilk_yorumu_sen_yaz)

            b.begenButonu.setOnClickListener { olaylar.begen(g, !begendi) }
            b.yorumButonu.setOnClickListener { olaylar.yorumlar(g) }
            b.yorumlariGor.setOnClickListener { olaylar.yorumlar(g) }
            b.paylasButonu.setOnClickListener { olaylar.paylas(g) }
            b.baslikAlani.setOnClickListener { olaylar.profil(g.uid) }

            // Instagram'daki gibi fotografa cift dokununca begen.
            b.gorsel.setOnClickListener {
                val simdi = System.currentTimeMillis()
                if (simdi - sonDokunma < 350) {
                    kalpAnimasyonu()
                    if (!g.begendiMi(olaylar.benimUid)) olaylar.begen(g, true)
                }
                sonDokunma = simdi
            }

            b.dahaFazla.isVisible = benim != null && benim == g.uid
            b.dahaFazla.setOnClickListener { v ->
                PopupMenu(v.context, v).apply {
                    menu.add(metin(MR.string.deneyimi_sil))
                    setOnMenuItemClickListener { olaylar.sil(g); true }
                }.show()
            }
        }

        private fun kalpAnimasyonu() {
            b.buyukKalp.animate().cancel()
            b.buyukKalp.alpha = 0.9f
            b.buyukKalp.scaleX = 0.6f
            b.buyukKalp.scaleY = 0.6f
            b.buyukKalp.animate().scaleX(1.2f).scaleY(1.2f).setDuration(220).withEndAction {
                b.buyukKalp.animate().alpha(0f).setStartDelay(250).setDuration(250).start()
            }.start()
        }
    }

    private object Fark : DiffUtil.ItemCallback<AkisGonderisi>() {
        override fun areItemsTheSame(a: AkisGonderisi, b: AkisGonderisi) = a.id == b.id
        override fun areContentsTheSame(a: AkisGonderisi, b: AkisGonderisi) = a == b
    }
}

