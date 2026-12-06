package com.ocak.firebaseordu.ui.akis

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.databinding.FragmentAkisBinding
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.ui.anasayfa.EnBasaKaydirilabilir
import com.ocak.firebaseordu.ui.deneyim.OrduDeneyimPaylasActivity
import com.ocak.firebaseordu.ui.hikaye.HikayeIzleyiciActivity
import com.ocak.firebaseordu.ui.hikaye.HikayeSatiriAdapter
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.core.ui.kisaMesaj
import com.ocak.ordu.core.ui.toplaGorunum

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.InputFilter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.textfield.TextInputEditText
import dagger.hilt.android.AndroidEntryPoint

/** Sosyal akis: tum deneyimler, takip edilenler veya mekan turune gore filtrelenebilir. */
@AndroidEntryPoint
class AkisFragment : Fragment(), AkisAdapter.Olaylar, EnBasaKaydirilabilir {

    private var _binding: FragmentAkisBinding? = null
    private val binding get() = _binding!!
    private val vm: AkisViewModel by viewModels()
    private val adapter = AkisAdapter(this)
    override val benimUid: String? get() = vm.benimUid

    private val hikayeAdapter = HikayeSatiriAdapter(
        benim = { vm.benimUid },
        izle = { grup -> startActivity(HikayeIzleyiciActivity.intent(requireContext(), grup.uid)) },
        ekle = { if (vm.hikayeEklenebilirMi()) hikayeGorseli.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
    )
    private val hikayeGorseli = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) hikayeAciklamasiSor(uri)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAkisBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun hikayeAciklamasiSor(uri: Uri) {
        val kutu = TextInputEditText(requireContext()).apply {
            hint = metin(MR.string.kisa_bir_not_istege_bagli)
            filters = arrayOf(InputFilter.LengthFilter(150))
        }
        val kap = FrameLayout(requireContext()).apply {
            val p = (20 * resources.displayMetrics.density).toInt()
            setPadding(p, p / 2, p, 0)
            addView(kutu)
        }
        AlertDialog.Builder(requireContext())
            .setTitle(metin(MR.string.hikayene_ekle))
            .setMessage(metin(MR.string.fotografin_24_saat_boyunca_akisin_en))
            .setView(kap)
            .setNegativeButton(metin(MR.string.vazgec), null)
            .setPositiveButton(metin(MR.string.paylas_2)) { _, _ -> vm.hikayeEkle(uri, kutu.text?.toString().orEmpty()) }
            .show()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.hikayeler.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.hikayeler.adapter = hikayeAdapter
        binding.liste.layoutManager = LinearLayoutManager(requireContext())
        binding.liste.adapter = adapter

        val cipler = vm.filtreler.associateWith { ad ->
            Chip(requireContext()).apply {
                text = AkisViewModel.filtreAdi(ad)
                isCheckable = true
                id = View.generateViewId()
                setOnClickListener { vm.filtrele(ad) }
            }.also { binding.filtreler.addView(it) }
        }

        binding.paylasimYap.setOnClickListener {
            startActivity(Intent(requireContext(), OrduDeneyimPaylasActivity::class.java))
        }
        binding.liste.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (dy > 8) binding.paylasimYap.shrink() else if (dy < -8) binding.paylasimYap.extend()
            }
        })
        binding.yenile.setOnRefreshListener { vm.yenile() }

        toplaGorunum(vm.durum) { d ->
            binding.yenile.isRefreshing = false
            binding.yukleniyor.isVisible = d.yukleniyor
            cipler[d.filtre]?.isChecked = true
            adapter.submitList(d.liste)
            binding.bosMesaj.isVisible = d.bosMesaji != null
            binding.bosMesaj.text = d.bosMesaji
            d.hata?.let { kisaMesaj(it) }
        }
        toplaGorunum(vm.hikayeGruplari) { g ->
            binding.hikayeler.isVisible = g != null
            hikayeAdapter.guncelle(g.orEmpty())
        }
        toplaGorunum(vm.olaylar) { if (it is EkranOlayi.Mesaj) kisaMesaj(it.metin) }
    }

    override fun begen(gonderi: AkisGonderisi, begen: Boolean) = vm.begen(gonderi, begen)
    override fun yorumlar(gonderi: AkisGonderisi) = Gezinme.yorumlariAc(requireContext(), gonderi.id)
    override fun paylas(gonderi: AkisGonderisi) = Gezinme.paylas(requireContext(), gonderi)
    override fun profil(uid: String) = Gezinme.profiliAc(requireContext(), uid)

    override fun sil(gonderi: AkisGonderisi) {
        AlertDialog.Builder(requireContext())
            .setTitle(metin(MR.string.deneyimi_sil))
            .setMessage(metin(MR.string.bu_paylasim_kalici_olarak_silinecek))
            .setPositiveButton(metin(MR.string.sil_2)) { _, _ -> vm.gonderiSil(gonderi) }
            .setNegativeButton(metin(MR.string.vazgec), null)
            .show()
    }

    override fun enBasaKaydir() {
        _binding?.liste?.smoothScrollToPosition(0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
