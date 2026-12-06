package com.ocak.firebaseordu.ui.kultur

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.FragmentKulturBinding
import com.ocak.firebaseordu.databinding.ItemKulturKartiBinding
import com.ocak.firebaseordu.domain.KulturIcerigi
import com.ocak.firebaseordu.ui.anasayfa.EnBasaKaydirilabilir
import com.ocak.firebaseordu.ui.ortak.KatalogGezinme
import com.ocak.firebaseordu.ui.ortak.etiket
import com.ocak.firebaseordu.ui.ortak.ikon
import com.ocak.firebaseordu.ui.ortak.renk
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.toplaGorunum
import com.ocak.ordu.feature.hava.HavaActivity
import com.ocak.ordu.feature.rehber.seyahat.UlasimActivity
import com.ocak.ordu.feature.yarisma.NeKadarOrdulusunActivity

import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.content.res.ColorStateList
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.fragment.app.Fragment
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/** Ordu'nun kulturel icerikleri icin tek giris noktasi. */
@AndroidEntryPoint
class KulturFragment : Fragment(), EnBasaKaydirilabilir {

    private var _binding: FragmentKulturBinding? = null
    private val binding get() = _binding!!
    private var bilgiSirasi = -1
    private val vm: KulturViewModel by viewModels()

    private data class Kart(val baslik: String, val aciklama: String, @DrawableRes val ikon: Int, @ColorRes val renk: Int, val hedef: Class<out Activity>? = null, val tur: KatalogTuru? = null)

    private val kartlar = listOf(
        Kart(metin(MR.string.yoresel_lezzetler), metin(MR.string.ordu_mutfagi), R.drawable.ic_k_yemek, R.color.kategori_findik, tur = KatalogTuru.YEMEK),
        Kart(metin(MR.string.turkuler), metin(MR.string.yoresel_muzik), R.drawable.ic_k_muzik, R.color.kategori_mor, tur = KatalogTuru.MUZIK),
        Kart(metin(MR.string.kultur_sanat), metin(MR.string.etkinlik_takvimi), R.drawable.ic_k_etkinlik, R.color.kategori_kirmizi, tur = KatalogTuru.ETKINLIK),
        Kart(metin(MR.string.findik_tarim), metin(MR.string.topragin_bereketi), R.drawable.ic_k_tarim, R.color.kategori_yesil, tur = KatalogTuru.TARIM),
        Kart(metin(MR.string.hayvancilik), metin(MR.string.aricilik_ve_dahasi), R.drawable.ic_k_hayvan, R.color.kategori_sari, tur = KatalogTuru.HAYVAN),
        Kart(metin(MR.string.yerel_medya), metin(MR.string.gazete_radyo_tv), R.drawable.ic_k_medya, R.color.kategori_kirmizi, tur = KatalogTuru.MEDYA),
        Kart(metin(MR.string.spor_2), metin(MR.string.ordu_kulupleri), R.drawable.ic_k_spor, R.color.kategori_deniz, tur = KatalogTuru.SPOR),
        Kart(metin(MR.string.egitim_2), metin(MR.string.okullar), R.drawable.ic_k_egitim, R.color.kategori_mavi, tur = KatalogTuru.OKUL),
        Kart(metin(MR.string.sanayi), metin(MR.string.uretim_ve_firmalar), R.drawable.ic_k_sanayi, R.color.kategori_findik, tur = KatalogTuru.SANAYI),
        Kart(metin(MR.string.yonetim), metin(MR.string.kamu_yetkilileri), R.drawable.ic_k_yetkili, R.color.kategori_mor, tur = KatalogTuru.YETKILI),
        Kart(metin(MR.string.hava_durumu), metin(MR.string.anlik_ordu_havasi), R.drawable.ic_k_hava, R.color.kategori_sari, HavaActivity::class.java),
        Kart(metin(MR.string.ulasim_2), metin(MR.string.sehir_ici_ulasim), R.drawable.ic_k_ulasim, R.color.kategori_mavi, UlasimActivity::class.java),
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentKulturBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        bilgiyiGoster(KulturIcerigi.gununBilgisi())
        binding.sonrakiBilgi.setOnClickListener {
            if (bilgiSirasi < 0) bilgiSirasi = KulturIcerigi.bilgiler.indexOf(KulturIcerigi.gununBilgisi())
            bilgiSirasi = (bilgiSirasi + 1) % KulturIcerigi.bilgiler.size
            bilgiyiGoster(KulturIcerigi.bilgiler[bilgiSirasi])
        }
        binding.yarisma.setOnClickListener {
            startActivity(Intent(requireContext(), NeKadarOrdulusunActivity::class.java))
        }
        favorileriBagla()
        binding.kartlar.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.kartlar.adapter = KartAdapter().also { it.submitList(kartlar) }
    }

    /** Kultur sekmesinin sabit kartlari: kategori listesine ya da ilgili ekrana gider. */
    private inner class KartAdapter : ListAdapter<Kart, KartAdapter.Tutucu>(object : DiffUtil.ItemCallback<Kart>() {
        override fun areItemsTheSame(a: Kart, b: Kart) = a.baslik == b.baslik
        override fun areContentsTheSame(a: Kart, b: Kart) = a == b
    }) {
        inner class Tutucu(val b: ItemKulturKartiBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            Tutucu(ItemKulturKartiBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: Tutucu, position: Int) {
            val b = holder.b
            val k = getItem(position)
            b.baslik.text = k.baslik
            b.aciklama.text = k.aciklama
            b.ikon.setImageResource(k.ikon)
            val renk = ContextCompat.getColor(requireContext(), k.renk)
            b.ikon.imageTintList = ColorStateList.valueOf(renk)
            // Ikon kutusu: ayni rengin %14 opakligi
            b.ikon.backgroundTintList = ColorStateList.valueOf(ColorUtils.setAlphaComponent(renk, 36))
            b.root.setOnClickListener {
                k.tur?.let { KatalogGezinme.listeyiAc(requireContext(), it) }
                    ?: k.hedef?.let { startActivity(Intent(requireContext(), it)) }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.yenile()
    }

    /** Yorum puanlarina gore "Toplulugun Favorileri" vitrini; hic puan yoksa bolum gizli kalir. */
    private fun favorileriBagla() = toplaGorunum(vm.favoriler) { liste ->
            val b = _binding ?: return@toplaGorunum
            b.favorilerBolumu.isVisible = liste.isNotEmpty()
            if (b.favoriler.adapter == null) {
                b.favoriler.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
                b.favoriler.adapter = FavoriAdapter()
            }
            // Sira numaralari konuma bagli: liste degisince hepsi yeniden cizilir.
            (b.favoriler.adapter as FavoriAdapter).submitList(liste) {
                b.favoriler.adapter?.notifyItemRangeChanged(0, liste.size)
            }
    }

    private fun bilgiyiGoster(bilgi: KulturIcerigi.Bilgi) {
        binding.bilgiBaslik.text = bilgi.baslik
        binding.bilgiMetni.text = bilgi.metin
    }

    override fun enBasaKaydir() {
        _binding?.kaydirma?.smoothScrollTo(0, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
