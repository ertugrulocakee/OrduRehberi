package com.ocak.adminapp.ornek

import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.net.HttpURLConnection
import java.net.Socket
import java.net.URL

/**
 * Ornek verileri Firebase emulatorune (Firestore 8085, Auth 9099, Storage 9199) gercek kurallarla
 * yukler, ziyaretci uygulamasinin okuyacagi sekilde dogrular ve sonra kaldirir.
 * Emulator calismiyorsa atlanir. Yonetici: admin@ornek.com (kurallarda yonetici olarak tanimli).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OrnekVeriEmulatorTest {

    private fun acikMi(port: Int) = runCatching { Socket("127.0.0.1", port).close() }.isSuccess

    private fun emulatore(app: FirebaseApp) {
        runCatching { FirebaseFirestore.getInstance(app).useEmulator("127.0.0.1", 8085) }
        runCatching { FirebaseAuth.getInstance(app).useEmulator("127.0.0.1", 9099) }
        runCatching { FirebaseStorage.getInstance(app).useEmulator("127.0.0.1", 9199) }
    }

    /** Arka planda calisan isi, ana dongu bos birakilmadan bekler. */
    private fun <T> bekle(sure: Long = 240_000, blok: suspend () -> T): T {
        var sonuc: Result<T>? = null
        Thread { sonuc = runCatching { runBlocking { blok() } } }.start()
        val bitis = System.currentTimeMillis() + sure
        while (sonuc == null && System.currentTimeMillis() < bitis) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(20) }
        return (sonuc ?: error("zaman asimi")).getOrThrow()
    }
    private fun <T> Task<T>.sonuc(): T = bekle { this.await() }

    private fun yoneticiyiDogrula(eposta: String) {
        // Emulator REST: e-postayi dogrulanmis isaretle ve kurallarin bekledigi "yonetici" token ozelligini ver
        // (gercek projede bunu functions/index.js'teki yoneticiOl yapar).
        val bul = URL("http://127.0.0.1:9099/identitytoolkit.googleapis.com/v1/projects/demo-ordu/accounts:lookup")
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val c = (URL("http://127.0.0.1:9099/identitytoolkit.googleapis.com/v1/projects/demo-ordu/accounts:update").openConnection() as HttpURLConnection)
        c.requestMethod = "POST"; c.doOutput = true
        c.setRequestProperty("Authorization", "Bearer owner"); c.setRequestProperty("Content-Type", "application/json")
        c.outputStream.use { it.write("""{"localId":"$uid","emailVerified":true,"customAttributes":"{\"yonetici\":true}"}""".toByteArray()) }
        assertEquals(200, c.responseCode); bul.toString(); eposta.length
    }

    private fun sayi(yol: String): Int = FirebaseFirestore.getInstance().collection(yol).get().sonuc().size()
    private fun grup(ad: String): Int = FirebaseFirestore.getInstance().collectionGroup(ad).get().sonuc().size()

    @Test
    fun yukleDogrulaKaldir() {
        assumeTrue("Firebase emulatoru calismiyor", acikMi(8085) && acikMi(9099) && acikMi(9199))
        val c = ApplicationProvider.getApplicationContext<Context>()
        // Varsayilan uygulama gercek proje kimligiyle kurulur; kurallar ve veriler demo-ordu'da oldugu icin yeniden kur.
        val mevcut = FirebaseApp.getApps(c).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
        val app = if (mevcut?.options?.projectId == "demo-ordu") mevcut else {
            mevcut?.delete()
            FirebaseApp.initializeApp(c,
                FirebaseOptions.Builder().setApplicationId("1:1:android:1").setApiKey("test").setProjectId("demo-ordu")
                    .setStorageBucket("demo-ordu.appspot.com").build())
        }
        emulatore(app)
        OrnekVeri.yeniUygulama = ::emulatore
        OrnekVeri.dosyaDeposu = EmulatorDeposu
        val auth = FirebaseAuth.getInstance()
        val giris = runCatching { auth.signInWithEmailAndPassword("admin@ornek.com", "Yonetici1234").sonuc() }
        if (giris.isFailure) auth.createUserWithEmailAndPassword("admin@ornek.com", "Yonetici1234").sonuc()
        yoneticiyiDogrula("admin@ornek.com")
        auth.currentUser!!.getIdToken(true).sonuc()
        val adminUid = auth.currentUser!!.uid

        val adimlar = mutableListOf<String>()
        val veri = OrnekVeri(c) { adimlar += it }
        // Onceki yarim kalmis bir calismadan kalanlari temizle
        runCatching { bekle { veri.kaldir() } }

        val ozet = bekle { veri.yukle() }
        println("YUKLE: $ozet\n" + adimlar.joinToString("\n"))

        val db = FirebaseFirestore.getInstance()
        assertEquals(7, db.collection("Yemekler").whereGreaterThanOrEqualTo("yemekadi", "").get().sonuc().documents.count { it.id.startsWith("ornek_") })
        assertTrue(db.collection("Muzik").document("ornek_findik_havasi").get().sonuc().getString("muzikdosyasi")!!.contains("ezgi.wav"))
        assertEquals(10, db.collection("Post").get().sonuc().documents.count { it.id.startsWith("ornek_") })
        val p1 = db.collection("Post").document("ornek_p1").get().sonuc()
        assertEquals(5, (p1.get("begenenler") as List<*>).size)
        assertEquals(3, db.collection("Post").document("ornek_p1").collection("Yorumlar").get().sonuc().size())
        assertTrue(grup("Degerlendirmeler") >= 24)
        val pancarAyse = db.collection("Yemekler").document("ornek_pancar").collection("Degerlendirmeler").get().sonuc()
            .documents.first { it.getString("ad") == "Ayşe Karadeniz" }
        assertEquals(3, (pancarAyse.get("faydali") as List<*>).size)
        assertEquals(4, db.collection("GeziMekanlari").document("ornek_boztepe").collection("MekanYorumlari").get().sonuc().size())
        assertEquals(5, db.collection("Hikayeler").get().sonuc().documents.count { it.getString("resim").orEmpty().contains("avatar_") })
        assertEquals(4, db.collection("OrdusporMaclari").document("ornek_mac_gelecek").collection("Tahminler").get().sonuc().size())
        val admin = db.collection("Kullanicilar").document(adminUid).get().sonuc()
        assertEquals(6, (admin.get("takipciler") as List<*>).size)
        assertEquals(6, db.collection("Kullanicilar").document(adminUid).collection("Bildirimler").get().sonuc().size())

        // ORNEK_KALSIN=1 ortam degiskeni: ziyaretci uygulamasinin ekran testleri icin veriyi emulatorde birak
        if (System.getenv("ORNEK_KALSIN") != null) return
        adimlar.clear()
        val ozet2 = bekle { veri.kaldir() }
        println("KALDIR: $ozet2\n" + adimlar.joinToString("\n"))
        assertTrue(ozet2, !ozet2.contains("tamamlanamadı"))
        assertEquals(0, db.collection("Post").get().sonuc().documents.count { it.id.startsWith("ornek_") })
        assertEquals(0, db.collection("Hikayeler").get().sonuc().documents.count { it.getString("resim").orEmpty().contains("avatar_") })
        assertEquals(0, db.collectionGroup("Degerlendirmeler").get().sonuc().documents.count { it.reference.path.contains("ornek_") })
        assertEquals(0, db.collection("Kullanicilar").document(adminUid).collection("Bildirimler").get().sonuc().size())
        assertEquals(0, EmulatorDeposu.adet("images/ornek/"))
        assertTrue(EmulatorDeposu.yuklenen >= 57)
        // Ornek hesaplar silindi: tekrar giris yapilamaz
        assertTrue(runCatching { FirebaseAuth.getInstance(FirebaseApp.getInstance("ornek-gezginler"))
            .signInWithEmailAndPassword("ayse.ornek@example.com", "OrnekGezgin.2026").sonuc() }.isFailure)
    }
}

