package com.ocak.firebaseordu.ui.kultur

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.firebaseordu.domain.KulturIcerigi
import com.ocak.firebaseordu.ui.anasayfa.EnBasaKaydirilabilir
import com.ocak.firebaseordu.ui.hava.HavaActivity
import com.ocak.firebaseordu.domain.model.KatalogTuru
import com.ocak.firebaseordu.ui.ortak.KatalogGezinme
import com.ocak.firebaseordu.ui.ortak.ikon
import com.ocak.firebaseordu.ui.ortak.renk
import com.ocak.firebaseordu.ui.ortak.etiket
import com.ocak.firebaseordu.ui.ortak.toplaGorunum
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.firebaseordu.ui.seyahat.UlasimActivity
import com.ocak.firebaseordu.ui.yarisma.NeKadarOrdulusunActivity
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
import com.ocak.firebaseordu.databinding.ItemFavoriIcerikBinding
import androidx.recyclerview.widget.RecyclerView
import com.ocak.firebaseordu.databinding.FragmentKulturBinding
import com.ocak.firebaseordu.databinding.ItemKulturKartiBinding

/** Ordu'nun kulturel icerikleri icin tek giris noktasi. */
@AndroidEntryPoint
class KulturFragment : Fragment(), EnBasaKaydirilabilir {

    private var _binding: FragmentKulturBinding? = null
    private val binding get() = _binding!!
    private var bilgiSirasi = -1
    private val vm: KulturViewModel by viewModels()

    private data class Kart(val baslik: String, val aciklama: String, @DrawableRes val ikon: Int, @ColorRes val renk: Int, val hedef: Class<out Activity>? = null, val tur: KatalogTuru? = null)

    private val kartlar = listOf(
        Kart("Yöresel Lezzetler", "Ordu mutfağı", R.drawable.ic_k_yemek, R.color.kategori_findik, tur = KatalogTuru.YEMEK),
        Kart("Türküler", "Yöresel müzik", R.drawable.ic_k_muzik, R.color.kategori_mor, tur = KatalogTuru.MUZIK),
        Kart("Kültür & Sanat", "Etkinlik takvimi", R.drawable.ic_k_etkinlik, R.color.kategori_kirmizi, tur = KatalogTuru.ETKINLIK),
        Kart("Fındık & Tarım", "Toprağın bereketi", R.drawable.ic_k_tarim, R.color.kategori_yesil, tur = KatalogTuru.TARIM),
        Kart("Hayvancılık", "Arıcılık ve dahası", R.drawable.ic_k_hayvan, R.color.kategori_sari, tur = KatalogTuru.HAYVAN),
        Kart("Yerel Medya", "Gazete, radyo, TV", R.drawable.ic_k_medya, R.color.kategori_kirmizi, tur = KatalogTuru.MEDYA),
        Kart("Spor", "Ordu kulüpleri", R.drawable.ic_k_spor, R.color.kategori_deniz, tur = KatalogTuru.SPOR),
        Kart("Eğitim", "Okullar", R.drawable.ic_k_egitim, R.color.kategori_mavi, tur = KatalogTuru.OKUL),
        Kart("Sanayi", "Üretim ve firmalar", R.drawable.ic_k_sanayi, R.color.kategori_findik, tur = KatalogTuru.SANAYI),
        Kart("Yönetim", "Kamu yetkilileri", R.drawable.ic_k_yetkili, R.color.kategori_mor, tur = KatalogTuru.YETKILI),
        Kart("Hava Durumu", "Anlık Ordu havası", R.drawable.ic_k_hava, R.color.kategori_sari, HavaActivity::class.java),
        Kart("Ulaşım", "Şehir içi ulaşım", R.drawable.ic_k_ulasim, R.color.kategori_mavi, UlasimActivity::class.java),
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
        binding.kartlar.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun getItemCount() = kartlar.size
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val b = ItemKulturKartiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                return object : RecyclerView.ViewHolder(b.root) {}.also { it.itemView.tag = b }
            }
            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val b = holder.itemView.tag as ItemKulturKartiBinding
                val k = kartlar[position]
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
    }

    override fun onResume() {
        super.onResume()
        vm.yenile()
    }

    /** Yorum puanlarina gore "Toplulugun Favorileri" vitrini; hic puan yoksa bolum gizli kalir. */
    private fun favorileriBagla() = toplaGorunum(vm.favoriler) { liste ->
            val b = _binding ?: return@toplaGorunum
            b.favorilerBolumu.isVisible = liste.isNotEmpty()
            if (b.favoriler.layoutManager == null)
                b.favoriler.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            b.favoriler.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
                override fun getItemCount() = liste.size
                override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                    val k = ItemFavoriIcerikBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                    return object : RecyclerView.ViewHolder(k.root) {}.also { it.itemView.tag = k }
                }
                override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                    val k = holder.itemView.tag as ItemFavoriIcerikBinding
                    val s = liste[position]
                    val tur = KatalogTuru.koleksiyondan(s.koleksiyon)
                    k.sira.text = "#${position + 1}"
                    k.ad.text = s.ad
                    k.tur.text = tur?.etiket.orEmpty()
                    k.puan.text = Degerlendirmeler.rozetMetni(s.ozet)
                    if (tur != null) {
                        val renk = ContextCompat.getColor(holder.itemView.context, tur.renk)
                        k.ikon.setImageResource(tur.ikon)
                        k.ikon.imageTintList = ColorStateList.valueOf(renk)
                        k.ikon.backgroundTintList = ColorStateList.valueOf(ColorUtils.setAlphaComponent(renk, 36))
                    }
                    k.root.setOnClickListener { tur?.let { t -> KatalogGezinme.detayiAc(it.context, t, s.belgeId, s.ad) } }
                }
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
