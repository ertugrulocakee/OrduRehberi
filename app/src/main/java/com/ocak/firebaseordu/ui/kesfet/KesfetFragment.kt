package com.ocak.firebaseordu.ui.kesfet

import com.ocak.firebaseordu.data.repository.SosyalDepo
import com.ocak.firebaseordu.domain.KesfetMantigi
import com.ocak.firebaseordu.domain.Siralama
import com.ocak.firebaseordu.domain.model.Mekan
import com.ocak.firebaseordu.domain.model.MekanKategorisi
import com.ocak.firebaseordu.ui.anasayfa.EnBasaKaydirilabilir
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.firebaseordu.ui.seyahat.MekanAdapter
import com.ocak.firebaseordu.ui.seyahat.VitrinAdapter
import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.chip.Chip
import com.google.firebase.firestore.ListenerRegistration
import com.ocak.firebaseordu.databinding.FragmentKesfetBinding
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * TripAdvisor tarzi kesif ekrani: tum mekanlar gezgin puanlarina gore siralanir,
 * kategori / arama / yakinlik ile filtrelenir ve favorilere kaydedilebilir.
 */
class KesfetFragment : Fragment(), EnBasaKaydirilabilir {

    private var _binding: FragmentKesfetBinding? = null
    private val binding get() = _binding!!

    private val vitrinAdapter = VitrinAdapter { Gezinme.mekanDetayiniAc(requireContext(), it) }
    private val mekanAdapter = MekanAdapter(
        tiklandi = { Gezinme.mekanDetayiniAc(requireContext(), it) },
        favoriDegisti = { mekan, ekle -> favoriDegistir(mekan, ekle) },
    )

    private var mekanlar: List<Mekan> = emptyList()
    private var kategori: MekanKategorisi? = null
    private var siralama = Siralama.EN_IYI
    private var konum: Pair<Double, Double>? = null
    private var sonYukleme = 0L
    private var favoriDinleyici: ListenerRegistration? = null

    private val konumIzni = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { sonuc ->
        if (sonuc.values.any { it }) konumuAl() else {
            uyar("Yakınındaki yerleri görmek için konum izni gerekiyor")
            siralamaSec(Siralama.EN_IYI)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentKesfetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.vitrin.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.vitrin.adapter = vitrinAdapter
        binding.liste.layoutManager = LinearLayoutManager(requireContext())
        binding.liste.adapter = mekanAdapter

        (listOf<MekanKategorisi?>(null) + MekanKategorisi.entries).forEachIndexed { i, k ->
            binding.kategoriler.addView(Chip(requireContext()).apply {
                text = k?.baslik ?: "Tümü"
                isCheckable = true
                isChecked = i == 0
                id = View.generateViewId()
                setOnClickListener { kategori = k; goster() }
            })
        }
        Siralama.entries.forEach { s ->
            binding.siralama.addView(Chip(requireContext()).apply {
                text = s.baslik
                isCheckable = true
                isChecked = s == siralama
                id = View.generateViewId()
                tag = s
                setOnClickListener { siralamaSec(s) }
            })
        }

        binding.aramaKutusu.doAfterTextChanged { goster() }
        binding.yenile.setOnRefreshListener { yukle() }

        favoriDinleyici = SosyalDepo.favorileriDinle { mekanAdapter.favoriler = it }
        yukle()
    }

    override fun onResume() {
        super.onResume()
        // Ayrinti ekraninda yorum yapilmis olabilir: puanlari ara ara tazele.
        if (sonYukleme > 0 && System.currentTimeMillis() - sonYukleme > 2 * 60_000) yukle()
    }

    private fun yukle() {
        sonYukleme = System.currentTimeMillis()
        if (mekanlar.isEmpty()) binding.yukleniyor.isVisible = true
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching { SosyalDepo.mekanlariYukle() }
                .onSuccess { mekanlar = it }
                .onFailure { uyar(it.localizedMessage) }
            _binding?.let {
                it.yukleniyor.isVisible = false
                it.yenile.isRefreshing = false
            }
            goster()
        }
    }

    private fun siralamaSec(s: Siralama) {
        siralama = s
        val b = _binding ?: return
        for (i in 0 until b.siralama.childCount) {
            val chip = b.siralama.getChildAt(i) as Chip
            chip.isChecked = chip.tag == s
        }
        if (s == Siralama.YAKINIMDA && konum == null) {
            val izinVar = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                .any { ContextCompat.checkSelfPermission(requireContext(), it) == PackageManager.PERMISSION_GRANTED }
            if (izinVar) konumuAl() else konumIzni.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
        goster()
    }

    @SuppressLint("MissingPermission")
    private fun konumuAl() {
        viewLifecycleOwner.lifecycleScope.launch {
            val istemci = LocationServices.getFusedLocationProviderClient(requireContext())
            val yer = runCatching {
                istemci.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null).await()
                    ?: istemci.lastLocation.await()
            }.getOrNull()
            if (yer == null) {
                uyar("Konum alınamadı. Konum servisinin açık olduğundan emin olun.")
            } else {
                konum = yer.latitude to yer.longitude
                goster()
            }
        }
    }

    private fun goster() {
        val b = _binding ?: return
        val sorgu = b.aramaKutusu.text?.toString().orEmpty()
        val sonuc = KesfetMantigi.uygula(mekanlar, kategori, sorgu, siralama, konum)
        val enIyiler = KesfetMantigi.enIyiler(mekanlar, kategori)

        b.vitrinAlani.isVisible = sorgu.isBlank() && enIyiler.isNotEmpty()
        vitrinAdapter.submitList(enIyiler)

        mekanAdapter.konum = konum
        mekanAdapter.siraGoster = siralama == Siralama.EN_IYI && sorgu.isBlank()
        mekanAdapter.submitList(sonuc) { mekanAdapter.notifyItemRangeChanged(0, sonuc.size) }

        val toplamYorum = sonuc.sumOf { it.yorumSayisi }
        b.listeBasligi.text = "${kategori?.baslik ?: "Tüm Mekanlar"} · ${sonuc.size} yer, $toplamYorum yorum"
        b.bosMesaj.isVisible = sonuc.isEmpty() && !b.yukleniyor.isVisible
    }

    private fun favoriDegistir(mekan: Mekan, ekle: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching { SosyalDepo.favoriDegistir(mekan, ekle) }
                .onSuccess { uyar(if (ekle) "${mekan.ad} favorilerine eklendi" else "Favorilerden çıkarıldı") }
                .onFailure { uyar(it.localizedMessage) }
        }
    }

    override fun enBasaKaydir() {
        _binding?.kaydirma?.smoothScrollTo(0, 0)
    }

    private fun uyar(mesaj: String?) {
        context?.let { Toast.makeText(it, mesaj ?: "Bir hata oluştu", Toast.LENGTH_SHORT).show() }
    }

    override fun onDestroyView() {
        favoriDinleyici?.remove()
        super.onDestroyView()
        _binding = null
    }
}