/** Storage emulatorune REST ile yukler (Robolectric'te SDK'nin yukleme oturumu acilamiyor). */
private object EmulatorDeposu : DosyaDeposu {
    private const val KOK = "http://127.0.0.1:9199/v0/b/demo-ordu.appspot.com/o"
    var yuklenen = 0
    private fun istek(url: String, yontem: String, govde: ByteArray? = null, tur: String? = null): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = yontem
        c.setRequestProperty("Authorization", "Bearer owner")
        if (govde != null) { c.doOutput = true; tur?.let { c.setRequestProperty("Content-Type", it) }; c.outputStream.use { it.write(govde) } }
        check(c.responseCode in 200..299) { "$yontem $url -> ${c.responseCode}" }
        return c.inputStream.bufferedReader().use { it.readText() }
    }
    private fun kodla(s: String) = java.net.URLEncoder.encode(s, "UTF-8")
    override suspend fun yukle(yol: String, bayt: ByteArray, tur: String): String {
        val cevap = org.json.JSONObject(istek("$KOK?name=${kodla(yol)}", "POST", bayt, tur))
        yuklenen++
        return "$KOK/${kodla(yol)}?alt=media&token=${cevap.getString("downloadTokens")}"
    }
    fun adlar(onek: String): List<String> {
        val j = org.json.JSONObject(istek("$KOK?prefix=${kodla(onek)}", "GET"))
        val a = j.optJSONArray("items") ?: return emptyList()
        return (0 until a.length()).map { a.getJSONObject(it).getString("name") }
    }
    fun adet(onek: String) = adlar(onek).size
    override suspend fun klasoruSil(yol: String) { adlar("$yol/").forEach { istek("$KOK/${kodla(it)}", "DELETE") } }
}
