package com.ocak.firebaseordu.domain

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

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
            dakika < 1 -> metin(MR.string.az_once)
            dakika < 60 -> metin(MR.string.dk_once, dakika)
            saat < 24 -> metin(MR.string.sa_once, saat)
            gun < 7 -> metin(MR.string.gun_once, gun)
            gun < 30 -> metin(MR.string.hafta_once, gun / 7)
            gun < 365 -> metin(MR.string.ay_once, gun / 30)
            else -> metin(MR.string.yil_once, gun / 365)
        }
    }

    fun sayiKisalt(sayi: Long): String = when {
        sayi < 1_000 -> sayi.toString()
        sayi < 1_000_000 -> String.format(java.util.Locale("tr", "TR"), "%.1fB", sayi / 1_000.0).replace(",0B", "B")
        else -> String.format(java.util.Locale("tr", "TR"), "%.1fM", sayi / 1_000_000.0).replace(",0M", "M")
    }

    /** Kullanicinin katkilarina gore kazandigi Ordu rozetleri. */
    fun rozetler(i: ProfilIstatistikleri): List<Rozet> = listOf(
        Rozet(metin(MR.string.ilk_adim), metin(MR.string.ilk_ordu_deneyimini_paylas), i.paylasimSayisi >= 1),
        Rozet(metin(MR.string.ordu_gezgini), metin(MR.string.m_5_deneyim_paylas), i.paylasimSayisi >= 5),
        Rozet(metin(MR.string.kasif), metin(MR.string.m_3_farkli_turde_deneyim_paylas), i.farkliDeneyimTuru >= 3),
        Rozet(metin(MR.string.sevilen_kalem), metin(MR.string.paylasimlarin_toplam_10_begeni_alsin), i.alinanBegeni >= 10),
        Rozet(metin(MR.string.findik_yildizi), metin(MR.string.paylasimlarin_toplam_50_begeni_alsin), i.alinanBegeni >= 50),
        Rozet(metin(MR.string.hemsehri), metin(MR.string.m_10_takipciye_ulas), i.takipciSayisi >= 10),
        Rozet(metin(MR.string.ordu_elcisi), metin(MR.string.m_20_deneyim_paylas), i.paylasimSayisi >= 20),
        Rozet(metin(MR.string.elestirmen), metin(MR.string.ilk_degerlendirmeni_yaz), i.degerlendirmeSayisi >= 1),
        Rozet(metin(MR.string.usta_elestirmen), metin(MR.string.m_10_farkli_icerigi_degerlendir), i.degerlendirmeSayisi >= 10),
        Rozet(metin(MR.string.faydali_kalem), metin(MR.string.yorumlarin_toplam_10_faydali_oyu), i.alinanFaydali >= 10),
    )

    /** Paylasim sayisina gore gezgin unvani. */
    fun gezginUnvani(paylasimSayisi: Int): String = when {
        paylasimSayisi >= 20 -> metin(MR.string.ordu_elcisi)
        paylasimSayisi >= 10 -> metin(MR.string.usta_gezgin)
        paylasimSayisi >= 5 -> metin(MR.string.ordu_gezgini)
        paylasimSayisi >= 1 -> metin(MR.string.gezgin)
        else -> metin(MR.string.yeni_gezgin)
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
