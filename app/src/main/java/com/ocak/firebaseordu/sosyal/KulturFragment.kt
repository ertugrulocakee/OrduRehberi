package com.ocak.firebaseordu.sosyal

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.FragmentKulturBinding
import com.ocak.firebaseordu.databinding.ItemKulturKartiBinding
import com.ocak.firebaseordu.view.EtkinlikListesiActivity
import com.ocak.firebaseordu.view.HavaActivity
import com.ocak.firebaseordu.view.HayvanIsiListesiActivity
import com.ocak.firebaseordu.view.MedyaListesiActivity
import com.ocak.firebaseordu.view.MuzikListesiActivity
import com.ocak.firebaseordu.view.NeKadarOrdulusunActivity
import com.ocak.firebaseordu.view.OkulListesiActivity
import com.ocak.firebaseordu.view.SanayiListesiActivity
import com.ocak.firebaseordu.view.SporListesiActivity
import com.ocak.firebaseordu.view.TarimUrunuListesiActivity
import com.ocak.firebaseordu.view.UlasimActivity
import com.ocak.firebaseordu.view.YemekListesiActivity
import com.ocak.firebaseordu.view.YetkiliListesiActivity

/** Ordu'nun kulturel icerikleri icin tek giris noktasi. */
class KulturFragment : Fragment(), EnBasaKaydirilabilir {

    private var _binding: FragmentKulturBinding? = null
    private val binding get() = _binding!!
    private var bilgiSirasi = -1

    private data class Kart(val baslik: String, val aciklama: String, @DrawableRes val ikon: Int, val hedef: Class<out Activity>)

    private val kartlar = listOf(
        Kart("Yöresel Lezzetler", "Ordu mutfağı", R.drawable.icons8_meal_64, YemekListesiActivity::class.java),
        Kart("Türküler", "Yöresel müzik", R.drawable.icons8_musical_notes_96, MuzikListesiActivity::class.java),
        Kart("Kültür & Sanat", "Etkinlik takvimi", R.drawable.icons8_art_book_48, EtkinlikListesiActivity::class.java),
        Kart("Fındık & Tarım", "Toprağın bereketi", R.drawable.icons8_hazelnut_30, TarimUrunuListesiActivity::class.java),
        Kart("Hayvancılık", "Arıcılık ve dahası", R.drawable.icons8_bee_64, HayvanIsiListesiActivity::class.java),
        Kart("Yerel Medya", "Gazete, radyo, TV", R.drawable.icons8_radio_64, MedyaListesiActivity::class.java),
        Kart("Spor", "Ordu kulüpleri", R.drawable.icons8_football_ball_64, SporListesiActivity::class.java),
        Kart("Eğitim", "Okullar", R.drawable.icons8_school_50, OkulListesiActivity::class.java),
        Kart("Sanayi", "Üretim ve firmalar", R.drawable.icons8_factory_64, SanayiListesiActivity::class.java),
        Kart("Yönetim", "Kamu yetkilileri", R.drawable.icons8_parliament_30, YetkiliListesiActivity::class.java),
        Kart("Hava Durumu", "Anlık Ordu havası", R.drawable.icons8_climate_change_48, HavaActivity::class.java),
        Kart("Ulaşım", "Şehir içi ulaşım", R.drawable.icons8_bus_64, UlasimActivity::class.java),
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
                b.root.setOnClickListener { startActivity(Intent(requireContext(), k.hedef)) }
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
