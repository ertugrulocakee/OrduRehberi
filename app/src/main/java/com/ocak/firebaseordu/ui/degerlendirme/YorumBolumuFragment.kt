package com.ocak.firebaseordu.ui.degerlendirme

import com.ocak.firebaseordu.ui.ortak.gorselYukle

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.data.repository.DegerlendirmeDepo
import com.ocak.firebaseordu.domain.Degerlendirme
import com.ocak.firebaseordu.domain.DegerlendirmeOzeti
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.firebaseordu.ui.hesap.UygulamaGirisActivity
import android.content.Intent
import android.net.Uri
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import com.ocak.firebaseordu.databinding.FragmentYorumBolumuBinding
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Her detay ekraninin altina eklenen ortak "Yorumlar ve Puanlar" bolumu.
 * Ortalama + yildiz dagilimi, yorum yazma/guncelleme/silme ve son yorumlar.
 */
class YorumBolumuFragment : Fragment() {

    private var _b: FragmentYorumBolumuBinding? = null
    private val b get() = _b!!
    private var dinleyici: ListenerRegistration? = null
    private var belgeId: String? = null
    private var tumListe: List<Degerlendirme> = emptyList()
    private var benimki: Degerlendirme? = null
    private var gonderiliyor = false
    private lateinit var adapter: DegerlendirmeAdapter

