package com.ocak.firebaseordu.ui.orduspor

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.FragmentOrdusporBinding
import com.ocak.firebaseordu.databinding.ItemMacSonucuBinding
import com.ocak.firebaseordu.domain.OrdusporMantigi
import com.ocak.firebaseordu.domain.model.Mac
import com.ocak.firebaseordu.domain.model.Sonuc
import com.ocak.firebaseordu.domain.model.TribunMesaji
import com.ocak.firebaseordu.ui.anasayfa.EnBasaKaydirilabilir
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.core.ui.kisaMesaj
import com.ocak.ordu.core.ui.toplaGorunum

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
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Orduspor taraftar merkezi: siradaki mac ve geri sayim, skor tahmini ve topluluk dagilimi,
 * form, sezon ozeti, son sonuclar, tahmin krallari, kulup tarihcesi ve Taraftar Tribunu.
 */
@AndroidEntryPoint
class OrdusporFragment : Fragment(), EnBasaKaydirilabilir {

    private var _binding: FragmentOrdusporBinding? = null
    private val binding get() = _binding!!

    private val vm: OrdusporViewModel by viewModels()
    private var siradaki: Mac? = null

    private val turkce = Locale("tr", "TR")
    private val tribunAdapter = TribunAdapter(
        benimUid = { vm.benimUid },
        begen = { m, begen -> vm.tribunBegen(m, begen) },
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

        binding.evArttir.setOnClickListener { vm.sayacDegistir(ev = 1) }
        binding.evAzalt.setOnClickListener { vm.sayacDegistir(ev = -1) }
        binding.depArttir.setOnClickListener { vm.sayacDegistir(dep = 1) }
        binding.depAzalt.setOnClickListener { vm.sayacDegistir(dep = -1) }
        binding.tahminKaydet.setOnClickListener { vm.tahminiKaydet() }
        binding.tribunGonder.setOnClickListener { vm.tribuneYaz(binding.tribunKutusu.text.toString()) }

        binding.tarihce.text = VARSAYILAN_TARIHCE
        binding.tarihceDevam.setOnClickListener {
            val acik = binding.tarihce.maxLines == Int.MAX_VALUE
            binding.tarihce.maxLines = if (acik) 4 else Int.MAX_VALUE
            binding.tarihceDevam.text = if (acik) metin(MR.string.devamini_oku) else metin(MR.string.daralt)
        }
        toplaGorunum(vm.tarihce) { t -> t?.let { binding.tarihce.text = it } }
        toplaGorunum(vm.maclar) { maclariGoster(it) }
        toplaGorunum(vm.tahmin) { tahminiGoster(it) }
        toplaGorunum(vm.krallar) { krallariGoster(it) }
        toplaGorunum(vm.tribun) { mesajlar ->
            tribunAdapter.submitList(mesajlar.orEmpty())
            binding.tribunBos.isVisible = mesajlar != null && mesajlar.isEmpty()
        }
        toplaGorunum(vm.tribunGonderiliyor) { binding.tribunGonder.isEnabled = !it }
        var sonTemizleme = vm.tribunTemizle.value
        toplaGorunum(vm.tribunTemizle) { if (it != sonTemizleme) { sonTemizleme = it; binding.tribunKutusu.text?.clear() } }
        toplaGorunum(vm.olaylar) { if (it is EkranOlayi.Mesaj) kisaMesaj(it.metin) }

        // Geri sayim her dakika tazelenir.
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    geriSayimiGuncelle()
                    delay(60_000)
                }
            }
        }
    }

    private fun maclariGoster(maclar: List<Mac>) {
        val b = _binding ?: return
        val simdi = System.currentTimeMillis()

        // Form seridi
        val form = OrdusporMantigi.form(maclar)
        b.formSeridi.removeAllViews()
        b.formBasligi.isVisible = form.isNotEmpty()
        form.forEach { b.formSeridi.addView(sonucRozeti(it, 30)) }

        // Siradaki mac

        // Sezon ozeti: en son oynanan macin liginden
        val sonLig = OrdusporMantigi.oynananlar(maclar).firstOrNull()?.lig?.takeIf { it.isNotBlank() }
        val ozet = OrdusporMantigi.sezonOzeti(maclar, sonLig)
        b.sezonBasligi.text = if (sonLig != null) metin(MR.string.sezon_ozeti_2, sonLig) else metin(MR.string.sezon_ozeti)
        b.sO.text = hucre(ozet.oynanan, metin(MR.string.mac))
        b.sG.text = hucre(ozet.galibiyet, "G")
        b.sB.text = hucre(ozet.beraberlik, "B")
        b.sM.text = hucre(ozet.maglubiyet, "M")
        b.sAv.text = metin(MR.string.nav, if (ozet.averaj > 0) "+" else "", ozet.averaj, ozet.atilan, ozet.yenilen)
        b.sP.text = hucre(ozet.puan, metin(MR.string.puan))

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

    }

    private fun krallariGoster(krallar: List<com.ocak.firebaseordu.domain.model.TahminKrali>) {
            val bb = _binding ?: return
            bb.krallarKarti.isVisible = krallar.isNotEmpty()
            bb.krallar.removeAllViews()
            krallar.forEachIndexed { i, k ->
                bb.krallar.addView(TextView(requireContext()).apply {
                    val madalya = when (i) { 0 -> "🥇"; 1 -> "🥈"; 2 -> "🥉"; else -> "${i + 1}." }
                    text = metin(MR.string.puan_2, madalya, k.ad, k.puan) + if (k.tamSkor > 0) metin(MR.string.tam_skor, k.tamSkor) else ""
                    textSize = 15f
                    setPadding(0, 10, 0, 10)
                    setOnClickListener { Gezinme.profiliAc(context, k.uid) }
                })
            }
    }

    private fun tahminiGoster(p: TahminPaneli) {
        val b = _binding ?: return
        siradaki = p.mac
        b.macYok.isVisible = p.mac == null
        b.macAlani.isVisible = p.mac != null
        p.mac?.let { m ->
            val tarih = SimpleDateFormat("d MMMM EEEE, HH:mm", turkce).format(Date(m.tarihMs))
            b.macBilgisi.text = listOf(m.lig, tarih, m.stat).filter { it.isNotBlank() }.joinToString(" · ")
            b.evSahibi.text = m.evSahibi
            b.deplasman.text = m.deplasman
        }
        b.evGol.text = p.evGol.toString()
        b.depGol.text = p.depGol.toString()
        b.benimTahminim.text = p.benimMetni
        geriSayimiGuncelle(p.kaydediliyor)

        val d = p.dagilim
        b.dagilimBasligi.text = if (d.toplam == 0) metin(MR.string.ilk_tahmini_sen_yap) else metin(MR.string.taraftarlar_ne_diyor_tahmin, d.toplam)
        b.dagilimCubugu.isVisible = d.toplam > 0
        agirlik(b.cubukG, d.galibiyet); agirlik(b.cubukB, d.beraberlik); agirlik(b.cubukM, d.maglubiyet)
        b.dagilimMetni.isVisible = d.toplam > 0
        b.dagilimMetni.text = metin(MR.string.orduspor_kazanir_berabere, d.yuzde(d.galibiyet), d.yuzde(d.beraberlik)) +
                metin(MR.string.rakip_kazanir, d.yuzde(d.maglubiyet)) +
                (d.enCokSkor?.let { metin(MR.string.nen_cok_tahmin_edilen_skor, it) } ?: "")
    }

    private fun agirlik(v: View, adet: Int) {
        v.layoutParams = (v.layoutParams as LinearLayout.LayoutParams).apply { weight = adet.toFloat() }
    }

    private fun geriSayimiGuncelle(kaydediliyor: Boolean = vm.tahmin.value.kaydediliyor) {
        val b = _binding ?: return
        val m = siradaki ?: return
        val simdi = System.currentTimeMillis()
        b.geriSayim.text = OrdusporMantigi.geriSayim(simdi, m.tarihMs).let { if (it == "Maç başladı") "⚽ $it" else metin(MR.string.kaldi, it) }
        val acik = OrdusporMantigi.tahminAcik(m, simdi)
        listOf(b.evAzalt, b.evArttir, b.depAzalt, b.depArttir).forEach { it.isEnabled = acik }
        b.tahminKaydet.isEnabled = acik && !kaydediliyor
        b.tahminKaydet.text = if (acik) metin(MR.string.tahminimi_kaydet) else metin(MR.string.tahminler_kapandi)
    }

    private fun silmeyiSor(m: TribunMesaji) {
        AlertDialog.Builder(requireContext())
            .setMessage(metin(MR.string.mesajin_tribunden_kaldirilsin_mi))
            .setPositiveButton(metin(MR.string.sil_2)) { _, _ -> vm.tribunSil(m) }
            .setNegativeButton(metin(MR.string.vazgec), null)
            .show()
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

    override fun onDestroyView() {
        siradaki = null
        super.onDestroyView()
        _binding = null
    }

    companion object {
        /** Firestore'da Orduspor/kulup belgesi yoksa gosterilen tarihce. */
        val VARSAYILAN_TARIHCE: String get() =
            metin(MR.string.orduspor_1967_yilinda_kuruldu_ve) +
            metin(MR.string.m_1970_ler_ve_1980_lerde_turkiye_nin) +
            metin(MR.string.m_20112013_yillari_arasinda_yeniden) +
            metin(MR.string.ekonomik_zorluklarla_gecen_yillarin) +
            metin(MR.string.destegiyle_yeniden_yukselme) +
            metin(MR.string.m_2021_de_acilan_yeni_ordu_stadyumu)
    }
}
