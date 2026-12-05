package com.ocak.firebaseordu.ui.kultur

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.data.repository.DegerlendirmeDepo
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.firebaseordu.domain.KulturIcerigi
import com.ocak.firebaseordu.ui.anasayfa.EnBasaKaydirilabilir
import com.ocak.firebaseordu.ui.hava.HavaActivity
import com.ocak.firebaseordu.ui.katalog.EtkinlikListesiActivity
import com.ocak.firebaseordu.ui.katalog.HayvanIsiListesiActivity
import com.ocak.firebaseordu.ui.katalog.MedyaListesiActivity
import com.ocak.firebaseordu.ui.katalog.MuzikListesiActivity
import com.ocak.firebaseordu.ui.katalog.OkulListesiActivity
import com.ocak.firebaseordu.ui.katalog.SanayiListesiActivity
import com.ocak.firebaseordu.ui.katalog.SporListesiActivity
import com.ocak.firebaseordu.ui.katalog.TarimUrunuListesiActivity
import com.ocak.firebaseordu.ui.katalog.YemekListesiActivity
import com.ocak.firebaseordu.ui.katalog.YetkiliListesiActivity
import com.ocak.firebaseordu.ui.ortak.IcerikTuru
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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.ocak.firebaseordu.databinding.ItemFavoriIcerikBinding
import kotlinx.coroutines.launch
import androidx.recyclerview.widget.RecyclerView
import com.ocak.firebaseordu.databinding.FragmentKulturBinding
import com.ocak.firebaseordu.databinding.ItemKulturKartiBinding

/** Ordu'nun kulturel icerikleri icin tek giris noktasi. */
class KulturFragment : Fragment(), EnBasaKaydirilabilir {

    private var _binding: FragmentKulturBinding? = null
    private val binding get() = _binding!!
    private var bilgiSirasi = -1

    private data class Kart(val baslik: String, val aciklama: String, @DrawableRes val ikon: Int, @ColorRes val renk: Int, val hedef: Class<out Activity>)

    private val kartlar = listOf(
        Kart("Yöresel Lezzetler", "Ordu mutfağı", R.drawable.ic_k_yemek, R.color.kategori_findik, YemekListesiActivity::class.java),
        Kart("Türküler", "Yöresel müzik", R.drawable.ic_k_muzik, R.color.kategori_mor, MuzikListesiActivity::class.java),
        Kart("Kültür & Sanat", "Etkinlik takvimi", R.drawable.ic_k_etkinlik, R.color.kategori_kirmizi, EtkinlikListesiActivity::class.java),
        Kart("Fındık & Tarım", "Toprağın bereketi", R.drawable.ic_k_tarim, R.color.kategori_yesil, TarimUrunuListesiActivity::class.java),
        Kart("Hayvancılık", "Arıcılık ve dahası", R.drawable.ic_k_hayvan, R.color.kategori_sari, HayvanIsiListesiActivity::class.java),
        Kart("Yerel Medya", "Gazete, radyo, TV", R.drawable.ic_k_medya, R.color.kategori_kirmizi, MedyaListesiActivity::class.java),
        Kart("Spor", "Ordu kulüpleri", R.drawable.ic_k_spor, R.color.kategori_deniz, SporListesiActivity::class.java),
        Kart("Eğitim", "Okullar", R.drawable.ic_k_egitim, R.color.kategori_mavi, OkulListesiActivity::class.java),
        Kart("Sanayi", "Üretim ve firmalar", R.drawable.ic_k_sanayi, R.color.kategori_findik, SanayiListesiActivity::class.java),
        Kart("Yönetim", "Kamu yetkilileri", R.drawable.ic_k_yetkili, R.color.kategori_mor, YetkiliListesiActivity::class.java),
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
                b.root.setOnClickListener { startActivity(Intent(requireContext(), k.hedef)) }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        favorileriYukle()
    }

    /** Yorum puanlarina gore "Toplulugun Favorileri" vitrini; hic puan yoksa bolum gizli kalir. */
    private fun favorileriYukle() {
        viewLifecycleOwner.lifecycleScope.launch {
            val liste = runCatching { Degerlendirmeler.enSevilenler(DegerlendirmeDepo.tumu()) }.getOrDefault(emptyList())
            val b = _binding ?: return@launch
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
                    val tur = IcerikTuru.bul(s.koleksiyon)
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
                    k.root.setOnClickListener { tur?.detayiAc(it.context, s.ad, s.belgeId) }
                }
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
