package com.ocak.firebaseordu.ui.akis

import com.ocak.firebaseordu.data.repository.HikayeDepo
import com.ocak.firebaseordu.data.repository.SosyalDepo
import com.ocak.firebaseordu.domain.HikayeMantigi
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.domain.model.MekanKategorisi
import com.ocak.firebaseordu.ui.anasayfa.EnBasaKaydirilabilir
import com.ocak.firebaseordu.ui.deneyim.OrduDeneyimPaylasActivity
import com.ocak.firebaseordu.ui.hikaye.HikayeIzleyiciActivity
import com.ocak.firebaseordu.ui.hikaye.HikayeSatiriAdapter
import com.ocak.firebaseordu.ui.ortak.Gezinme
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.firebase.firestore.ListenerRegistration
import com.ocak.firebaseordu.databinding.FragmentAkisBinding
import kotlinx.coroutines.launch

/** Sosyal akis: tum deneyimler, takip edilenler veya mekan turune gore filtrelenebilir. */
class AkisFragment : Fragment(), AkisAdapter.Olaylar, EnBasaKaydirilabilir {

    private var _binding: FragmentAkisBinding? = null
    private val binding get() = _binding!!

    private val adapter = AkisAdapter(this)
    private var akisDinleyici: ListenerRegistration? = null
    private var kullaniciDinleyici: ListenerRegistration? = null

