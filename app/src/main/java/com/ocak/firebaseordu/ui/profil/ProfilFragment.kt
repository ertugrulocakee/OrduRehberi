package com.ocak.firebaseordu.ui.profil

import com.ocak.ordu.core.ui.profilResmiYukle

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.FragmentProfilBinding
import com.ocak.firebaseordu.databinding.ItemRozetBinding
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.model.Rozet
import com.ocak.firebaseordu.ui.anasayfa.EnBasaKaydirilabilir
import com.ocak.firebaseordu.ui.hesap.UygulamaAyarlariActivity
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.firebaseordu.ui.ortak.GonderiIzgaraAdapter
import com.ocak.firebaseordu.ui.seyahat.MekanAdapter
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.core.ui.kisaMesaj
import com.ocak.ordu.core.ui.toplaGorunum

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.text.inSpans
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter

/** Bir gezginin profili: istatistikler, rozetler, takip, paylasimlar ve favori mekanlar. */
@AndroidEntryPoint
class ProfilFragment : Fragment(), EnBasaKaydirilabilir {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    private val vm: ProfilViewModel by viewModels()
    private val izgaraAdapter = GonderiIzgaraAdapter()

    private val favoriAdapter = MekanAdapter(
        tiklandi = { Gezinme.mekanDetayiniAc(requireContext(), it) },
        favoriDegisti = { mekan, ekle -> vm.favoriDegistir(mekan, ekle) },
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        if (vm.durum.value.girisYok) {
            // Oturum yok: istatistik ve sekmeleri gizle, giris ekranina yonlendiren buton goster.
            binding.ad.text = "Giriş yapılmadı"
            binding.unvan.text = "Profilini görmek için giriş yap"
            listOf(binding.paylasimSayisi, binding.begeniSayisi, binding.takipciSayisi, binding.takipSayisi,
                binding.rozetBasligi, binding.rozetler, binding.sekmeler, binding.yorumlarButonu).forEach { it.isVisible = false }
            binding.anaButon.text = "Giriş yap"
            binding.anaButon.setOnClickListener {
                startActivity(Intent(requireContext(), com.ocak.ordu.feature.hesap.UygulamaGirisActivity::class.java))
            }
            return
        }
        binding.izgara.layoutManager = GridLayoutManager(requireContext(), 3)
        binding.izgara.adapter = izgaraAdapter
        binding.rozetler.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.favoriListesi.layoutManager = LinearLayoutManager(requireContext())
        binding.favoriListesi.adapter = favoriAdapter

        binding.sekmePaylasimlar.setOnClickListener { vm.sekmeSec(favori = false) }
        binding.sekmeFavoriler.setOnClickListener { vm.sekmeSec(favori = true) }
        binding.yenile.setOnRefreshListener { vm.yenile() }
        binding.yorumlarButonu.setOnClickListener { Gezinme.yorumlariniAc(requireContext(), vm.durum.value.uid) }
        binding.anaButon.setOnClickListener {
            if (vm.durum.value.kendiProfilim) startActivity(Intent(requireContext(), UygulamaAyarlariActivity::class.java))
            else vm.takipDegistir()
        }

        toplaGorunum(vm.durum) { ekraniGuncelle(it) }
        toplaGorunum(vm.olaylar) { if (it is EkranOlayi.Mesaj) kisaMesaj(it.metin) }
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && _binding != null) vm.yenile()
    }

    private fun ekraniGuncelle(d: ProfilDurumu) {
        val b = _binding ?: return
        val ist = d.istatistik
        b.yenile.isRefreshing = d.yenileniyor
        b.sekmeFavoriler.isVisible = d.kendiProfilim
        b.yorumlarButonu.isVisible = d.degerlendirmeler.isNotEmpty() || d.kendiProfilim
        b.yorumlarButonu.text = if (d.degerlendirmeler.isEmpty()) "Değerlendirmeler · henüz yok"
            else "Değerlendirmeleri · ${d.degerlendirmeler.size}"

        b.ad.text = d.ad
        b.unvan.text = Hesaplamalar.gezginUnvani(ist.paylasimSayisi)
        b.avatar.profilResmiYukle(d.resim)
        b.paylasimSayisi.text = istatistik(ist.paylasimSayisi, "Paylaşım")
        b.begeniSayisi.text = istatistik(ist.alinanBegeni, "Beğeni")
        b.takipciSayisi.text = istatistik(ist.takipciSayisi, "Takipçi")
        b.takipSayisi.text = istatistik(ist.takipEdilenSayisi, "Takip")

        when {
            d.kendiProfilim -> b.anaButon.text = "Hesap Ayarları"
            d.benimUid == null -> b.anaButon.isVisible = false
            else -> {
                b.anaButon.isVisible = true
                b.anaButon.isEnabled = !d.takipIslemi
                b.anaButon.text = if (d.takipte) "Takibi Bırak" else "Takip Et"
                b.anaButon.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), if (d.takipte) R.color.ordu_gri else R.color.ordu_mor)
                )
            }
        }

        val rozetler = d.rozetler
        b.rozetBasligi.text = "Rozetler · ${rozetler.count { it.kazanildi }}/${rozetler.size}"
        (b.rozetler.adapter as? RozetAdapter ?: RozetAdapter().also { b.rozetler.adapter = it }).submitList(rozetler)

        izgaraAdapter.submitList(d.gonderiler)
        b.izgara.isVisible = !d.favoriSekmesi
        b.favoriListesi.isVisible = d.favoriSekmesi
        if (d.favoriSekmesi) {
            val favoriler = d.favoriler.orEmpty()
            favoriAdapter.favoriler = favoriler.map { it.anahtar }.toSet()
            favoriAdapter.submitList(favoriler)
            b.bosMesaj.isVisible = d.favoriler != null && favoriler.isEmpty()
            b.bosMesaj.text = "Henüz favori mekanın yok.\nKeşfet sekmesinde yer imine dokunarak ekleyebilirsin."
        } else {
            b.bosMesaj.isVisible = !d.yenileniyor && d.gonderiler.isEmpty()
            b.bosMesaj.text = if (d.kendiProfilim) "Henüz bir deneyim paylaşmadın.\nAkış sekmesinden ilk deneyimini paylaş!"
            else "Bu gezgin henüz deneyim paylaşmadı."
        }
    }

    private fun istatistik(sayi: Int, etiket: String) = SpannableStringBuilder()
        .inSpans(StyleSpan(Typeface.BOLD), RelativeSizeSpan(1.4f)) { append(Hesaplamalar.sayiKisalt(sayi.toLong())) }
        .append("\n").append(etiket)

    override fun enBasaKaydir() {
        _binding?.kaydirma?.smoothScrollTo(0, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private class RozetAdapter : ListAdapter<Rozet, RozetAdapter.T>(object : DiffUtil.ItemCallback<Rozet>() {
        override fun areItemsTheSame(a: Rozet, b: Rozet) = a.baslik == b.baslik
        override fun areContentsTheSame(a: Rozet, b: Rozet) = a == b
    }) {
        class T(val b: ItemRozetBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            T(ItemRozetBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: T, position: Int) {
            val r = getItem(position)
            val ctx = holder.b.root.context
            holder.b.baslik.text = r.baslik
            holder.b.ikon.imageTintList = ColorStateList.valueOf(
                ContextCompat.getColor(ctx, if (r.kazanildi) R.color.ordu_findik else R.color.ordu_mor_acik)
            )
            holder.b.baslik.alpha = if (r.kazanildi) 1f else 0.5f
            holder.b.root.setOnClickListener {
                Toast.makeText(ctx, (if (r.kazanildi) "Kazanıldı: " else "Nasıl kazanılır: ") + r.aciklama, Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        const val UID = "uid"
        fun yeni(uid: String) = ProfilFragment().apply { arguments = Bundle().apply { putString(UID, uid) } }
    }
}
