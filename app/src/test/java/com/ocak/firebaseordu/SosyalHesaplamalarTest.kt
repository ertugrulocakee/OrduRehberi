package com.ocak.firebaseordu

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.KesfetMantigi
import com.ocak.firebaseordu.domain.KulturIcerigi
import com.ocak.firebaseordu.domain.Siralama
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.domain.model.Mekan
import com.ocak.firebaseordu.domain.model.MekanKategorisi
import com.ocak.firebaseordu.domain.model.ProfilIstatistikleri

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SosyalHesaplamalarTest {

    private fun mekan(ad: String, vararg puan: Float, k: MekanKategorisi = MekanKategorisi.GEZI,
                      enlem: Double? = null, boylam: Double? = null) =
        Mekan(ad, ad, "", k, enlem, boylam, puan.size, puan.sum())

    private fun gonderi(tur: String, begeni: Int, puan: Float = 4f) = AkisGonderisi(
        "id", "u", "Ad", "", "", "", puan, false, tur, "", 0L, List(begeni) { "b$it" }, 0,
    )

    @Test
    fun puanMetindenCozulur() {
        assertEquals(4.5f, Hesaplamalar.puaniCoz("4.5"))
        assertEquals(3.5f, Hesaplamalar.puaniCoz("3,5"))
        assertEquals(4f, Hesaplamalar.puaniCoz("Deneyim puanım: 4.0"))
        assertNull(Hesaplamalar.puaniCoz(""))
        assertNull(Hesaplamalar.puaniCoz("yok"))
        assertNull(Hesaplamalar.puaniCoz("12"))
    }

    @Test
    fun azYorumluMekanCokYorumluyuGecemez() {
        val tekYorum = mekan("Tek", 5f)
        val populer = mekan("Popüler", *FloatArray(40) { 4.8f })
        assertTrue(populer.siralamaSkoru > tekYorum.siralamaSkoru)
        assertEquals(0f, mekan("Yorumsuz").siralamaSkoru)
    }

    @Test
    fun kesfetFiltrelerVeSiralar() {
        val liste = listOf(
            mekan("Boztepe", 5f, 5f, 4f),
            mekan("Yason Burnu", 4f),
            mekan("Çambaşı Yaylası", 3f, 3f, 3f, 3f),
            mekan("Kent Otel", 4.5f, k = MekanKategorisi.OTEL),
        )
        val enIyi = KesfetMantigi.uygula(liste, null, "", Siralama.EN_IYI, null).map { it.ad }
        assertEquals("Boztepe", enIyi.first())

        val enCok = KesfetMantigi.uygula(liste, null, "", Siralama.EN_COK_YORUM, null).map { it.ad }
        assertEquals("Çambaşı Yaylası", enCok.first())

        val oteller = KesfetMantigi.uygula(liste, MekanKategorisi.OTEL, "", Siralama.EN_IYI, null)
        assertEquals(listOf("Kent Otel"), oteller.map { it.ad })

        val arama = KesfetMantigi.uygula(liste, null, "cambasi", Siralama.EN_IYI, null)
        assertEquals(listOf("Çambaşı Yaylası"), arama.map { it.ad })

        val alfabe = KesfetMantigi.uygula(liste, null, "", Siralama.ALFABETIK, null).map { it.ad }
        assertEquals(listOf("Boztepe", "Çambaşı Yaylası", "Kent Otel", "Yason Burnu"), alfabe)
    }

    @Test
    fun yakinimdaSiralamasiMesafeyeGoredir() {
        val merkez = 40.98 to 37.88 // Ordu merkez civari
        val liste = listOf(
            mekan("Uzak", 5f, enlem = 41.13, boylam = 37.29),
            mekan("Konumsuz", 5f),
            mekan("Yakın", 3f, enlem = 40.98, boylam = 37.87),
        )
        val sonuc = KesfetMantigi.uygula(liste, null, "", Siralama.YAKINIMDA, merkez).map { it.ad }
        assertEquals(listOf("Yakın", "Uzak", "Konumsuz"), sonuc)
    }

    @Test
    fun enIyilerYorumsuzMekaniIcermez() {
        val liste = listOf(mekan("A", 4f), mekan("B"))
        assertEquals(listOf("A"), KesfetMantigi.enIyiler(liste, null).map { it.ad })
    }

    @Test
    fun mesafeHesabiMakuldur() {
        // Ordu - Giresun arasi kus ucusu yaklasik 40 km
        val km = Hesaplamalar.mesafeKm(40.9839, 37.8764, 40.9128, 38.3895)
        assertTrue(km in 40.0..48.0)
        assertEquals("850 m", Hesaplamalar.mesafeMetni(0.85))
        assertEquals("25 km", Hesaplamalar.mesafeMetni(25.2))
    }

    @Test
    fun zamanOnceTurkceGosterilir() {
        val simdi = 10_000_000_000L
        assertEquals("az önce", Hesaplamalar.zamanOnce(simdi, simdi - 20_000))
        assertEquals("5 dk önce", Hesaplamalar.zamanOnce(simdi, simdi - 5 * 60_000))
        assertEquals("3 sa önce", Hesaplamalar.zamanOnce(simdi, simdi - 3 * 3_600_000))
        assertEquals("2 gün önce", Hesaplamalar.zamanOnce(simdi, simdi - 2 * 86_400_000L))
        assertEquals("2 hafta önce", Hesaplamalar.zamanOnce(simdi, simdi - 14 * 86_400_000L))
        assertEquals("az önce", Hesaplamalar.zamanOnce(simdi, simdi + 60_000))
    }

    @Test
    fun sayilarKisaltilir() {
        assertEquals("999", Hesaplamalar.sayiKisalt(999))
        assertEquals("1,5B", Hesaplamalar.sayiKisalt(1_500))
        assertEquals("2B", Hesaplamalar.sayiKisalt(2_000))
    }

    @Test
    fun rozetlerVeUnvanKatkiyaGoreKazanilir() {
        val gonderiler = listOf(gonderi("Otel", 4), gonderi("Restorant", 3), gonderi("Gezi Kitabı", 5))
        val ist = Hesaplamalar.istatistikHesapla(gonderiler, takipciSayisi = 2, takipEdilenSayisi = 1)
        assertEquals(3, ist.paylasimSayisi)
        assertEquals(12, ist.alinanBegeni)
        assertEquals(3, ist.farkliDeneyimTuru)

        val kazanilan = Hesaplamalar.rozetler(ist).filter { it.kazanildi }.map { it.baslik }
        assertEquals(listOf("İlk Adım", "Kâşif", "Sevilen Kalem"), kazanilan)

        val bos = Hesaplamalar.rozetler(ProfilIstatistikleri(0, 0, 0, 0, 0, 0f))
        assertFalse(bos.any { it.kazanildi })
        assertEquals("Yeni Gezgin", Hesaplamalar.gezginUnvani(0))
        assertEquals("Ordu Gezgini", Hesaplamalar.gezginUnvani(7))
    }

    @Test
    fun deneyimTuruKategoriyleEslesir() {
        assertEquals(MekanKategorisi.OTEL, MekanKategorisi.deneyimTurundenBul("Otel"))
        assertEquals(MekanKategorisi.ISTASYON, MekanKategorisi.deneyimTurundenBul("İstasyon"))
        assertNull(MekanKategorisi.deneyimTurundenBul("Bilinmeyen"))
    }

    @Test
    fun gununBilgisiHerGunDegisir() {
        val bugun = Calendar.getInstance().apply { set(2026, Calendar.MARCH, 1) }
        val yarin = Calendar.getInstance().apply { set(2026, Calendar.MARCH, 2) }
        assertTrue(KulturIcerigi.gununBilgisi(bugun) != KulturIcerigi.gununBilgisi(yarin))
    }

    @Test fun degerlendirmeRozetleri() {
        val bos = com.ocak.firebaseordu.domain.model.ProfilIstatistikleri(0, 0, 0, 0, 0, 0f)
        val r = Hesaplamalar.rozetler(bos.copy(degerlendirmeSayisi = 10, alinanFaydali = 9)).associate { it.baslik to it.kazanildi }
        assertEquals(true, r["Eleştirmen"])
        assertEquals(true, r["Usta Eleştirmen"])
        assertEquals(false, r["Faydalı Kalem"])
    }

    @Test fun bildirimCumleleri() {
        fun b(tur: com.ocak.firebaseordu.domain.model.BildirimTuru, metin: String = "") =
            com.ocak.firebaseordu.domain.model.Bildirim("1", tur, "u", "Ali", "", metin, "h", 0, false).cumle
        assertEquals("Ali paylaşımını beğendi", b(com.ocak.firebaseordu.domain.model.BildirimTuru.BEGENI))
        assertEquals("Ali paylaşımına yorum yaptı: \"Harika\"", b(com.ocak.firebaseordu.domain.model.BildirimTuru.YORUM, "Harika"))
        assertEquals("Ali seni takip etmeye başladı", b(com.ocak.firebaseordu.domain.model.BildirimTuru.TAKIP))
        assertEquals("Ali yorumunu faydalı buldu (Pancar)", b(com.ocak.firebaseordu.domain.model.BildirimTuru.FAYDALI, "Pancar"))
    }
}
