package com.ocak.adminapp.ornek

import android.content.Context
import android.net.Uri
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date

/**
 * Uygulamanin her bolumunu tanitmak icin ornek verileri yukler ya da kaldirir.
 *
 * Kaynak: assets/ornek/veri.json ve yaninda uretilmis gorseller (test-verisi/ornek_veri_uret.py).
 *  - Katalog (yemek, turku, otel, gezi yeri...) yonetici hesabiyla yazilir, kimlikleri "ornek_" ile baslar.
 *  - Sosyal icerik (gonderi, yorum, begeni, takip, hikaye...) kurallara uygun olarak ornek gezgin
 *    hesaplari tarafindan kendi adlarina yazilir. Bu hesaplar yoneticinin oturumunu bozmamak icin
 *    ikinci bir FirebaseApp orneginde acilir.
 * Kaldirirken ornek hesaplar kendi verilerini ve hesaplarini siler, gerisini yonetici temizler.
 */
class OrnekVeri(private val context: Context, private val ilerleme: (String) -> Unit) {

    private val db = FirebaseFirestore.getInstance()
    private val yonetici get() = FirebaseAuth.getInstance().currentUser ?: throw IllegalStateException("Yönetici hesabıyla giriş yapın")
    private val veri = JSONObject(context.assets.open("ornek/veri.json").bufferedReader().use { it.readText() })
    private val katalog = veri.getJSONArray("katalog").nesneler()
    private val kisiler = veri.getJSONArray("kullanicilar").nesneler()
    private val gonderiler = veri.getJSONArray("gonderiler").nesneler()

    private data class Gezgin(val uid: String, val ad: String, val resim: String)

    private val ikinci: FirebaseApp by lazy {
        FirebaseApp.getApps(context).firstOrNull { it.name == "ornek-gezginler" }
            ?: FirebaseApp.initializeApp(context, FirebaseApp.getInstance().options, "ornek-gezginler").also { yeniUygulama?.invoke(it) }
    }
    private val gAuth get() = FirebaseAuth.getInstance(ikinci)
    private val gDb get() = FirebaseFirestore.getInstance(ikinci)

    // ================================================================== yukleme

    suspend fun yukle(): String {
        val admin = yonetici
        if (db.collection("Post").document(gonderiler.first().getString("id")).get().await().exists())
            throw IllegalStateException("Örnek veriler zaten yüklü. Yeniden yüklemek için önce \"Örnek verileri kaldır\"ı kullanın.")

        val adresler = gorselleriYukle()
        fun adres(dosya: String) = adresler[dosya] ?: ""

        // ---- katalog
        ilerleme("Rehber içerikleri yazılıyor…")
        val batch = db.batch()
        for (k in katalog) {
            val alanlar = HashMap<String, Any>()
            k.getJSONObject("alanlar").let { a -> a.keys().forEach { alanlar[it] = a.getString(it) } }
            k.getJSONObject("gorseller").let { g -> g.keys().forEach { alanlar[it] = adres(g.getString(it)) } }
            k.optJSONObject("ses")?.let { s -> s.keys().forEach { alanlar[it] = adres(s.getString(it)) } }
            batch.set(db.collection(k.getString("koleksiyon")).document(k.getString("id")), alanlar)
        }
        for (m in veri.getJSONArray("maclar").nesneler()) {
            val alanlar = hashMapOf<String, Any>(
                "rakip" to m.getString("rakip"),
                "tarih" to Timestamp(Date(System.currentTimeMillis() + m.getInt("gun") * GUN + 3 * SAAT)),
                "icSaha" to m.getBoolean("icSaha"),
                "lig" to m.getString("lig"),
                "stat" to m.getString("stat"),
            )
            if (m.has("ordusporGol")) { alanlar["ordusporGol"] = m.getLong("ordusporGol"); alanlar["rakipGol"] = m.getLong("rakipGol") }
            batch.set(db.collection("OrdusporMaclari").document(m.getString("id")), alanlar)
        }
        try {
            batch.commit().await()
        } catch (e: Exception) {
            throw IllegalStateException("Rehber içerikleri yazılamadı (${e.localizedMessage}). " +
                "Firestore kurallarında bu hesabın yönetici olarak tanımlı ve e-postasının doğrulanmış olduğundan emin olun.", e)
        }

        // ---- ornek gezgin hesaplari
        val gezginler = LinkedHashMap<String, Gezgin>()
        for (k in kisiler) {
            ilerleme("Örnek gezgin hesabı hazırlanıyor: ${k.getString("ad")}")
            val u = gezginOl(k)
            val resim = adres(k.getString("avatar"))
            u.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(k.getString("ad")).setPhotoUri(Uri.parse(resim)).build()).await()
            gDb.collection("Kullanicilar").document(u.uid).set(mapOf("ad" to k.getString("ad"), "resim" to resim), SetOptions.merge()).await()
            gezginler[k.getString("anahtar")] = Gezgin(u.uid, k.getString("ad"), resim)
        }
        fun uidler(a: JSONArray) = a.metinler().mapNotNull { gezginler[it]?.uid }
        val simdi = System.currentTimeMillis()
        val hikayeKimlikleri = mutableMapOf<String, MutableList<String>>()

