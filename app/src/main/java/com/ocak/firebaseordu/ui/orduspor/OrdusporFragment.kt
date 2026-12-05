package com.ocak.firebaseordu.ui.orduspor

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.data.repository.OrdusporDepo
import com.ocak.firebaseordu.domain.OrdusporMantigi
import com.ocak.firebaseordu.domain.model.Mac
import com.ocak.firebaseordu.domain.model.Sonuc
import com.ocak.firebaseordu.domain.model.Tahmin
import com.ocak.firebaseordu.domain.model.TribunMesaji
import com.ocak.firebaseordu.ui.anasayfa.EnBasaKaydirilabilir
import com.ocak.firebaseordu.ui.ortak.Gezinme
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.ListenerRegistration
import com.ocak.firebaseordu.databinding.FragmentOrdusporBinding
import com.ocak.firebaseordu.databinding.ItemMacSonucuBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Orduspor taraftar merkezi: siradaki mac ve geri sayim, skor tahmini ve topluluk dagilimi,
 * form, sezon ozeti, son sonuclar, tahmin krallari, kulup tarihcesi ve Taraftar Tribunu.
 */
class OrdusporFragment : Fragment(), EnBasaKaydirilabilir {

    private var _binding: FragmentOrdusporBinding? = null
    private val binding get() = _binding!!

    private var macDinleyici: ListenerRegistration? = null
    private var tahminDinleyici: ListenerRegistration? = null
    private var tribunDinleyici: ListenerRegistration? = null

    private var maclar: List<Mac> = emptyList()
    private var siradaki: Mac? = null
    private var evGol = 0
    private var depGol = 0
    private var tahminDuzenlendi = false

