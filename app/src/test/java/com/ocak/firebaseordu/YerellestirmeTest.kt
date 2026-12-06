package com.ocak.firebaseordu

import com.ocak.firebaseordu.ui.kesfet.KesfetDurumu
import com.ocak.ordu.core.ui.R as MR
import com.ocak.ordu.core.ui.metin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Turkce (varsayilan) ve Ingilizce metinler: dil secimi, bicimleme ve her anahtarin iki dilde de bulunmasi. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class YerellestirmeTest {

    @Test
    fun varsayilanDilTurkce() {
        assertEquals("Akış", metin(MR.string.akis))
        assertEquals("Tüm Mekanlar · 0 yer, 0 yorum", KesfetDurumu().baslik)
    }

    @Test
    @Config(qualifiers = "en")
    fun ingilizceSecilinceIngilizceGelir() {
        assertEquals("Feed", metin(MR.string.akis))
        assertEquals("All Places · 0 places, 0 reviews", KesfetDurumu().baslik)
        assertEquals("No results for \"fındık\"", metin(MR.string.icin_sonuc_bulunamadi, "fındık"))
        assertEquals("Orduspor wins 40% · Draw 25% · ", metin(MR.string.orduspor_kazanir_berabere, 40, 25))
    }

    @Test
    fun herTurkceMetninIngilizcesiVar() {
        val kok = File("..").canonicalFile
        val dosyalar = listOf(
            "core/ui/src/main/res" to "metinler.xml",
            "core/data/src/main/res" to "metinler_veri.xml",
        )
        for ((klasor, ad) in dosyalar) {
            val tr = anahtarlar(File(kok, "$klasor/values/$ad"))
            val en = anahtarlar(File(kok, "$klasor/values-en/$ad"))
            assertEquals("$ad: Ingilizcesi eksik anahtarlar", emptySet<String>(), tr.keys - en.keys)
            assertEquals("$ad: Turkcesi olmayan anahtarlar", emptySet<String>(), en.keys - tr.keys)
            for ((anahtar, metin) in tr) {
                assertEquals("$ad/$anahtar: argumanlar farkli", argumanlar(metin), argumanlar(en.getValue(anahtar)))
            }
            assertTrue(tr.isNotEmpty())
        }
    }

    private fun anahtarlar(dosya: File): Map<String, String> =
        Regex("""<string name="([^"]+)"[^>]*>(.*?)</string>""").findAll(dosya.readText())
            .associate { it.groupValues[1] to it.groupValues[2] }

    private fun argumanlar(metin: String) = Regex("""%(\d)\$""").findAll(metin).map { it.groupValues[1] }.toSet()
}