        // ---- 1. tur: herkes kendi icerigini paylasir
        for ((anahtar, g) in gezginler) {
            ilerleme("${g.ad} paylaşım yapıyor…")
            gezginOl(kisiler.first { it.getString("anahtar") == anahtar })
            for (p in gonderiler.filter { it.getString("yazar") == anahtar }) {
                gDb.collection("Post").document(p.getString("id")).set(hashMapOf(
                    "uid" to g.uid, "kullaniciadi" to g.ad, "kullaniciresmi" to g.resim,
                    "gorselurl" to adres(p.getString("gorsel")), "yorum" to p.getString("yorum"), "puan" to p.getString("puan"),
                    "onaykutusu" to if (p.getBoolean("tekrar")) "Bu deneyimi tekrar yaşamak isterim." else "Bu deneyimi tekrar yaşamak istemem.",
                    "deneyimTuru" to p.getString("tur"), "mekanAdi" to p.getString("mekan"),
                    "tarih" to Timestamp(Date(simdi - (p.getDouble("gun") * GUN).toLong())),
                    "begenenler" to uidler(p.getJSONArray("begenenler")),
                    "yorumSayisi" to p.getJSONArray("yorumlar").length().toLong(),
                )).await()
            }
            for (d in veri.getJSONArray("degerlendirmeler").nesneler().filter { it.getString("yazar") == anahtar }) {
                gDb.collection(d.getString("koleksiyon")).document(d.getString("id")).collection("Degerlendirmeler").document(g.uid).set(hashMapOf(
                    "uid" to g.uid, "ad" to g.ad, "resim" to g.resim, "metin" to d.getString("metin"),
                    "puan" to d.getLong("puan"), "icerikAdi" to icerikAdi(d.getString("koleksiyon"), d.getString("id")),
                    "tarih" to FieldValue.serverTimestamp(),
                )).await()
            }
            veri.getJSONArray("mekanYorumlari").nesneler().filter { it.getString("yazar") == anahtar }.forEachIndexed { i, y ->
                val onek = y.getString("onek")
                gDb.collection(y.getString("koleksiyon")).document(y.getString("id")).collection(y.getString("alt")).add(hashMapOf(
                    "${onek}Yorumu" to y.getString("metin"), "${onek}Puan" to y.getDouble("puan").toString(),
                    "yorumuYapanKullanici" to g.ad, "kullaniciUid" to g.uid,
                    "tarih" to Timestamp(Date(simdi - (i + 1) * 2 * GUN - anahtar.length * SAAT)),
                )).await()
            }
            for (h in veri.getJSONArray("hikayeler").nesneler().filter { it.getString("yazar") == anahtar }) {
                val ref = gDb.collection("Hikayeler").add(hashMapOf(
                    "uid" to g.uid, "ad" to g.ad, "resim" to g.resim, "gorselUrl" to adres(h.getString("gorsel")),
                    "metin" to h.getString("metin"), "gorenler" to emptyList<String>(), "tarih" to FieldValue.serverTimestamp(),
                )).await()
                hikayeKimlikleri.getOrPut(anahtar) { mutableListOf() } += ref.id
            }
            veri.getJSONArray("tribun").nesneler().filter { it.getString("yazar") == anahtar }.forEachIndexed { i, t ->
                gDb.collection("OrdusporTribun").add(hashMapOf(
                    "uid" to g.uid, "ad" to g.ad, "resim" to g.resim, "metin" to t.getString("metin"),
                    "tarih" to Timestamp(Date(simdi - (i + 2) * SAAT * anahtar.length)), "begenenler" to uidler(t.getJSONArray("begenenler")),
                )).await()
            }
            for (t in veri.getJSONArray("tahminler").nesneler().filter { it.getString("yazar") == anahtar }) {
                gDb.collection("OrdusporMaclari").document(t.getString("mac")).collection("Tahminler").document(g.uid).set(hashMapOf(
                    "uid" to g.uid, "ad" to g.ad, "ordusporGol" to t.getLong("o"), "rakipGol" to t.getLong("r"), "tarih" to Timestamp.now(),
                )).await()
            }
            // takip: kendi "takip ettikleri" listesi + hedeflerin "takipcileri"; herkes yoneticiyi de takip eder
            val hedefler = veri.getJSONArray("takipler").diziler().filter { it.getString(0) == anahtar }
                .mapNotNull { gezginler[it.getString(1)]?.uid } + admin.uid
            val b = gDb.batch()
            b.set(gDb.collection("Kullanicilar").document(g.uid), mapOf("takipEdilenler" to FieldValue.arrayUnion(*hedefler.toTypedArray())), SetOptions.merge())
            hedefler.forEach { b.set(gDb.collection("Kullanicilar").document(it), mapOf("takipciler" to FieldValue.arrayUnion(g.uid)), SetOptions.merge()) }
            b.commit().await()
            gDb.collection("Kullanicilar").document(admin.uid).collection("Bildirimler").add(hashMapOf(
                "tur" to "takip", "kimden" to g.uid, "ad" to g.ad, "resim" to g.resim, "metin" to "", "hedef" to g.uid,
                "okundu" to false, "tarih" to FieldValue.serverTimestamp(),
            )).await()
        }