    private val turkce = Locale("tr", "TR")
    private val tribunAdapter = TribunAdapter(
        begen = { m, begen -> islem { OrdusporDepo.tribunBegen(m.id, begen) } },
        sil = { m -> silmeyiSor(m) },
        profil = { uid -> Gezinme.profiliAc(requireContext(), uid) },
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentOrdusporBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.tribun.layoutManager = LinearLayoutManager(requireContext())
        binding.tribun.adapter = tribunAdapter

        binding.evArttir.setOnClickListener { sayacDegistir(ev = 1) }
        binding.evAzalt.setOnClickListener { sayacDegistir(ev = -1) }
        binding.depArttir.setOnClickListener { sayacDegistir(dep = 1) }
        binding.depAzalt.setOnClickListener { sayacDegistir(dep = -1) }
        binding.tahminKaydet.setOnClickListener { tahminiKaydet() }
        binding.tribunGonder.setOnClickListener { tribuneYaz() }

        binding.tarihce.text = VARSAYILAN_TARIHCE
        binding.tarihceDevam.setOnClickListener {
            val acik = binding.tarihce.maxLines == Int.MAX_VALUE
            binding.tarihce.maxLines = if (acik) 4 else Int.MAX_VALUE
            binding.tarihceDevam.text = if (acik) "Devamını oku" else "Daralt"
        }
        viewLifecycleOwner.lifecycleScope.launch {
            OrdusporDepo.kulupTarihcesi()?.let { _binding?.tarihce?.text = it }
        }

        macDinleyici = OrdusporDepo.maclariDinle(hata = { uyar(it.localizedMessage) }) {
            maclar = it
            maclariGoster()
        }
        tribunDinleyici = OrdusporDepo.tribunuDinle { mesajlar ->
            tribunAdapter.submitList(mesajlar)
            _binding?.tribunBos?.isVisible = mesajlar.isEmpty()
        }

        // Geri sayim her dakika tazelenir.
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    geriSayimiGuncelle()
                    delay(60_000)
                }
            }
        }
        maclariGoster()
    }

    private fun maclariGoster() {
        val b = _binding ?: return
        val simdi = System.currentTimeMillis()

        // Form seridi
        val form = OrdusporMantigi.form(maclar)
        b.formSeridi.removeAllViews()
        b.formBasligi.isVisible = form.isNotEmpty()
        form.forEach { b.formSeridi.addView(sonucRozeti(it, 30)) }

        // Siradaki mac
        val yeniSiradaki = OrdusporMantigi.siradakiMac(maclar, simdi)
        if (yeniSiradaki?.id != siradaki?.id) {
            tahminDinleyici?.remove()
            tahminDuzenlendi = false
            evGol = 0; depGol = 0
            yeniSiradaki?.let { mac ->
                tahminDinleyici = OrdusporDepo.tahminleriDinle(mac.id) { tahminleriGoster(it) }
            }
        }
        siradaki = yeniSiradaki
        b.macYok.isVisible = yeniSiradaki == null
        b.macAlani.isVisible = yeniSiradaki != null
        yeniSiradaki?.let { m ->
            val tarih = SimpleDateFormat("d MMMM EEEE, HH:mm", turkce).format(Date(m.tarihMs))
            b.macBilgisi.text = listOf(m.lig, tarih, m.stat).filter { it.isNotBlank() }.joinToString(" · ")
            b.evSahibi.text = m.evSahibi
            b.deplasman.text = m.deplasman
            sayaclariGoster()
        }
        geriSayimiGuncelle()

        // Sezon ozeti: en son oynanan macin liginden
        val sonLig = OrdusporMantigi.oynananlar(maclar).firstOrNull()?.lig?.takeIf { it.isNotBlank() }
        val ozet = OrdusporMantigi.sezonOzeti(maclar, sonLig)
        b.sezonBasligi.text = if (sonLig != null) "Sezon Özeti · $sonLig" else "Sezon Özeti"
        b.sO.text = hucre(ozet.oynanan, "Maç")
        b.sG.text = hucre(ozet.galibiyet, "G")
        b.sB.text = hucre(ozet.beraberlik, "B")
        b.sM.text = hucre(ozet.maglubiyet, "M")
        b.sAv.text = "${if (ozet.averaj > 0) "+" else ""}${ozet.averaj}\nAv (${ozet.atilan}:${ozet.yenilen})"
        b.sP.text = hucre(ozet.puan, "Puan")

        // Son sonuclar
        val oynananlar = OrdusporMantigi.oynananlar(maclar)
        b.sonuclar.removeAllViews()
        b.sonucYok.isVisible = oynananlar.isEmpty()
        oynananlar.take(8).forEach { m ->
            val satir = ItemMacSonucuBinding.inflate(layoutInflater, b.sonuclar, false)
            val sonuc = OrdusporMantigi.sonuc(m)!!
            satir.rozet.text = sonuc.kisa
            satir.rozet.backgroundTintList = ColorStateList.valueOf(renk(sonuc))
            satir.skor.text = "${m.evSahibi}  ${m.evGol} - ${m.deplasmanGol}  ${m.deplasman}"
            satir.detay.text = listOf(
                SimpleDateFormat("d MMM yyyy", turkce).format(Date(m.tarihMs)), m.lig,
            ).filter { it.isNotBlank() }.joinToString(" · ")
            b.sonuclar.addView(satir.root)
        }

        // Tahmin krallari
        viewLifecycleOwner.lifecycleScope.launch {
            val krallar = runCatching { OrdusporDepo.tahminKrallari(oynananlar) }.getOrDefault(emptyList())
            val bb = _binding ?: return@launch
            bb.krallarKarti.isVisible = krallar.isNotEmpty()
            bb.krallar.removeAllViews()
            krallar.forEachIndexed { i, k ->
                bb.krallar.addView(TextView(requireContext()).apply {
                    val madalya = when (i) { 0 -> "🥇"; 1 -> "🥈"; 2 -> "🥉"; else -> "${i + 1}." }
                    text = "$madalya  ${k.ad} — ${k.puan} puan" + if (k.tamSkor > 0) " (${k.tamSkor} tam skor)" else ""
                    textSize = 15f
                    setPadding(0, 10, 0, 10)
                    setOnClickListener { Gezinme.profiliAc(context, k.uid) }
                })
            }
        }
    }

    private fun tahminleriGoster(tahminler: List<Tahmin>) {
        val b = _binding ?: return
        val benim = tahminler.firstOrNull { it.uid == OrdusporDepo.aktifUid }
        if (benim != null && !tahminDuzenlendi) {
            evGol = if (siradaki?.icSaha != false) benim.ordusporGol else benim.rakipGol
            depGol = if (siradaki?.icSaha != false) benim.rakipGol else benim.ordusporGol
            sayaclariGoster()
        }
        b.benimTahminim.text = benim?.let {
            val m = siradaki
            if (m == null) "" else "Kayıtlı tahminin: ${m.evSahibi} ${if (m.icSaha) it.ordusporGol else it.rakipGol} - " +
                    "${if (m.icSaha) it.rakipGol else it.ordusporGol} ${m.deplasman}"
        } ?: "Henüz tahmin yapmadın."

        val d = OrdusporMantigi.tahminDagilimi(tahminler)
        b.dagilimBasligi.text = if (d.toplam == 0) "İlk tahmini sen yap!" else "Taraftarlar ne diyor? (${d.toplam} tahmin)"
        b.dagilimCubugu.isVisible = d.toplam > 0
        agirlik(b.cubukG, d.galibiyet); agirlik(b.cubukB, d.beraberlik); agirlik(b.cubukM, d.maglubiyet)
        b.dagilimMetni.isVisible = d.toplam > 0
        b.dagilimMetni.text = "Orduspor kazanır %${d.yuzde(d.galibiyet)} · Berabere %${d.yuzde(d.beraberlik)} · " +
                "Rakip kazanır %${d.yuzde(d.maglubiyet)}" +
                (d.enCokSkor?.let { "\nEn çok tahmin edilen skor (Orduspor–Rakip): $it" } ?: "")
    }

    private fun agirlik(v: View, adet: Int) {
        v.layoutParams = (v.layoutParams as LinearLayout.LayoutParams).apply { weight = adet.toFloat() }
    }

    private fun sayacDegistir(ev: Int = 0, dep: Int = 0) {
        evGol = (evGol + ev).coerceIn(0, 15)
        depGol = (depGol + dep).coerceIn(0, 15)
        tahminDuzenlendi = true
        sayaclariGoster()
    }

    private fun sayaclariGoster() {
        val b = _binding ?: return
        b.evGol.text = evGol.toString()
        b.depGol.text = depGol.toString()
    }

    private fun geriSayimiGuncelle() {
        val b = _binding ?: return
        val m = siradaki ?: return
        val simdi = System.currentTimeMillis()
        b.geriSayim.text = OrdusporMantigi.geriSayim(simdi, m.tarihMs).let { if (it == "Maç başladı") "⚽ $it" else "⏱ $it kaldı" }
        val acik = OrdusporMantigi.tahminAcik(m, simdi)
        listOf(b.evAzalt, b.evArttir, b.depAzalt, b.depArttir, b.tahminKaydet).forEach { it.isEnabled = acik }
        b.tahminKaydet.text = if (acik) "Tahminimi Kaydet" else "Tahminler kapandı"
    }

    private fun tahminiKaydet() {
        val m = siradaki ?: return
        val ordusporGol = if (m.icSaha) evGol else depGol
        val rakipGol = if (m.icSaha) depGol else evGol
        islem("Tahminin kaydedildi. Bol şans!") {
            OrdusporDepo.tahminKaydet(m.id, ordusporGol, rakipGol)
            tahminDuzenlendi = false
        }
    }

    private fun tribuneYaz() {
        val metin = binding.tribunKutusu.text.toString().trim()
        if (metin.isEmpty()) return
        binding.tribunGonder.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching { OrdusporDepo.tribuneYaz(metin) }
                .onSuccess { _binding?.tribunKutusu?.text?.clear() }
                .onFailure { uyar(it.localizedMessage) }
            _binding?.tribunGonder?.isEnabled = true
        }
    }

    private fun silmeyiSor(m: TribunMesaji) {
        AlertDialog.Builder(requireContext())
            .setMessage("Mesajın tribünden kaldırılsın mı?")
            .setPositiveButton("Sil") { _, _ -> islem { OrdusporDepo.tribunSil(m.id) } }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    private fun islem(basariMesaji: String? = null, blok: suspend () -> Unit) {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching { blok() }
                .onSuccess { basariMesaji?.let(::uyar) }
                .onFailure { uyar(it.localizedMessage) }
        }
    }

    private fun sonucRozeti(sonuc: Sonuc, boyutDp: Int) = TextView(requireContext()).apply {
        val px = (boyutDp * resources.displayMetrics.density).toInt()
        layoutParams = LinearLayout.LayoutParams(px, px).apply { marginEnd = px / 5 }
        text = sonuc.kisa
        gravity = android.view.Gravity.CENTER
        setTextColor(ContextCompat.getColor(context, android.R.color.white))
        setTypeface(typeface, android.graphics.Typeface.BOLD)
        setBackgroundResource(R.drawable.arka_plan_rozet_daire)
        backgroundTintList = ColorStateList.valueOf(renk(sonuc))
    }

    private fun renk(s: Sonuc) = ContextCompat.getColor(requireContext(), when (s) {
        Sonuc.GALIBIYET -> R.color.ordu_yesil
        Sonuc.BERABERLIK -> R.color.ordu_yildiz
        Sonuc.MAGLUBIYET -> R.color.ordu_kalp
    })

    private fun hucre(sayi: Int, etiket: String) = "$sayi\n$etiket"

    override fun enBasaKaydir() {
        _binding?.kaydirma?.smoothScrollTo(0, 0)
    }

    private fun uyar(mesaj: String?) {
        context?.let { Toast.makeText(it, mesaj ?: "Bir hata oluştu", Toast.LENGTH_SHORT).show() }
    }

    override fun onDestroyView() {
        macDinleyici?.remove()
        tahminDinleyici?.remove()
        tribunDinleyici?.remove()
        siradaki = null
        super.onDestroyView()
        _binding = null
    }

    companion object {
        /** Firestore'da Orduspor/kulup belgesi yoksa gosterilen tarihce. */
        const val VARSAYILAN_TARIHCE =
            "Orduspor 1967 yılında kuruldu ve kısa sürede Ordu'nun en büyük tutkularından biri oldu. " +
            "1970'ler ve 1980'lerde Türkiye'nin en üst liginde mücadele ederek altın yıllarını yaşayan kulüp, " +
            "2011–2013 yılları arasında yeniden Süper Lig'de boy gösterdi.\n\n" +
            "Ekonomik zorluklarla geçen yılların ardından alt liglere düşen Orduspor, bugün taraftarının " +
            "desteğiyle yeniden yükselme mücadelesi veriyor. Takım uzun yıllar 19 Eylül Stadyumu'nda oynadı; " +
            "2021'de açılan Yeni Ordu Stadyumu artık Ordu futbolunun yeni evi."
    }
}