    private var tumGonderiler: List<AkisGonderisi> = emptyList()
    private var takipEdilenler: Set<String> = emptySet()
    private var filtre: String = HEPSI

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAkisBinding.inflate(inflater, container, false)
        return binding.root
    }

    private var hikayeDinleyici: com.google.firebase.firestore.ListenerRegistration? = null
    private val hikayeAdapter = HikayeSatiriAdapter(
        izle = { grup -> startActivity(HikayeIzleyiciActivity.intent(requireContext(), grup.uid)) },
        ekle = { hikayeEkle() },
    )
    private val hikayeGorseli = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) hikayeAciklamasiSor(uri) }

    private fun hikayeEkle() {
        if (SosyalDepo.aktifUid == null) return uyar("Hikâye paylaşmak için giriş yapmalısınız")
        hikayeGorseli.launch(
            androidx.activity.result.PickVisualMediaRequest(
                androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
            )
        )
    }

    private fun hikayeAciklamasiSor(uri: android.net.Uri) {
        val kutu = com.google.android.material.textfield.TextInputEditText(requireContext()).apply {
            hint = "Kısa bir not (isteğe bağlı)"
            filters = arrayOf(android.text.InputFilter.LengthFilter(150))
        }
        val kap = android.widget.FrameLayout(requireContext()).apply {
            val p = (20 * resources.displayMetrics.density).toInt()
            setPadding(p, p / 2, p, 0)
            addView(kutu)
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Hikâyene ekle")
            .setMessage("Fotoğrafın 24 saat boyunca akışın en üstünde görünecek.")
            .setView(kap)
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Paylaş") { _, _ ->
                val uygulama = requireContext().applicationContext
                uyar("Hikâyen yükleniyor…")
                viewLifecycleOwner.lifecycleScope.launch {
                    runCatching { HikayeDepo.ekle(uygulama, uri, kutu.text?.toString().orEmpty()) }
                        .onSuccess { uyar("Hikâyen paylaşıldı!") }
                        .onFailure { uyar("Hikâye yüklenemedi: ${it.localizedMessage}") }
                }
            }.show()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.hikayeler.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.hikayeler.adapter = hikayeAdapter
        binding.hikayeler.isVisible = SosyalDepo.aktifUid != null
        binding.liste.layoutManager = LinearLayoutManager(requireContext())
        binding.liste.adapter = adapter

        val filtreAdlari = listOf(HEPSI, TAKIP) + MekanKategorisi.entries.map { it.deneyimTuru }
        filtreAdlari.forEachIndexed { i, ad ->
            val chip = Chip(requireContext()).apply {
                text = if (ad == "Gezi Kitabı") "Gezilecek Yerler" else ad
                isCheckable = true
                isChecked = i == 0
                id = View.generateViewId()
                setOnClickListener { filtre = ad; listeyiGoster() }
            }
            binding.filtreler.addView(chip)
        }

        binding.paylasimYap.setOnClickListener {
            startActivity(Intent(requireContext(), OrduDeneyimPaylasActivity::class.java))
        }
        binding.liste.addOnScrollListener(object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
                if (dy > 8) binding.paylasimYap.shrink() else if (dy < -8) binding.paylasimYap.extend()
            }
        })
        binding.yenile.setOnRefreshListener { dinlemeyeBasla() }

        dinlemeyeBasla()
        SosyalDepo.aktifUid?.let { uid ->
            kullaniciDinleyici = SosyalDepo.kullaniciyiDinle(uid) { snap ->
                @Suppress("UNCHECKED_CAST")
                takipEdilenler = (snap?.get("takipEdilenler") as? List<String>).orEmpty().toSet()
                if (filtre == TAKIP) listeyiGoster()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        hikayeDinleyici?.remove()
        if (SosyalDepo.aktifUid != null) hikayeDinleyici = HikayeDepo.dinle { liste ->
            val gruplar = HikayeMantigi.grupla(liste, SosyalDepo.aktifUid)
            hikayeAdapter.guncelle(gruplar)
        }
    }

    override fun onStop() {
        hikayeDinleyici?.remove()
        hikayeDinleyici = null
        super.onStop()
    }

    private fun dinlemeyeBasla() {
        akisDinleyici?.remove()
        akisDinleyici = SosyalDepo.akisiDinle(
            hata = { e ->
                _binding?.let {
                    it.yenile.isRefreshing = false
                    it.yukleniyor.isVisible = false
                }
                context?.let { Toast.makeText(it, e.localizedMessage, Toast.LENGTH_LONG).show() }
            },
        ) { gonderiler ->
            tumGonderiler = gonderiler
            _binding?.let {
                it.yenile.isRefreshing = false
                it.yukleniyor.isVisible = false
            }
            listeyiGoster()
        }
    }

    private fun listeyiGoster() {
        val b = _binding ?: return
        val liste = when (filtre) {
            HEPSI -> tumGonderiler
            TAKIP -> tumGonderiler.filter { it.uid in takipEdilenler || it.uid == SosyalDepo.aktifUid }
            else -> tumGonderiler.filter { it.deneyimTuru == filtre }
        }
        adapter.submitList(liste)
        b.bosMesaj.isVisible = liste.isEmpty() && !b.yukleniyor.isVisible
        b.bosMesaj.text = when (filtre) {
            TAKIP -> "Henüz kimseyi takip etmiyorsun.\nBir gezginin adına dokunup profilinden takip edebilirsin."
            else -> "Bu kategoride henüz deneyim yok.\nİlk paylaşan sen ol!"
        }
    }

    override fun begen(gonderi: AkisGonderisi, begen: Boolean) {
        if (SosyalDepo.aktifUid == null) return uyar("Beğenmek için giriş yapmalısınız")
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching { SosyalDepo.begen(gonderi.id, begen) }.onFailure { uyar(it.localizedMessage) }
        }
    }

    override fun yorumlar(gonderi: AkisGonderisi) = Gezinme.yorumlariAc(requireContext(), gonderi.id)
    override fun paylas(gonderi: AkisGonderisi) = Gezinme.paylas(requireContext(), gonderi)
    override fun profil(uid: String) = Gezinme.profiliAc(requireContext(), uid)

    override fun sil(gonderi: AkisGonderisi) {
        AlertDialog.Builder(requireContext())
            .setTitle("Deneyimi sil")
            .setMessage("Bu paylaşım kalıcı olarak silinecek. Emin misiniz?")
            .setPositiveButton("Sil") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    runCatching { SosyalDepo.gonderiSil(gonderi.id) }
                        .onSuccess { uyar("Deneyim silindi") }
                        .onFailure { uyar(it.localizedMessage) }
                }
            }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    override fun enBasaKaydir() {
        _binding?.liste?.smoothScrollToPosition(0)
    }

    private fun uyar(mesaj: String?) {
        context?.let { Toast.makeText(it, mesaj ?: "Bir hata oluştu", Toast.LENGTH_SHORT).show() }
    }

    override fun onDestroyView() {
        akisDinleyici?.remove()
        kullaniciDinleyici?.remove()
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val HEPSI = "Hepsi"
        private const val TAKIP = "Takip Ettiklerim"
    }
}
