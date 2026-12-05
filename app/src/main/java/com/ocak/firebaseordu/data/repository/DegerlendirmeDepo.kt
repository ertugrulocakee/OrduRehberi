package com.ocak.firebaseordu.data.repository

import com.ocak.firebaseordu.domain.Degerlendirme
import com.ocak.firebaseordu.domain.DegerlendirmeOzeti
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.firebaseordu.domain.model.BildirimTuru
import com.ocak.firebaseordu.ui.ortak.IcerikTuru
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

/**
 * Tum icerik turleri icin ortak yorum/puan deposu.
 *   {Koleksiyon}/{belgeId}/Degerlendirmeler/{uid}
 *     uid, ad, resim, metin, puan (1-5), tarih, icerikAdi, foto, faydali[]
 * Belge kimligi kullanicinin uid'sidir: herkes bir icerige tek degerlendirme yapar, yeniden yazarsa guncellenir.
 */
object DegerlendirmeDepo {

    const val ALT_KOLEKSIYON = "Degerlendirmeler"
    const val SIKAYETLER = "Sikayetler"

    private val db get() = FirebaseFirestore.getInstance()
    private val auth get() = FirebaseAuth.getInstance()

    /** Ekranlar icerigi adiyla acar; yorumlarin baglanacagi belge kimligini bulur. */
    suspend fun belgeIdBul(koleksiyon: String, adAlani: String, ad: String): String? =
        db.collection(koleksiyon).whereEqualTo(adAlani, ad).limit(1).get().await().documents.firstOrNull()?.id

    private fun yorumlar(koleksiyon: String, belgeId: String) =
        db.collection(koleksiyon).document(belgeId).collection(ALT_KOLEKSIYON)

    fun dinle(koleksiyon: String, belgeId: String, dinleyici: (List<Degerlendirme>) -> Unit, hata: (Exception) -> Unit): ListenerRegistration =
        yorumlar(koleksiyon, belgeId).orderBy("tarih", Query.Direction.DESCENDING).limit(300)
            .addSnapshotListener { snap, e ->
                if (e != null) hata(e) else dinleyici(snap?.documents.orEmpty().mapNotNull(::donustur))
            }

    fun donustur(d: DocumentSnapshot): Degerlendirme? {
        val puan = d.getLong("puan")?.toInt() ?: return null
        val icerik = d.reference.parent.parent
        @Suppress("UNCHECKED_CAST")
        return Degerlendirme(
            uid = d.getString("uid") ?: d.id,
            ad = d.getString("ad").orEmpty().ifBlank { "Ordu Gezgini" },
            resim = d.getString("resim").orEmpty(),
            metin = d.getString("metin").orEmpty(),
            puan = puan,
            tarihMs = d.getTimestamp("tarih")?.toDate()?.time ?: System.currentTimeMillis(),
            foto = d.getString("foto").orEmpty(),
            faydali = (d.get("faydali") as? List<*>)?.filterIsInstance<String>().orEmpty(),
            koleksiyon = icerik?.parent?.id.orEmpty(),
            belgeId = icerik?.id.orEmpty(),
            icerikAdi = d.getString("icerikAdi").orEmpty(),
        )
    }

    /**
     * Yorumu yazar ya da gunceller. Birlestirerek yazilir: baskalarinin verdigi
     * "faydali" oylari korunur. [foto] null ise mevcut fotograf degismez.
     */
    suspend fun kaydet(koleksiyon: String, belgeId: String, puan: Int, metin: String, icerikAdi: String, foto: String?) {
        val k = auth.currentUser ?: throw IllegalStateException("Yorum yapmak için giriş yapmalısınız")
        val veri = hashMapOf<String, Any>(
            "uid" to k.uid,
            "ad" to (k.displayName?.takeIf { it.isNotBlank() } ?: "Ordu Gezgini"),
            "resim" to (k.photoUrl?.toString() ?: ""),
            "metin" to metin.trim().take(Degerlendirmeler.EN_FAZLA_KARAKTER),
            "puan" to puan.toLong(),
            "icerikAdi" to icerikAdi.take(200),
            "tarih" to FieldValue.serverTimestamp(),
        )
        if (foto != null) veri["foto"] = foto
        yorumlar(koleksiyon, belgeId).document(k.uid).set(veri, SetOptions.merge()).await()
        tumuOnbellegi = null
    }

