package com.ocak.firebaseordu.ui.profil

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.data.repository.DegerlendirmeDepo
import com.ocak.firebaseordu.data.repository.SosyalDepo
import com.ocak.firebaseordu.domain.Degerlendirme
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.domain.model.Mekan
import com.ocak.firebaseordu.domain.model.Rozet
import com.ocak.firebaseordu.ui.anasayfa.EnBasaKaydirilabilir
import com.ocak.firebaseordu.ui.hesap.UygulamaAyarlariActivity
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.firebaseordu.ui.seyahat.MekanAdapter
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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.ListenerRegistration
import com.ocak.firebaseordu.databinding.FragmentProfilBinding
import com.ocak.firebaseordu.databinding.ItemProfilGonderiBinding
import com.ocak.firebaseordu.databinding.ItemRozetBinding
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch

/** Bir gezginin profili: istatistikler, rozetler, takip, paylasimlar ve favori mekanlar. */
class ProfilFragment : Fragment(), EnBasaKaydirilabilir {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    private val uid by lazy { requireArguments().getString(UID).orEmpty() }
    private val kendiProfilim get() = uid.isNotBlank() && uid == SosyalDepo.aktifUid

    private var dinleyici: ListenerRegistration? = null
    private var gonderiler: List<AkisGonderisi> = emptyList()
    private var degerlendirmeler: List<Degerlendirme> = emptyList()
    private var takipciler: List<String> = emptyList()
    private var takipEdilenler: List<String> = emptyList()
    private var profilAdi = ""
    private var profilResmi = ""

