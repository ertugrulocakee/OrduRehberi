package com.ocak.firebaseordu.sosyal

import android.content.Intent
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
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.FragmentYorumBolumuBinding
import com.ocak.firebaseordu.databinding.ItemDegerlendirmeBinding
import com.ocak.firebaseordu.util.gorselYukle
import com.ocak.firebaseordu.view.UygulamaGirisActivity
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
    private val adapter = DegerlendirmeAdapter()

    private val koleksiyon get() = requireArguments().getString(KOLEKSIYON).orEmpty()
    private val baslik get() = requireArguments().getString(BASLIK).orEmpty()
    private val benimUid get() = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _b = FragmentYorumBolumuBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, s: Bundle?) {
        b.sonYorumlar.layoutManager = LinearLayoutManager(requireContext())
        b.sonYorumlar.adapter = adapter
        b.benimPuanim.setOnRatingBarChangeListener { _, puan, _ ->
            b.puanEtiketi.text = Degerlendirmeler.puanEtiketi(puan.toInt())
        }
        b.gonderButonu.setOnClickListener { gonder() }
        b.silButonu.setOnClickListener { silmeyiSor() }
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
            val sonuc = runCatching { DegerlendirmeDepo.kaydet(koleksiyon, id, puan, metin) }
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

/** Yorum satiri; hem detay ekraninda hem tum yorumlar ekraninda kullanilir. */
class DegerlendirmeAdapter : ListAdapter<Degerlendirme, DegerlendirmeAdapter.Tutucu>(Fark) {

    class Tutucu(val b: ItemDegerlendirmeBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Tutucu(ItemDegerlendirmeBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: Tutucu, position: Int) {
        val d = getItem(position)
        val benim = d.uid == FirebaseAuth.getInstance().currentUser?.uid
        h.b.ad.text = if (benim) "${d.ad} (sen)" else d.ad
        h.b.puan.rating = d.puan.toFloat()
        h.b.zaman.text = "${Degerlendirmeler.puanEtiketi(d.puan)} · ${Hesaplamalar.zamanOnce(System.currentTimeMillis(), d.tarihMs)}"
        h.b.metin.text = d.metin
        h.b.metin.isVisible = d.metin.isNotBlank()
        if (d.resim.isNotBlank()) h.b.avatar.gorselYukle(d.resim) else h.b.avatar.setImageResource(R.drawable.ic_nav_profil)
        h.b.avatar.setOnClickListener { Gezinme.profiliAc(it.context, d.uid) }
        h.b.ad.setOnClickListener { Gezinme.profiliAc(it.context, d.uid) }
    }

    object Fark : DiffUtil.ItemCallback<Degerlendirme>() {
        override fun areItemsTheSame(a: Degerlendirme, b: Degerlendirme) = a.uid == b.uid
        override fun areContentsTheSame(a: Degerlendirme, b: Degerlendirme) = a == b
    }
}