    // Fotograf: yeni secilen (henuz yuklenmedi), kayitli olan ve kaldirildi mi
    private var secilenFoto: Uri? = null
    private var kayitliFoto: String = ""
    private var fotoKaldirildi = false
    private val fotoSecici = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && _b != null) {
            secilenFoto = uri
            fotoKaldirildi = false
            fotoOnizlemeGuncelle()
        }
    }

    private val koleksiyon get() = requireArguments().getString(KOLEKSIYON).orEmpty()
    private val baslik get() = requireArguments().getString(BASLIK).orEmpty()
    private val benimUid get() = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _b = FragmentYorumBolumuBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, s: Bundle?) {
        adapter = DegerlendirmeAdapter(requireActivity())
        b.sonYorumlar.layoutManager = LinearLayoutManager(requireContext())
        b.sonYorumlar.adapter = adapter
        b.benimPuanim.setOnRatingBarChangeListener { _, puan, _ ->
            b.puanEtiketi.text = Degerlendirmeler.puanEtiketi(puan.toInt())
        }
        b.gonderButonu.setOnClickListener { gonder() }
        b.silButonu.setOnClickListener { silmeyiSor() }
        b.fotoEkle.setOnClickListener {
            if (benimUid == null) return@setOnClickListener gonder()
            fotoSecici.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        b.fotoKaldir.setOnClickListener {
            secilenFoto = null
            fotoKaldirildi = true
            fotoOnizlemeGuncelle()
        }
        b.tumunuGor.setOnClickListener {
            val id = belgeId ?: return@setOnClickListener
            startActivity(TumDegerlendirmelerActivity.intent(requireContext(), koleksiyon, id, baslik))
        }
        ozetiGoster(DegerlendirmeOzeti.BOS)
        formuGuncelle()
        belgeyiBulVeDinle()
    }

    private fun belgeyiBulVeDinle() {
        val args = requireArguments()
        val hazir = args.getString(BELGE_ID)
        viewLifecycleOwner.lifecycleScope.launch {
            val id = hazir?.takeIf { it.isNotBlank() } ?: runCatching {
                val ad = args.getString(AD).orEmpty()
                if (ad.isBlank()) null else DegerlendirmeDepo.belgeIdBul(koleksiyon, args.getString(AD_ALANI).orEmpty(), ad)
            }.getOrNull()
            if (_b == null) return@launch
            belgeId = id
            if (id == null) {
                b.bosMesaj.text = "Bu içerik için yorumlar şu an yüklenemiyor"
                b.bosMesaj.isVisible = true
                b.gonderButonu.isEnabled = false
                return@launch
            }
            dinleyici = DegerlendirmeDepo.dinle(koleksiyon, id, ::listeGeldi) {
                if (_b != null && benimUid == null) {
                    b.bosMesaj.text = "Yorumları görmek için giriş yapın"
                    b.bosMesaj.isVisible = true
                }
            }
        }
    }

    private fun listeGeldi(liste: List<Degerlendirme>) {
        if (_b == null) return
        val uid = benimUid
        tumListe = Degerlendirmeler.sirala(liste, uid)
        val oncekiBenimki = benimki
        benimki = liste.firstOrNull { it.uid == uid }
        ozetiGoster(Degerlendirmeler.ozetle(liste))
        b.bosMesaj.text = "Henüz değerlendirme yok. İlk yorumu sen yap!"
        b.bosMesaj.isVisible = liste.isEmpty()
        adapter.submitList(tumListe.take(SON_YORUM_SAYISI))
        b.tumunuGor.isVisible = liste.size > SON_YORUM_SAYISI
        b.tumunuGor.text = "Tüm yorumları gör (${liste.size})"
        // Kendi yorumu ilk kez geldiginde formu onunla doldur
        if (oncekiBenimki == null && benimki != null && b.metin.text.isNullOrBlank()) {
            b.benimPuanim.rating = benimki!!.puan.toFloat()
            b.metin.setText(benimki!!.metin)
            kayitliFoto = benimki!!.foto
            fotoOnizlemeGuncelle()
        }
        formuGuncelle()
    }

    private fun ozetiGoster(ozet: DegerlendirmeOzeti) {
        b.ortalama.text = if (ozet.adet == 0) "–" else String.format(Locale("tr", "TR"), "%.1f", ozet.ortalama)
        b.ortalamaYildiz.rating = ozet.ortalama
        b.adet.text = if (ozet.adet == 0) "Henüz puan yok" else "${ozet.adet} değerlendirme"
        val cubuklar = listOf(b.cubuk1, b.cubuk2, b.cubuk3, b.cubuk4, b.cubuk5)
        cubuklar.forEachIndexed { i, c -> c.progress = ozet.yuzde(i + 1) }
    }

    private fun formuGuncelle() {
        val girisli = benimUid != null
        b.formBasligi.text = when {
            !girisli -> "Yorum yapmak için giriş yapın"
            benimki != null -> "Değerlendirmen"
            else -> "Deneyimini paylaş"
        }
        b.benimPuanim.isEnabled = girisli
        b.metinKutusu.isEnabled = girisli
        b.silButonu.isVisible = girisli && benimki != null
        b.gonderButonu.text = when {
            !girisli -> "Giriş yap"
            benimki != null -> "Güncelle"
            else -> "Paylaş"
        }
        b.gonderButonu.isEnabled = !gonderiliyor
        b.fotoEkle.isEnabled = girisli && !gonderiliyor
    }

    private fun fotoOnizlemeGuncelle() {
        val yeni = secilenFoto
        when {
            yeni != null -> { b.fotoOnizleme.setImageURI(yeni); b.fotoOnizlemeKutusu.isVisible = true }
            !fotoKaldirildi && kayitliFoto.isNotBlank() -> { b.fotoOnizleme.gorselYukle(kayitliFoto); b.fotoOnizlemeKutusu.isVisible = true }
            else -> b.fotoOnizlemeKutusu.isVisible = false
        }
        b.fotoEkle.text = if (b.fotoOnizlemeKutusu.isVisible) "Fotoğrafı değiştir" else "Fotoğraf ekle"
    }

    private fun gonder() {
        if (benimUid == null) {
            startActivity(Intent(requireContext(), UygulamaGirisActivity::class.java))
            return
        }
        val id = belgeId ?: return
        val puan = b.benimPuanim.rating.toInt()
        val metin = b.metin.text?.toString().orEmpty()
        Degerlendirmeler.dogrula(metin, puan)?.let { mesaj(it); return }
        gonderiliyor = true
        formuGuncelle()
        val guncelleme = benimki != null
        viewLifecycleOwner.lifecycleScope.launch {
            val sonuc = runCatching {
                val foto = when {
                    secilenFoto != null -> {
                        b.gonderButonu.text = "Fotoğraf yükleniyor…"
                        DegerlendirmeDepo.fotoYukle(requireContext().applicationContext, secilenFoto!!)
                    }
                    fotoKaldirildi -> ""
                    else -> null
                }
                DegerlendirmeDepo.kaydet(koleksiyon, id, puan, metin, baslik, foto)
                if (foto != null) { kayitliFoto = foto; secilenFoto = null; fotoKaldirildi = false }
            }
            gonderiliyor = false
            if (_b == null) return@launch
            formuGuncelle()
            sonuc.onSuccess { mesaj(if (guncelleme) "Değerlendirmen güncellendi" else "Teşekkürler! Yorumun paylaşıldı") }
                .onFailure { mesaj("Yorum gönderilemedi: ${it.localizedMessage ?: "bağlantını kontrol et"}") }
        }
    }

    private fun silmeyiSor() {
        val id = belgeId ?: return
        val uid = benimUid ?: return
        AlertDialog.Builder(requireContext())
            .setTitle("Yorumun silinsin mi?")
            .setMessage("Puanın ve yorumun kaldırılacak.")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Sil") { _, _ ->
                lifecycleScope.launch {
                    runCatching { DegerlendirmeDepo.sil(koleksiyon, id, uid) }
                        .onSuccess {
                            benimki = null
                            if (_b != null) {
                                b.benimPuanim.rating = 0f
                                b.puanEtiketi.text = ""
                                b.metin.setText("")
                                secilenFoto = null; kayitliFoto = ""; fotoKaldirildi = false
                                fotoOnizlemeGuncelle()
                                formuGuncelle()
                            }
                            mesaj("Yorumun silindi")
                        }
                        .onFailure { mesaj("Silinemedi: ${it.localizedMessage}") }
                }
            }.show()
    }

    private fun mesaj(m: String) {
        context?.let { Toast.makeText(it, m, Toast.LENGTH_SHORT).show() }
    }

    override fun onDestroyView() {
        dinleyici?.remove()
        dinleyici = null
        _b = null
        super.onDestroyView()
    }

    companion object {
        const val KOLEKSIYON = "koleksiyon"
        const val AD_ALANI = "adAlani"
        const val AD = "ad"
        const val BELGE_ID = "belgeId"
        const val BASLIK = "baslik"
        const val SON_YORUM_SAYISI = 3

        fun yeni(koleksiyon: String, adAlani: String, ad: String?, belgeId: String? = null) =
            YorumBolumuFragment().apply {
                arguments = bundleOf(KOLEKSIYON to koleksiyon, AD_ALANI to adAlani, AD to ad, BELGE_ID to belgeId, BASLIK to ad)
            }

        /** Detay ekranlarindan tek satirla eklemek icin. */
        fun ekle(etkinlik: FragmentActivity, kayitli: Bundle?, koleksiyon: String, adAlani: String, ad: String?, belgeId: String? = null) {
            if (kayitli != null) return
            if (etkinlik.findViewById<View>(R.id.yorumBolumu) == null) return
            etkinlik.supportFragmentManager.beginTransaction()
                .replace(R.id.yorumBolumu, yeni(koleksiyon, adAlani, ad, belgeId))
                .commit()
        }
    }
}