    private val favoriAdapter = MekanAdapter(
        tiklandi = { Gezinme.mekanDetayiniAc(requireContext(), it) },
        favoriDegisti = { mekan, ekle -> favoriDegistir(mekan, ekle) },
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        if (uid.isBlank()) {
            // Oturum yok: istatistik ve sekmeleri gizle, giris ekranina yonlendiren buton goster.
            binding.ad.text = "Giriş yapılmadı"
            binding.unvan.text = "Profilini görmek için giriş yap"
            listOf(binding.paylasimSayisi, binding.begeniSayisi, binding.takipciSayisi, binding.takipSayisi,
                binding.rozetBasligi, binding.rozetler, binding.sekmeler, binding.yorumlarButonu).forEach { it.isVisible = false }
            binding.anaButon.text = "Giriş yap"
            binding.anaButon.setOnClickListener {
                startActivity(Intent(requireContext(), com.ocak.firebaseordu.ui.hesap.UygulamaGirisActivity::class.java))
            }
            return
        }
        binding.izgara.layoutManager = GridLayoutManager(requireContext(), 3)
        binding.rozetler.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.favoriListesi.layoutManager = LinearLayoutManager(requireContext())
        binding.favoriListesi.adapter = favoriAdapter

        binding.sekmeFavoriler.isVisible = kendiProfilim
        binding.sekmePaylasimlar.setOnClickListener { sekmeGoster(favori = false) }
        binding.sekmeFavoriler.setOnClickListener { sekmeGoster(favori = true) }
        binding.yenile.setOnRefreshListener { gonderileriYukle(); if (binding.favoriListesi.isVisible) favorileriYukle() }

        dinleyici = SosyalDepo.kullaniciyiDinle(uid) { snap ->
            @Suppress("UNCHECKED_CAST")
            takipciler = (snap?.get("takipciler") as? List<String>).orEmpty()
            @Suppress("UNCHECKED_CAST")
            takipEdilenler = (snap?.get("takipEdilenler") as? List<String>).orEmpty()
            snap?.getString("ad")?.takeIf { it.isNotBlank() }?.let { profilAdi = it }
            snap?.getString("resim")?.takeIf { it.isNotBlank() }?.let { profilResmi = it }
            ekraniGuncelle()
        }
        binding.yorumlarButonu.setOnClickListener { Gezinme.yorumlariniAc(requireContext(), uid) }
        gonderileriYukle()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && _binding != null && uid.isNotBlank()) {
            gonderileriYukle()
            if (binding.favoriListesi.isVisible) favorileriYukle()
        }
    }

    private fun gonderileriYukle() {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching { SosyalDepo.kullaniciGonderileri(uid) }
                .onSuccess { liste ->
                    gonderiler = liste
                    liste.firstOrNull()?.let {
                        if (profilAdi.isBlank()) profilAdi = it.kullaniciAdi
                        if (profilResmi.isBlank()) profilResmi = it.kullaniciResmi
                    }
                }
                .onFailure { uyar(it.localizedMessage) }
            degerlendirmeler = runCatching { DegerlendirmeDepo.kullanicininkiler(uid) }.getOrDefault(degerlendirmeler)
            _binding?.yenile?.isRefreshing = false
            ekraniGuncelle()
        }
    }

    private fun favorileriYukle() {
        viewLifecycleOwner.lifecycleScope.launch {
            val favoriler = runCatching { SosyalDepo.favoriListesi(uid) }.getOrDefault(emptyList())
            favoriAdapter.favoriler = favoriler.map { it.anahtar }.toSet()
            favoriAdapter.submitList(favoriler)
            _binding?.let {
                it.yenile.isRefreshing = false
                it.bosMesaj.isVisible = favoriler.isEmpty() && it.favoriListesi.isVisible
                it.bosMesaj.text = "Henüz favori mekanın yok.\nKeşfet sekmesinde yer imine dokunarak ekleyebilirsin."
            }
        }
    }

    private fun ekraniGuncelle() {
        val b = _binding ?: return
        val ist = Hesaplamalar.istatistikHesapla(gonderiler, takipciler.size, takipEdilenler.size, degerlendirmeler)
        b.yorumlarButonu.isVisible = degerlendirmeler.isNotEmpty() || kendiProfilim
        b.yorumlarButonu.text = if (degerlendirmeler.isEmpty()) "Değerlendirmeler · henüz yok"
            else "Değerlendirmeleri · ${degerlendirmeler.size}"

        b.ad.text = profilAdi.ifBlank { "Ordu Gezgini" }
        b.unvan.text = Hesaplamalar.gezginUnvani(ist.paylasimSayisi)
        if (profilResmi.startsWith("http")) {
            Picasso.get().load(profilResmi).placeholder(R.drawable.ic_nav_profil).into(b.avatar)
        }
        b.paylasimSayisi.text = istatistik(ist.paylasimSayisi, "Paylaşım")
        b.begeniSayisi.text = istatistik(ist.alinanBegeni, "Beğeni")
        b.takipciSayisi.text = istatistik(ist.takipciSayisi, "Takipçi")
        b.takipSayisi.text = istatistik(ist.takipEdilenSayisi, "Takip")

        val benim = SosyalDepo.aktifUid
        when {
            kendiProfilim -> {
                b.anaButon.text = "Hesap Ayarları"
                b.anaButon.setOnClickListener { startActivity(Intent(requireContext(), UygulamaAyarlariActivity::class.java)) }
            }
            benim == null -> b.anaButon.isVisible = false
            else -> {
                val takipte = benim in takipciler
                b.anaButon.text = if (takipte) "Takibi Bırak" else "Takip Et"
                b.anaButon.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), if (takipte) R.color.ordu_gri else R.color.ordu_mor)
                )
                b.anaButon.setOnClickListener { takipDegistir(!takipte) }
            }
        }

        val rozetler = Hesaplamalar.rozetler(ist)
        b.rozetBasligi.text = "Rozetler · ${rozetler.count { it.kazanildi }}/${rozetler.size}"
        b.rozetler.adapter = RozetAdapter(rozetler)

        b.izgara.adapter = IzgaraAdapter(gonderiler)
        if (!b.favoriListesi.isVisible) {
            b.bosMesaj.isVisible = gonderiler.isEmpty()
            b.bosMesaj.text = if (kendiProfilim) "Henüz bir deneyim paylaşmadın.\nAkış sekmesinden ilk deneyimini paylaş!"
            else "Bu gezgin henüz deneyim paylaşmadı."
        }
    }

    private fun istatistik(sayi: Int, etiket: String) = SpannableStringBuilder()
        .inSpans(StyleSpan(Typeface.BOLD), RelativeSizeSpan(1.4f)) { append(Hesaplamalar.sayiKisalt(sayi.toLong())) }
        .append("\n").append(etiket)

    private fun sekmeGoster(favori: Boolean) {
        binding.izgara.isVisible = !favori
        binding.favoriListesi.isVisible = favori
        if (favori) favorileriYukle() else ekraniGuncelle()
    }

    private fun takipDegistir(takipEt: Boolean) {
        binding.anaButon.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching { SosyalDepo.takipEt(uid, takipEt) }
                .onSuccess { uyar(if (takipEt) "${profilAdi.ifBlank { "Gezgin" }} takip ediliyor" else "Takip bırakıldı") }
                .onFailure { uyar(it.localizedMessage) }
            _binding?.anaButon?.isEnabled = true
        }
    }

    private fun favoriDegistir(mekan: Mekan, ekle: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching { SosyalDepo.favoriDegistir(mekan, ekle) }.onFailure { uyar(it.localizedMessage) }
            favorileriYukle()
        }
    }

    override fun enBasaKaydir() {
        _binding?.kaydirma?.smoothScrollTo(0, 0)
    }

    private fun uyar(mesaj: String?) {
        context?.let { Toast.makeText(it, mesaj ?: "Bir hata oluştu", Toast.LENGTH_SHORT).show() }
    }

    override fun onDestroyView() {
        dinleyici?.remove()
        super.onDestroyView()
        _binding = null
    }

    private class RozetAdapter(private val rozetler: List<Rozet>) : RecyclerView.Adapter<RozetAdapter.T>() {
        class T(val b: ItemRozetBinding) : RecyclerView.ViewHolder(b.root)

        override fun getItemCount() = rozetler.size
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            T(ItemRozetBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: T, position: Int) {
            val r = rozetler[position]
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

    private class IzgaraAdapter(private val gonderiler: List<AkisGonderisi>) : RecyclerView.Adapter<IzgaraAdapter.T>() {
        class T(val b: ItemProfilGonderiBinding) : RecyclerView.ViewHolder(b.root)

        override fun getItemCount() = gonderiler.size
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            T(ItemProfilGonderiBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: T, position: Int) {
            val g = gonderiler[position]
            if (g.gorselUrl.isNotBlank()) Picasso.get().load(g.gorselUrl).fit().centerCrop().into(holder.b.gorsel)
            else holder.b.gorsel.setImageDrawable(null)
            holder.b.gorsel.setOnClickListener { Gezinme.gonderiyiAc(it.context, g.id) }
        }
    }

    companion object {
        private const val UID = "uid"
        fun yeni(uid: String) = ProfilFragment().apply { arguments = Bundle().apply { putString(UID, uid) } }
    }
}
