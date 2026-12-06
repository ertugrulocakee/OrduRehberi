package com.ocak.firebaseordu.ui.kesfet

import com.ocak.firebaseordu.domain.Siralama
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
import androidx.fragment.app.viewModels
import com.ocak.firebaseordu.ui.ortak.EkranOlayi
import com.ocak.firebaseordu.ui.ortak.kisaMesaj
import com.ocak.firebaseordu.ui.ortak.toplaGorunum
import dagger.hilt.android.AndroidEntryPoint
import com.ocak.firebaseordu.databinding.FragmentKesfetBinding
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * TripAdvisor tarzi kesif ekrani: tum mekanlar gezgin puanlarina gore siralanir,
 * kategori / arama / yakinlik ile filtrelenir ve favorilere kaydedilebilir.
 */
@AndroidEntryPoint
class KesfetFragment : Fragment(), EnBasaKaydirilabilir {

    private var _binding: FragmentKesfetBinding? = null
    private val binding get() = _binding!!

    private val vitrinAdapter = VitrinAdapter { Gezinme.mekanDetayiniAc(requireContext(), it) }
    private val mekanAdapter = MekanAdapter(
        tiklandi = { Gezinme.mekanDetayiniAc(requireContext(), it) },
        favoriDegisti = { mekan, ekle -> vm.favoriDegistir(mekan, ekle) },
    )

    private val vm: KesfetViewModel by viewModels()
    private var konumIstendi = false

    private val konumIzni = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { sonuc ->
        if (sonuc.values.any { it }) konumuAl() else vm.konumAlinamadi("Yakınındaki yerleri görmek için konum izni gerekiyor")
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

        val kategoriCipleri = (listOf<MekanKategorisi?>(null) + MekanKategorisi.entries).associateWith { k ->
            Chip(requireContext()).apply {
                text = k?.baslik ?: "Tümü"
                isCheckable = true
                id = View.generateViewId()
                setOnClickListener { vm.kategoriSec(k) }
            }.also { binding.kategoriler.addView(it) }
        }
        val siralamaCipleri = Siralama.entries.associateWith { s ->
            Chip(requireContext()).apply {
                text = s.baslik
                isCheckable = true
                id = View.generateViewId()
                setOnClickListener { vm.siralamaSec(s) }
            }.also { binding.siralama.addView(it) }
        }

        binding.aramaKutusu.doAfterTextChanged { vm.ara(it?.toString().orEmpty()) }
        binding.yenile.setOnRefreshListener { vm.yukle() }

        toplaGorunum(vm.favoriler) { mekanAdapter.favoriler = it }
        toplaGorunum(vm.olaylar) { if (it is EkranOlayi.Mesaj) kisaMesaj(it.metin) }
        toplaGorunum(vm.durum) { d ->
            kategoriCipleri[d.kategori]?.isChecked = true
            siralamaCipleri.forEach { (s, c) -> c.isChecked = s == d.siralama }
            if (d.konumGerekli && !konumIstendi) konumIste() else if (!d.konumGerekli) konumIstendi = false
            goster(d)
        }
    }

    override fun onResume() {
        super.onResume()
        vm.gerekirseTazele()
    }

    private fun konumIste() {
        konumIstendi = true
        val izinVar = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            .any { ContextCompat.checkSelfPermission(requireContext(), it) == PackageManager.PERMISSION_GRANTED }
        if (izinVar) konumuAl() else konumIzni.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    @SuppressLint("MissingPermission")
    private fun konumuAl() {
        viewLifecycleOwner.lifecycleScope.launch {
            val istemci = LocationServices.getFusedLocationProviderClient(requireContext())
            val yer = runCatching {
                istemci.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null).await()
                    ?: istemci.lastLocation.await()
            }.getOrNull()
            if (yer == null) vm.konumAlinamadi("Konum alınamadı. Konum servisinin açık olduğundan emin olun.")
            else vm.konumGeldi(yer.latitude, yer.longitude)
        }
    }

    private fun goster(d: KesfetDurumu) {
        val b = _binding ?: return
        b.yukleniyor.isVisible = d.yukleniyor && d.sonuc.isEmpty()
        b.yenile.isRefreshing = false
        b.vitrinAlani.isVisible = d.vitrinGorunur
        vitrinAdapter.submitList(d.enIyiler)
        mekanAdapter.konum = d.konum
        mekanAdapter.siraGoster = d.siraGoster
        mekanAdapter.submitList(d.sonuc) { mekanAdapter.notifyItemRangeChanged(0, d.sonuc.size) }
        b.listeBasligi.text = d.baslik
        b.bosMesaj.isVisible = d.bos
    }

    override fun enBasaKaydir() {
        _binding?.kaydirma?.smoothScrollTo(0, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
