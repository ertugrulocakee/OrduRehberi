package com.ocak.firebaseordu.domain

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.domain.model.Mac
import com.ocak.firebaseordu.domain.model.SezonOzeti
import com.ocak.firebaseordu.domain.model.Sonuc
import com.ocak.firebaseordu.domain.model.Tahmin
import com.ocak.firebaseordu.domain.model.TahminDagilimi
import com.ocak.firebaseordu.domain.model.TahminKrali

/** Orduspor bolumunun Android'den bagimsiz hesaplamalari. */
object OrdusporMantigi {

    fun sonuc(m: Mac): Sonuc? {
        val o = m.ordusporGol ?: return null
        val r = m.rakipGol ?: return null
        return when {
            o > r -> Sonuc.GALIBIYET
            o == r -> Sonuc.BERABERLIK
            else -> Sonuc.MAGLUBIYET
        }
    }

    fun sonuc(t: Tahmin): Sonuc = when {
        t.ordusporGol > t.rakipGol -> Sonuc.GALIBIYET
        t.ordusporGol == t.rakipGol -> Sonuc.BERABERLIK
        else -> Sonuc.MAGLUBIYET
    }

    /** Henuz skoru girilmemis, tarihi en yakin mac (baslamis ama sonuclanmamis mac da dahil). */
    fun siradakiMac(maclar: List<Mac>, simdiMs: Long): Mac? =
        maclar.filter { !it.oynandi && it.tarihMs > simdiMs - 3 * 3_600_000L }.minByOrNull { it.tarihMs }

    fun oynananlar(maclar: List<Mac>) = maclar.filter { it.oynandi }.sortedByDescending { it.tarihMs }

    /** En yeniden eskiye son [adet] macin sonuc harfleri: "G G B M G". */
    fun form(maclar: List<Mac>, adet: Int = 5): List<Sonuc> =
        oynananlar(maclar).take(adet).mapNotNull { sonuc(it) }

    fun sezonOzeti(maclar: List<Mac>, lig: String? = null): SezonOzeti {
        val liste = oynananlar(maclar).filter { lig == null || it.lig == lig }
        val sonuclar = liste.mapNotNull { sonuc(it) }
        return SezonOzeti(
            oynanan = liste.size,
            galibiyet = sonuclar.count { it == Sonuc.GALIBIYET },
            beraberlik = sonuclar.count { it == Sonuc.BERABERLIK },
            maglubiyet = sonuclar.count { it == Sonuc.MAGLUBIYET },
            atilan = liste.sumOf { it.ordusporGol ?: 0 },
            yenilen = liste.sumOf { it.rakipGol ?: 0 },
        )
    }

    fun tahminDagilimi(tahminler: List<Tahmin>): TahminDagilimi {
        val sonuclar = tahminler.map { sonuc(it) }
        val enCok = tahminler.groupingBy { "${it.ordusporGol}-${it.rakipGol}" }.eachCount()
            .entries.sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .firstOrNull()?.key
        return TahminDagilimi(
            toplam = tahminler.size,
            galibiyet = sonuclar.count { it == Sonuc.GALIBIYET },
            beraberlik = sonuclar.count { it == Sonuc.BERABERLIK },
            maglubiyet = sonuclar.count { it == Sonuc.MAGLUBIYET },
            enCokSkor = enCok,
        )
    }

    /** Tahminler macin baslama saatine kadar kabul edilir. */
    fun tahminAcik(m: Mac, simdiMs: Long) = !m.oynandi && simdiMs < m.tarihMs

    /** "3 gün 4 saat", "2 saat 15 dk", "12 dk", "Maç başladı" */
    fun geriSayim(simdiMs: Long, macMs: Long): String {
        val dakika = (macMs - simdiMs) / 60_000
        if (dakika <= 0) return metin(MR.string.mac_basladi)
        val gun = dakika / (60 * 24)
        val saat = (dakika / 60) % 24
        val dk = dakika % 60
        return when {
            gun > 0 -> if (saat > 0) metin(MR.string.gun_saat, gun, saat) else metin(MR.string.gun_2, gun)
            saat > 0 -> if (dk > 0) metin(MR.string.saat_dk, saat, dk) else metin(MR.string.saat, saat)
            else -> metin(MR.string.dk, dk)
        }
    }

    /** Tahmin isabet puani: tam skor 3, dogru sonuc 1, aksi 0. */
    fun tahminPuani(t: Tahmin, m: Mac): Int {
        val gercek = sonuc(m) ?: return 0
        return when {
            t.ordusporGol == m.ordusporGol && t.rakipGol == m.rakipGol -> 3
            sonuc(t) == gercek -> 1
            else -> 0
        }
    }

    /**
     * Oynanmis maclardaki tahminlerden "Tahmin Krali" siralamasi: tam skor 3, dogru sonuc 1 puan.
     * [tahminler]: (macId, tahmin, tahmin edenin adi)
     */
    fun tahminKrallari(oynananMaclar: List<Mac>, tahminler: List<Triple<String, Tahmin, String>>, adet: Int = 5): List<TahminKrali> {
        val maclar = oynananMaclar.associateBy { it.id }
        val toplam = HashMap<String, TahminKrali>()
        for ((macId, t, ad) in tahminler) {
            val mac = maclar[macId] ?: continue
            val puan = tahminPuani(t, mac)
            val eski = toplam[t.uid] ?: TahminKrali(t.uid, ad.ifBlank { metin(MR.string.taraftar) }, 0, 0)
            toplam[t.uid] = eski.copy(puan = eski.puan + puan, tamSkor = eski.tamSkor + if (puan == 3) 1 else 0)
        }
        return toplam.values.filter { it.puan > 0 }
            .sortedWith(compareByDescending<TahminKrali> { it.puan }.thenByDescending { it.tamSkor }.thenBy { it.ad })
            .take(adet)
    }
}