    suspend fun sil(koleksiyon: String, belgeId: String, uid: String) {
        yorumlar(koleksiyon, belgeId).document(uid).delete().await()
        tumuOnbellegi = null
    }

    /** Baskasinin yorumunu "faydali" bulur ya da bundan vazgecer; yorum sahibine bildirim gider. */
    suspend fun faydaliDegistir(d: Degerlendirme, faydali: Boolean) {
        val benim = auth.currentUser?.uid ?: throw IllegalStateException("Giriş yapmalısınız")
        val islem = if (faydali) FieldValue.arrayUnion(benim) else FieldValue.arrayRemove(benim)
        yorumlar(d.koleksiyon, d.belgeId).document(d.uid).update("faydali", islem).await()
        if (faydali) BildirimDepo.gonder(d.uid, BildirimTuru.FAYDALI, d.icerikAdi.ifBlank { d.metin.take(60) }, d.koleksiyon + "/" + d.belgeId)
    }

    /** Uygunsuz yorumu yoneticiye bildirir. */
    suspend fun sikayetEt(d: Degerlendirme, sebep: String) {
        val benim = auth.currentUser?.uid ?: throw IllegalStateException("Giriş yapmalısınız")
        db.collection(SIKAYETLER).add(
            hashMapOf(
                "koleksiyon" to d.koleksiyon,
                "belgeId" to d.belgeId,
                "yorumUid" to d.uid,
                "yorumAd" to d.ad,
                "yorumMetni" to d.metin.take(500),
                "icerikAdi" to d.icerikAdi.take(200),
                "sebep" to sebep.take(300),
                "sikayetEden" to benim,
                "tarih" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    /** Fotografi kucultup (en uzun kenar 1280 px, JPEG %80) Storage'a yukler, indirme adresini dondurur. */
    suspend fun fotoYukle(context: Context, uri: Uri): String {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Giriş yapmalısınız")
        val bayt = withContext(Dispatchers.IO) { kucult(context, uri) }
        val ref = FirebaseStorage.getInstance().reference.child("images").child("yorum_${uid}_${System.currentTimeMillis()}.jpg")
        ref.putBytes(bayt, StorageMetadata.Builder().setContentType("image/jpeg").build()).await()
        return ref.downloadUrl.await().toString()
    }

    /** Fotografi en uzun kenari 1280 px olacak sekilde kucultup JPEG (%80) baytlarina cevirir. */
    fun kucult(context: Context, uri: Uri): ByteArray {
        val sinir = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, sinir) }
        var oran = 1
        while (maxOf(sinir.outWidth, sinir.outHeight) / (oran * 2) >= 1280) oran *= 2
        val bmp = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = oran })
        } ?: throw IllegalArgumentException("Fotoğraf açılamadı")
        val olcek = 1280f / maxOf(bmp.width, bmp.height)
        val son = if (olcek < 1f) Bitmap.createScaledBitmap(bmp, (bmp.width * olcek).toInt(), (bmp.height * olcek).toInt(), true) else bmp
        return ByteArrayOutputStream().use { son.compress(Bitmap.CompressFormat.JPEG, 80, it); it.toByteArray() }
    }

    // ------------------------------------------------------------ toplu okuma (listeler, vitrin, profil)

    private var tumuOnbellegi: Pair<Long, List<Degerlendirme>>? = null

    /** Tum iceriklerin tum yorumlari (tek sorgu, 1 dakika onbellek). */
    suspend fun tumu(zorla: Boolean = false): List<Degerlendirme> {
        val o = tumuOnbellegi
        if (!zorla && o != null && System.currentTimeMillis() - o.first < 60_000) return o.second
        val liste = db.collectionGroup(ALT_KOLEKSIYON).limit(5000).get().await().documents
            .mapNotNull(::donustur).filter { it.koleksiyon in IcerikTuru.KOLEKSIYONLAR }
        tumuOnbellegi = System.currentTimeMillis() to liste
        return liste
    }

    /** Liste ekranlari icin: "Koleksiyon/belgeId" -> ozet. */
    suspend fun ozetler(): Map<String, DegerlendirmeOzeti> = Degerlendirmeler.icerikOzetleri(tumu())

    suspend fun kullanicininkiler(uid: String): List<Degerlendirme> =
        tumu().filter { it.uid == uid }.sortedByDescending { it.tarihMs }
}
