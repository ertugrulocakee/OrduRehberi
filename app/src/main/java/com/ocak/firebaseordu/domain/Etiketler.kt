package com.ocak.firebaseordu.domain

import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.ui.ortak.ListeAramasi
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.style.ClickableSpan
import android.view.View
import java.util.Locale
import kotlin.math.pow

/**
 * #etiket islemleri: metinden etiket cikarma, tiklanabilir etiketli metin,
 * gundemdeki etiketler ve Kesfet aramasi.
 */
object Etiketler {

    private val turkce = Locale("tr", "TR")

    /** "#Fındık", "#boztepe2024" gibi; harf/rakam/alt cizgi, Turkce harfler dahil. */
    private val desen = Regex("""#([\p{L}\p{N}_]{2,40})""")

    /** Metindeki etiketler, kucuk harfli ve tekrarsiz ("#Fındık #fındık" -> ["fındık"]). */
    fun bul(metin: String?): List<String> =
        desen.findAll(metin.orEmpty()).map { it.groupValues[1].lowercase(turkce) }.distinct().toList()

    /** Arama ve eslestirme icin: buyuk/kucuk ve Turkce karakter duyarsiz ("Fındık" == "findik"). */
    fun anahtar(etiket: String) = ListeAramasi.normallestir(etiket.removePrefix("#"))

    fun gonderiEtiketleri(g: AkisGonderisi) = bul(g.yorum)

    /** Etiketleri tiklanabilir hale getirir; tiklaninca [tikla] etiketle (# olmadan) cagrilir. */
    fun tiklanabilir(metin: String, renk: Int, tikla: (String) -> Unit): CharSequence {
        val eslesmeler = desen.findAll(metin).toList()
        if (eslesmeler.isEmpty()) return metin
        val s = SpannableString(metin)
        eslesmeler.forEach { m ->
            val etiket = m.groupValues[1].lowercase(turkce)
            s.setSpan(object : ClickableSpan() {
                override fun onClick(widget: View) = tikla(etiket)
                override fun updateDrawState(ds: TextPaint) {
                    ds.color = renk
                    ds.isUnderlineText = false
                    ds.isFakeBoldText = true
                }
            }, m.range.first, m.range.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return s
    }

    /** En cok kullanilan etiketler (kullanim sayisina, esitlikte alfabetik). */
    fun gundem(gonderiler: List<AkisGonderisi>, adet: Int = 12): List<Pair<String, Int>> =
        gonderiler.flatMap { gonderiEtiketleri(it) }
            .groupingBy { it }.eachCount()
            .entries.sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { anahtar(it.key) })
            .take(adet).map { it.key to it.value }

    /**
     * Kesfet aramasi. "#findik" yalnizca o etikete sahip gonderileri, duz metin ise
     * aciklama, mekan, deneyim turu, kullanici adi ve etiketlerde arar.
     */
    fun ara(gonderiler: List<AkisGonderisi>, sorgu: String): List<AkisGonderisi> {
        val q = sorgu.trim()
        if (q.isEmpty()) return gonderiler
        if (q.startsWith("#")) {
            val k = anahtar(q)
            return gonderiler.filter { g -> gonderiEtiketleri(g).any { anahtar(it) == k } }
        }
        val k = ListeAramasi.normallestir(q)
        return gonderiler.filter { g ->
            listOf(g.yorum, g.mekanAdi, g.deneyimTuru, g.kullaniciAdi).any { ListeAramasi.normallestir(it).contains(k) }
        }
    }

    /** Kesfet izgarasinin "populer" sirasi: etkilesim, zamanla azalarak (Hacker News tarzi). */
    fun populerlikSkoru(g: AkisGonderisi, simdiMs: Long): Double {
        val saat = ((simdiMs - g.tarihMs) / 3_600_000.0).coerceAtLeast(0.0)
        val etkilesim = g.begenenler.size + 2.0 * g.yorumSayisi + 1
        return etkilesim / (saat + 2).pow(1.2)
    }

    fun populerSirala(gonderiler: List<AkisGonderisi>, simdiMs: Long = System.currentTimeMillis()) =
        gonderiler.sortedByDescending { populerlikSkoru(it, simdiMs) }
}
