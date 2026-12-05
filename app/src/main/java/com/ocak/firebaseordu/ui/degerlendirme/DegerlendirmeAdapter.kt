package com.ocak.firebaseordu.ui.degerlendirme

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.data.repository.DegerlendirmeDepo
import com.ocak.firebaseordu.domain.Degerlendirme
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.firebaseordu.ui.ortak.IcerikTuru
import com.ocak.firebaseordu.ui.ortak.gorselYukle
import android.app.Dialog
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.ocak.firebaseordu.databinding.ItemDegerlendirmeBinding
import kotlinx.coroutines.launch

/** Yorum satiri; detay ekranindaki bolumde, tum yorumlar ekraninda ve profilde kullanilir. */
class DegerlendirmeAdapter(
    private val etkinlik: FragmentActivity,
    /** Profil gibi farkli iceriklerin karisik listelendigi yerlerde icerik adini basliga ekler. */
    private val icerikAdiGoster: Boolean = false,
) : ListAdapter<Degerlendirme, DegerlendirmeAdapter.Tutucu>(Fark) {

    class Tutucu(val b: ItemDegerlendirmeBinding) : RecyclerView.ViewHolder(b.root)

    private val benimUid get() = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Tutucu(ItemDegerlendirmeBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: Tutucu, position: Int) {
        val d = getItem(position)
        val benim = d.uid == benimUid
        h.b.ad.text = when {
            icerikAdiGoster && d.icerikAdi.isNotBlank() -> d.icerikAdi
            benim -> "${d.ad} (sen)"
            else -> d.ad
        }
        h.b.puan.rating = d.puan.toFloat()
        val tur = if (icerikAdiGoster) IcerikTuru.bul(d.koleksiyon)?.etiket?.let { "$it · " }.orEmpty() else ""
        h.b.zaman.text = "$tur${Degerlendirmeler.puanEtiketi(d.puan)} · ${Hesaplamalar.zamanOnce(System.currentTimeMillis(), d.tarihMs)}"
        h.b.metin.text = d.metin
        h.b.metin.isVisible = d.metin.isNotBlank()
        if (d.resim.isNotBlank()) h.b.avatar.gorselYukle(d.resim) else h.b.avatar.setImageResource(R.drawable.ic_nav_profil)

        h.b.foto.isVisible = d.foto.isNotBlank()
        if (d.foto.isNotBlank()) {
            h.b.foto.gorselYukle(d.foto)
            h.b.foto.setOnClickListener { fotoyuBuyut(d.foto) }
        }

        val faydaliMi = d.faydaliBulduMu(benimUid)
        h.b.faydaliButonu.text = if (d.faydaliSayisi > 0) "Faydalı · ${d.faydaliSayisi}" else "Faydalı"
        val renk = com.google.android.material.color.MaterialColors.getColor(
            h.b.root, if (faydaliMi) androidx.appcompat.R.attr.colorPrimary else com.google.android.material.R.attr.colorOnSurfaceVariant
        )
        h.b.faydaliButonu.setTextColor(renk)
        h.b.faydaliButonu.iconTint = android.content.res.ColorStateList.valueOf(renk)
        h.b.faydaliButonu.isEnabled = !benim
        h.b.faydaliButonu.setOnClickListener { faydaliDegistir(d, !faydaliMi) }

        h.b.dahaButonu.setOnClickListener { v ->
            PopupMenu(v.context, v).apply {
                if (icerikAdiGoster) menu.add(0, 1, 0, "İçeriği aç")
                menu.add(0, 2, 0, "Profili gör")
                if (!benim) menu.add(0, 3, 0, "Şikâyet et")
                setOnMenuItemClickListener {
                    when (it.itemId) {
                        1 -> IcerikTuru.bul(d.koleksiyon)?.detayiAc(v.context, d.icerikAdi, d.belgeId)
                        2 -> Gezinme.profiliAc(v.context, d.uid)
                        3 -> sikayetEt(d)
                    }
                    true
                }
            }.show()
        }
        val ac = android.view.View.OnClickListener {
            if (icerikAdiGoster) IcerikTuru.bul(d.koleksiyon)?.detayiAc(etkinlik, d.icerikAdi, d.belgeId)
            else Gezinme.profiliAc(etkinlik, d.uid)
        }
        h.b.avatar.setOnClickListener(ac)
        h.b.ad.setOnClickListener(ac)
    }

    private fun mesaj(m: String) = Toast.makeText(etkinlik, m, Toast.LENGTH_SHORT).show()

    private fun faydaliDegistir(d: Degerlendirme, faydali: Boolean) {
        val uid = benimUid ?: return mesaj("Oy vermek için giriş yapın")
        // Aninda geri bildirim: listeyi yerelde guncelle, sunucu dinleyicisi sonra dogrular
        val yeni = d.copy(faydali = if (faydali) d.faydali + uid else d.faydali - uid)
        submitList(currentList.map { if (it.uid == d.uid && it.belgeId == d.belgeId) yeni else it })
        etkinlik.lifecycleScope.launch {
            runCatching { DegerlendirmeDepo.faydaliDegistir(d, faydali) }.onFailure {
                submitList(currentList.map { x -> if (x.uid == d.uid && x.belgeId == d.belgeId) d else x })
                mesaj("Oy kaydedilemedi")
            }
        }
    }

    private fun sikayetEt(d: Degerlendirme) {
        if (benimUid == null) return mesaj("Şikâyet için giriş yapın")
        val sebepler = arrayOf(
            "Hakaret, küfür ya da nefret söylemi", "Reklam veya spam", "Yanlış ya da yanıltıcı bilgi",
            "Konuyla ilgisiz", "Kişisel bilgi içeriyor",
        )
        var secilen = 0
        AlertDialog.Builder(etkinlik)
            .setTitle("Yorumu şikâyet et")
            .setSingleChoiceItems(sebepler, 0) { _, i -> secilen = i }
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Gönder") { _, _ ->
                etkinlik.lifecycleScope.launch {
                    runCatching { DegerlendirmeDepo.sikayetEt(d, sebepler[secilen]) }
                        .onSuccess { mesaj("Teşekkürler, yorum incelenecek") }
                        .onFailure { mesaj("Şikâyet gönderilemedi") }
                }
            }.show()
    }

    private fun fotoyuBuyut(adres: String) {
        val resim = ImageView(etkinlik).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            gorselYukle(adres)
        }
        Dialog(etkinlik, android.R.style.Theme_Black_NoTitleBar_Fullscreen).apply {
            setContentView(resim)
            resim.setOnClickListener { dismiss() }
        }.show()
    }

    object Fark : DiffUtil.ItemCallback<Degerlendirme>() {
        override fun areItemsTheSame(a: Degerlendirme, b: Degerlendirme) = a.uid == b.uid && a.belgeId == b.belgeId
        override fun areContentsTheSame(a: Degerlendirme, b: Degerlendirme) = a == b
    }
}
