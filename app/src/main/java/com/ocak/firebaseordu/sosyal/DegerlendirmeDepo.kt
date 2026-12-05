package com.ocak.firebaseordu.sosyal

import com.google.firebase.firestore.FieldValue
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/**
 * Tum icerik turleri icin ortak yorum/puan deposu.
 *   {Koleksiyon}/{belgeId}/Degerlendirmeler/{uid}  : uid, ad, resim, metin, puan (1-5), tarih
 * Belge kimligi kullanicinin uid'sidir: herkes bir icerige tek degerlendirme yapar, yeniden yazarsa guncellenir.
 */
object DegerlendirmeDepo {

    const val ALT_KOLEKSIYON = "Degerlendirmeler"

    private val db get() = FirebaseFirestore.getInstance()
    private val auth get() = FirebaseAuth.getInstance()

    /** Ekranlar icerigi adiyla acar; yorumlarin baglanacagi belge kimligini bulur. */
    suspend fun belgeIdBul(koleksiyon: String, adAlani: String, ad: String): String? =
        db.collection(koleksiyon).whereEqualTo(adAlani, ad).limit(1).get().await().documents.firstOrNull()?.id

    fun dinle(koleksiyon: String, belgeId: String, dinleyici: (List<Degerlendirme>) -> Unit, hata: (Exception) -> Unit): ListenerRegistration =
        db.collection(koleksiyon).document(belgeId).collection(ALT_KOLEKSIYON)
            .orderBy("tarih", Query.Direction.DESCENDING).limit(300)
            .addSnapshotListener { snap, e ->
                if (e != null) hata(e) else dinleyici(snap?.documents.orEmpty().mapNotNull(::donustur))
            }

    private fun donustur(d: DocumentSnapshot): Degerlendirme? {
        val puan = d.getLong("puan")?.toInt() ?: return null
        return Degerlendirme(
            uid = d.getString("uid") ?: d.id,
            ad = d.getString("ad").orEmpty().ifBlank { "Ordu Gezgini" },
            resim = d.getString("resim").orEmpty(),
            metin = d.getString("metin").orEmpty(),
            puan = puan,
            tarihMs = d.getTimestamp("tarih")?.toDate()?.time ?: System.currentTimeMillis(),
        )
    }

    suspend fun kaydet(koleksiyon: String, belgeId: String, puan: Int, metin: String) {
        val k = auth.currentUser ?: throw IllegalStateException("Yorum yapmak için giriş yapmalısınız")
        db.collection(koleksiyon).document(belgeId).collection(ALT_KOLEKSIYON).document(k.uid).set(
            hashMapOf(
                "uid" to k.uid,
                "ad" to (k.displayName?.takeIf { it.isNotBlank() } ?: "Ordu Gezgini"),
                "resim" to (k.photoUrl?.toString() ?: ""),
                "metin" to metin.trim().take(Degerlendirmeler.EN_FAZLA_KARAKTER),
                "puan" to puan.toLong(),
                "tarih" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun sil(koleksiyon: String, belgeId: String, uid: String) {
        db.collection(koleksiyon).document(belgeId).collection(ALT_KOLEKSIYON).document(uid).delete().await()
    }
}