        // ---- 2. tur: yorumlar, "faydali" oylari, hikaye goruntulemeleri
        for ((anahtar, g) in gezginler) {
            ilerleme("${g.ad} yorum yapıyor ve beğeniyor…")
            gezginOl(kisiler.first { it.getString("anahtar") == anahtar })
            for (p in gonderiler) {
                p.getJSONArray("yorumlar").nesneler().forEachIndexed { i, y ->
                    if (y.getString("yazar") != anahtar) return@forEachIndexed
                    gDb.collection("Post").document(p.getString("id")).collection("Yorumlar").add(hashMapOf(
                        "uid" to g.uid, "kullaniciAdi" to g.ad, "kullaniciResmi" to g.resim, "metin" to y.getString("metin"),
                        "tarih" to Timestamp(Date(simdi - (p.getDouble("gun") * GUN).toLong() + (i + 1) * 40 * DAKIKA)),
                    )).await()
                }
            }
            for (d in veri.getJSONArray("degerlendirmeler").nesneler()) {
                if (anahtar !in d.getJSONArray("faydali").metinler()) continue
                val sahip = gezginler[d.getString("yazar")] ?: continue
                gDb.collection(d.getString("koleksiyon")).document(d.getString("id")).collection("Degerlendirmeler").document(sahip.uid)
                    .update("faydali", FieldValue.arrayUnion(g.uid)).await()
            }
            val takipEttikleri = veri.getJSONArray("takipler").diziler().filter { it.getString(0) == anahtar }.map { it.getString(1) }
            for (hedef in takipEttikleri) for (id in hikayeKimlikleri[hedef].orEmpty())
                gDb.collection("Hikayeler").document(id).update("gorenler", FieldValue.arrayUnion(g.uid)).await()
        }
        gAuth.signOut()

