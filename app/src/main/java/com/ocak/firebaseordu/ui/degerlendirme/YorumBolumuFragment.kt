package com.ocak.firebaseordu.ui.degerlendirme

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.databinding.FragmentYorumBolumuBinding
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.core.ui.kisaMesaj
import com.ocak.ordu.core.ui.toplaGorunum
import com.ocak.ordu.feature.hesap.UygulamaGirisActivity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

/**
 * Her detay ekraninin altina eklenen ortak "Yorumlar ve Puanlar" bolumu.
 * Ortalama + yildiz dagilimi, yorum yazma/guncelleme/silme ve son yorumlar. Durum [YorumBolumuViewModel]'de.
 */
@AndroidEntryPoint
class YorumBolumuFragment : Fragment() {

    private var _b: FragmentYorumBolumuBinding? = null
    private val b get() = _b!!
    private val vm: YorumBolumuViewModel by viewModels()
    private var formDolduruldu = false

    private val fotoSecici = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.fotoSec(uri)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _b = FragmentYorumBolumuBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, s: Bundle?) {
        formDolduruldu = s?.getBoolean(FORM_DOLU) ?: false
        val adapter = DegerlendirmeAdapter(vm)
        b.sonYorumlar.layoutManager = LinearLayoutManager(requireContext())
        b.sonYorumlar.adapter = adapter
        b.benimPuanim.setOnRatingBarChangeListener { _, puan, _ -> b.puanEtiketi.text = Degerlendirmeler.puanEtiketi(puan.toInt()) }
        b.gonderButonu.setOnClickListener { vm.gonder(b.benimPuanim.rating.toInt(), b.metin.text?.toString().orEmpty()) }
        b.silButonu.setOnClickListener { silmeyiSor() }
        b.fotoEkle.setOnClickListener {
            if (vm.benimUid == null) girisiAc()
            else fotoSecici.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        b.fotoKaldir.setOnClickListener { vm.fotoKaldir() }
        b.tumunuGor.setOnClickListener {
            startActivity(TumDegerlendirmelerActivity.intent(requireContext(), vm.tur.koleksiyon, vm.belgeId, vm.baslik))
        }

        toplaGorunum(vm.durum) { d ->
            ozetiGoster(d)
            adapter.submitList(d.sonYorumlar)
            b.bosMesaj.text = d.bosMesaji
            b.bosMesaj.isVisible = d.bosMesaji != null
            b.tumunuGor.isVisible = d.toplam > YorumBolumuViewModel.SON_YORUM_SAYISI
            b.tumunuGor.text = metin(MR.string.tum_yorumlari_gor, d.toplam)
            // Kendi yorumu ilk kez geldiginde formu onunla doldur
            val benimki = d.benimki
            if (!formDolduruldu && benimki != null && b.metin.text.isNullOrBlank()) {
                b.benimPuanim.rating = benimki.puan.toFloat()
                b.metin.setText(benimki.metin)
                formDolduruldu = true
            }
            formuGuncelle(d)
        }
        toplaGorunum(vm.olaylar) { o ->
            when (o) {
                is YorumOlayi.Mesaj -> kisaMesaj(o.metin)
                YorumOlayi.GirisGerekli -> girisiAc()
                YorumOlayi.Silindi -> {
                    b.benimPuanim.rating = 0f
                    b.puanEtiketi.text = ""
                    b.metin.setText("")
                    formDolduruldu = false
                }
            }
        }
    }

    private fun ozetiGoster(d: YorumBolumuDurumu) {
        val ozet = d.ozet
        b.ortalama.text = if (ozet.adet == 0) "–" else String.format(Locale("tr", "TR"), "%.1f", ozet.ortalama)
        b.ortalamaYildiz.rating = ozet.ortalama
        b.adet.text = if (ozet.adet == 0) metin(MR.string.henuz_puan_yok) else metin(MR.string.degerlendirme, ozet.adet)
        listOf(b.cubuk1, b.cubuk2, b.cubuk3, b.cubuk4, b.cubuk5).forEachIndexed { i, c -> c.progress = ozet.yuzde(i + 1) }
    }

    private fun formuGuncelle(d: YorumBolumuDurumu) {
        val f = d.form
        b.formBasligi.text = when {
            !d.girisli -> metin(MR.string.yorum_yapmak_icin_giris_yapin)
            d.benimki != null -> metin(MR.string.degerlendirmen)
            else -> metin(MR.string.deneyimini_paylas)
        }
        b.benimPuanim.isEnabled = d.girisli
        b.metinKutusu.isEnabled = d.girisli
        b.silButonu.isVisible = d.girisli && d.benimki != null
        b.gonderButonu.text = when {
            f.fotoYukleniyor -> metin(MR.string.fotograf_yukleniyor)
            !d.girisli -> metin(MR.string.giris_yap)
            d.benimki != null -> metin(MR.string.guncelle)
            else -> metin(MR.string.paylas_2)
        }
        b.gonderButonu.isEnabled = !f.gonderiliyor && (d.hata == null || !d.girisli)
        b.fotoEkle.isEnabled = d.girisli && !f.gonderiliyor
        when {
            f.secilenFoto != null -> b.fotoOnizleme.setImageURI(f.secilenFoto)
            d.kayitliFoto != null -> b.fotoOnizleme.gorselYukle(d.kayitliFoto)
        }
        b.fotoOnizlemeKutusu.isVisible = d.fotoVar
        b.fotoEkle.text = if (d.fotoVar) metin(MR.string.fotografi_degistir) else metin(MR.string.fotograf_ekle)
    }

    private fun girisiAc() = startActivity(Intent(requireContext(), UygulamaGirisActivity::class.java))

    private fun silmeyiSor() {
        AlertDialog.Builder(requireContext())
            .setTitle(metin(MR.string.yorumun_silinsin_mi))
            .setMessage(metin(MR.string.puanin_ve_yorumun_kaldirilacak))
            .setNegativeButton(metin(MR.string.vazgec), null)
            .setPositiveButton(metin(MR.string.sil_2)) { _, _ -> vm.sil() }
            .show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(FORM_DOLU, formDolduruldu)
    }

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }

    companion object {
        private const val FORM_DOLU = "formDolduruldu"

        fun yeni(tur: KatalogTuru, belgeId: String, baslik: String) = YorumBolumuFragment().apply {
            arguments = bundleOf(
                YorumBolumuViewModel.EK_TUR to tur.name,
                YorumBolumuViewModel.EK_ID to belgeId,
                YorumBolumuViewModel.EK_BASLIK to baslik,
            )
        }
    }
}
