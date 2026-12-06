package com.ocak.firebaseordu.domain

import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.domain.model.ProfilIstatistikleri
import com.ocak.firebaseordu.domain.model.Rozet

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Android'e bagimli olmayan, birim testlerle dogrulanan hesaplamalar. */
object Hesaplamalar {

    /** Siralamada az yorumlu mekanlarin one firlamasini onleyen varsayilan ortalama ve agirlik. */
    private const val ON_KABUL_ORTALAMA = 3.5f
    private const val ON_KABUL_AGIRLIK = 3

    fun ortalama(puanlar: List<Float>): Float = ortalama(puanlar.sum(), puanlar.size)

    fun ortalama(toplam: Float, sayi: Int): Float = if (sayi <= 0) 0f else toplam / sayi

    /**
     * Bayes ortalamasi: 1 yorumla 5 yildiz alan bir mekan, 40 yorumla 4,8 alan mekani gecemez.
     * Hic yorumu olmayan mekanlar en sona duser.
     */
    fun siralamaSkoru(puanlar: List<Float>): Float = siralamaSkoru(puanlar.sum(), puanlar.size)

    fun siralamaSkoru(toplam: Float, sayi: Int): Float {
        if (sayi <= 0) return 0f
        return (ON_KABUL_ORTALAMA * ON_KABUL_AGIRLIK + toplam) / (ON_KABUL_AGIRLIK + sayi)
    }

    /** "4.5", "4,5", "Deneyim puanım: 4.0" gibi metinlerden 0–5 arasi puan cikarir. */
    fun puaniCoz(metin: String?): Float? {
        if (metin.isNullOrBlank()) return null
        val sayi = Regex("""\d+(?:[.,]\d+)?""").find(metin)?.value?.replace(',', '.') ?: return null
        return sayi.toFloatOrNull()?.takeIf { it in 0f..5f }
    }

    fun puanMetni(puan: Float): String =
        if (puan <= 0f) "–" else String.format(java.util.Locale("tr", "TR"), "%.1f", puan)

    /** Iki koordinat arasindaki kus ucusu mesafe (km), Haversine formulu. */
    fun mesafeKm(enlem1: Double, boylam1: Double, enlem2: Double, boylam2: Double): Double {
        val r = 6371.0
        val dEnlem = Math.toRadians(enlem2 - enlem1)
        val dBoylam = Math.toRadians(boylam2 - boylam1)
        val a = sin(dEnlem / 2).pow(2) +
                cos(Math.toRadians(enlem1)) * cos(Math.toRadians(enlem2)) * sin(dBoylam / 2).pow(2)
        return 2 * r * asin(sqrt(a))
    }

    fun mesafeMetni(km: Double): String = when {
        km < 1 -> "${(km * 1000).roundToInt()} m"
        km < 10 -> String.format(java.util.Locale("tr", "TR"), "%.1f km", km)
        else -> "${km.roundToInt()} km"
    }

    /** "az önce", "5 dk önce", "3 sa önce", "2 gün önce", "4 hafta önce", "1 yıl önce" */
    fun zamanOnce(simdiMs: Long, tarihMs: Long): String {
        val saniye = ((simdiMs - tarihMs) / 1000).coerceAtLeast(0)
        val dakika = saniye / 60
        val saat = dakika / 60
        val gun = saat / 24
        return when {
            dakika < 1 -> "az önce"
            dakika < 60 -> "$dakika dk önce"
            saat < 24 -> "$saat sa önce"
            gun < 7 -> "$gun gün önce"
            gun < 30 -> "${gun / 7} hafta önce"
            gun < 365 -> "${gun / 30} ay önce"
            else -> "${gun / 365} yıl önce"
        }
    }

    fun sayiKisalt(sayi: Long): String = when {
        sayi < 1_000 -> sayi.toString()
        sayi < 1_000_000 -> String.format(java.util.Locale("tr", "TR"), "%.1fB", sayi / 1_000.0).replace(",0B", "B")
        else -> String.format(java.util.Locale("tr", "TR"), "%.1fM", sayi / 1_000_000.0).replace(",0M", "M")
    }

    /** Kullanicinin katkilarina gore kazandigi Ordu rozetleri. */
    fun rozetler(i: ProfilIstatistikleri): List<Rozet> = listOf(
        Rozet("İlk Adım", "İlk Ordu deneyimini paylaş", i.paylasimSayisi >= 1),
        Rozet("Ordu Gezgini", "5 deneyim paylaş", i.paylasimSayisi >= 5),
        Rozet("Kâşif", "3 farklı türde deneyim paylaş", i.farkliDeneyimTuru >= 3),
        Rozet("Sevilen Kalem", "Paylaşımların toplam 10 beğeni alsın", i.alinanBegeni >= 10),
        Rozet("Fındık Yıldızı", "Paylaşımların toplam 50 beğeni alsın", i.alinanBegeni >= 50),
        Rozet("Hemşehri", "10 takipçiye ulaş", i.takipciSayisi >= 10),
        Rozet("Ordu Elçisi", "20 deneyim paylaş", i.paylasimSayisi >= 20),
        Rozet("Eleştirmen", "İlk değerlendirmeni yaz", i.degerlendirmeSayisi >= 1),
        Rozet("Usta Eleştirmen", "10 farklı içeriği değerlendir", i.degerlendirmeSayisi >= 10),
        Rozet("Faydalı Kalem", "Yorumların toplam 10 faydalı oyu alsın", i.alinanFaydali >= 10),
    )

    /** Paylasim sayisina gore gezgin unvani. */
    fun gezginUnvani(paylasimSayisi: Int): String = when {
        paylasimSayisi >= 20 -> "Ordu Elçisi"
        paylasimSayisi >= 10 -> "Usta Gezgin"
        paylasimSayisi >= 5 -> "Ordu Gezgini"
        paylasimSayisi >= 1 -> "Gezgin"
        else -> "Yeni Gezgin"
    }

    fun istatistikHesapla(
        gonderiler: List<AkisGonderisi>,
        takipciSayisi: Int,
        takipEdilenSayisi: Int,
        degerlendirmeler: List<Degerlendirme> = emptyList(),
    ) = ProfilIstatistikleri(
        paylasimSayisi = gonderiler.size,
        alinanBegeni = gonderiler.sumOf { it.begenenler.size },
        takipciSayisi = takipciSayisi,
        takipEdilenSayisi = takipEdilenSayisi,
        farkliDeneyimTuru = gonderiler.map { it.deneyimTuru }.filter { it.isNotBlank() }.toSet().size,
        ortalamaVerilenPuan = ortalama(gonderiler.map { it.puan }.filter { it > 0f }),
        degerlendirmeSayisi = degerlendirmeler.size,
        alinanFaydali = degerlendirmeler.sumOf { it.faydaliSayisi },
    )
}