        return "${katalog.size} rehber kaydı, ${gezginler.size} örnek gezgin, ${gonderiler.size} gönderi, " +
            "${veri.getJSONArray("degerlendirmeler").length() + veri.getJSONArray("mekanYorumlari").length()} yorum ve " +
            "${veri.getJSONArray("hikayeler").length()} hikâye yüklendi."
    }

    /** Gorselleri ve ornek ezgiyi Storage'a (images/ornek/) yukler; dosya adi -> indirme adresi. */
    private suspend fun gorselleriYukle(): Map<String, String> {
        val dosyalar = (context.assets.list("ornek").orEmpty().filter { it != "veri.json" }).sorted()
        val sonuc = HashMap<String, String>()
        var biten = 0
        dosyalar.chunked(6).forEach { grup ->
            coroutineScope {
                grup.map { ad ->
                    async {
                        val bayt = context.assets.open("ornek/$ad").use { it.readBytes() }
                        val tur = if (ad.endsWith(".wav")) "audio/wav" else "image/jpeg"
                        ad to dosyaDeposu.yukle("images/ornek/$ad", bayt, tur)
                    }
                }.awaitAll().forEach { (ad, url) -> sonuc[ad] = url }
            }
            biten += grup.size
            ilerleme("Görseller yükleniyor… $biten/${dosyalar.size}")
        }
        return sonuc
    }

    private fun icerikAdi(koleksiyon: String, id: String): String =
        katalog.firstOrNull { it.getString("koleksiyon") == koleksiyon && it.getString("id") == id }
            ?.let { it.getJSONObject("alanlar").getString(it.getString("adAlani")) }.orEmpty()

    /** Ornek gezginin hesabina ikinci uygulamada girer; hesap yoksa olusturur. */
    private suspend fun gezginOl(k: JSONObject): FirebaseUser {
        val eposta = k.getString("eposta")
        val sifre = veri.getString("sifre")
        if (gAuth.currentUser?.email == eposta) return gAuth.currentUser!!
        gAuth.signOut()
        return try {
            gAuth.createUserWithEmailAndPassword(eposta, sifre).await().user!!
        } catch (e: FirebaseAuthUserCollisionException) {
            gAuth.signInWithEmailAndPassword(eposta, sifre).await().user!!
        }
    }

    // ================================================================== kaldirma

    suspend fun kaldir(): String {
        val admin = yonetici
        val silinen = intArrayOf(0)
        val uyarilar = mutableListOf<String>()
        suspend fun guvenli(ne: String, is_: suspend () -> Unit) {
            try { is_() } catch (e: Exception) { uyarilar += "$ne: ${e.localizedMessage}" }
        }

        // Ornek gezginlerin kimlikleri: once gonderilerinden, sonra hesaplarina girerek
        ilerleme("Örnek hesaplar bulunuyor…")
        val uidler = mutableSetOf<String>()
        for (p in gonderiler) db.collection("Post").document(p.getString("id")).get().await().getString("uid")?.let { uidler += it }
        val adlar = kisiler.map { it.getString("ad") }

        for (k in kisiler) {
            ilerleme("${k.getString("ad")} hesabı kapatılıyor…")
            val u = try {
                gAuth.signOut(); gAuth.signInWithEmailAndPassword(k.getString("eposta"), veri.getString("sifre")).await().user
            } catch (e: Exception) { null } ?: continue
            uidler += u.uid
            guvenli("Bildirimler") { gDb.collection("Kullanicilar").document(u.uid).collection("Bildirimler").get().await().documents.forEach { it.reference.delete().await() } }
            guvenli("Profil") { gDb.collection("Kullanicilar").document(u.uid).delete().await() }
            guvenli("Hesap") { u.delete().await(); silinen[0]++ }
        }
        gAuth.signOut()

        ilerleme("Gönderiler ve hikâyeler siliniyor…")
        for (p in gonderiler) {
            val ref = db.collection("Post").document(p.getString("id"))
            hepsiniSil(ref.collection("Yorumlar"))
            ref.delete().await()
        }
        if (uidler.isNotEmpty()) {
            for (c in listOf("Hikayeler", "OrdusporTribun"))
                db.collection(c).whereIn("uid", uidler.toList().take(30)).get().await().documents.forEach { it.reference.delete().await() }
        }

        ilerleme("Rehber içerikleri siliniyor…")
        for (k in katalog) {
            val ref = db.collection(k.getString("koleksiyon")).document(k.getString("id"))
            ESKI_YORUMLAR[k.getString("koleksiyon")]?.let { hepsiniSil(ref.collection(it)) }
            if (k.getString("koleksiyon") !in ESKI_YORUMLAR) hepsiniSil(ref.collection("Degerlendirmeler"))
            ref.delete().await()
        }
        guvenli("Şikâyetler") {
            db.collection("Sikayetler").get().await().documents
                .filter { it.getString("belgeId").orEmpty().startsWith("ornek_") }.forEach { it.reference.delete().await() }
        }
        for (m in veri.getJSONArray("maclar").nesneler()) {
            val ref = db.collection("OrdusporMaclari").document(m.getString("id"))
            guvenli("Tahminler") { hepsiniSil(ref.collection("Tahminler")) }
            ref.delete().await()
        }

        ilerleme("Takip ve bildirimler temizleniyor…")
        if (uidler.isNotEmpty()) {
            val dizi = uidler.toTypedArray()
            guvenli("Takipçiler") {
                db.collection("Kullanicilar").document(admin.uid).set(mapOf(
                    "takipciler" to FieldValue.arrayRemove(*dizi), "takipEdilenler" to FieldValue.arrayRemove(*dizi)), SetOptions.merge()).await()
            }
            guvenli("Bildirimler") {
                db.collection("Kullanicilar").document(admin.uid).collection("Bildirimler").get().await().documents
                    .filter { it.getString("kimden") in uidler || it.getString("ad") in adlar }.forEach { it.reference.delete().await() }
            }
        }

        ilerleme("Görseller siliniyor…")
        guvenli("Görseller") {
            dosyaDeposu.klasoruSil("images/ornek")
        }

        return buildString {
            append("Örnek veriler kaldırıldı (${silinen[0]} örnek hesap silindi).")
            if (uyarilar.isNotEmpty()) append("\n\nBazı adımlar tamamlanamadı:\n• ").append(uyarilar.distinct().joinToString("\n• "))
        }
    }

    private suspend fun hepsiniSil(c: CollectionReference) {
        c.get().await().documents.forEach { it.reference.delete().await() }
    }

    companion object {
        /** Gorsellerin yuklendigi yer; testler emulatore REST ile yukleyen bir depo verir. */
        @androidx.annotation.VisibleForTesting
        var dosyaDeposu: DosyaDeposu = FirebaseDosyaDeposu

        /** Testler ikinci uygulamayi emulatore baglamak icin kullanir. */
        @androidx.annotation.VisibleForTesting
        var yeniUygulama: ((FirebaseApp) -> Unit)? = null

        private const val DAKIKA = 60_000L
        private const val SAAT = 60 * DAKIKA
        private const val GUN = 24 * SAAT
        private val ESKI_YORUMLAR = mapOf(
            "Oteller" to "OtelYorumlari", "Restorantlar" to "RestorantYorumlari",
            "GeziMekanlari" to "MekanYorumlari", "Stations" to "IstasyonYorumlari",
        )

        private fun JSONArray.nesneler() = (0 until length()).map { getJSONObject(it) }
        private fun JSONArray.diziler() = (0 until length()).map { getJSONArray(it) }
        private fun JSONArray.metinler() = (0 until length()).map { getString(it) }
    }
}

interface DosyaDeposu {
    /** Dosyayi yukler, indirme adresini dondurur. */
    suspend fun yukle(yol: String, bayt: ByteArray, tur: String): String
    suspend fun klasoruSil(yol: String)
}

object FirebaseDosyaDeposu : DosyaDeposu {
    override suspend fun yukle(yol: String, bayt: ByteArray, tur: String): String {
        val ref = FirebaseStorage.getInstance().reference.child(yol)
        ref.putBytes(bayt, StorageMetadata.Builder().setContentType(tur).build()).await()
        return ref.downloadUrl.await().toString()
    }

    override suspend fun klasoruSil(yol: String) {
        FirebaseStorage.getInstance().reference.child(yol).listAll().await().items.forEach { it.delete().await() }
    }
}
