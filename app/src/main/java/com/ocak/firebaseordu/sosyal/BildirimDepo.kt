package com.ocak.firebaseordu.sosyal

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

enum class BildirimTuru(val kod: String) {
    BEGENI("begeni"), YORUM("yorum"), TAKIP("takip"), FAYDALI("faydali");

    companion object {
        fun bul(kod: String?) = entries.firstOrNull { it.kod == kod }
    }
}

data class Bildirim(
    val id: String,
    val tur: BildirimTuru,
    val kimden: String,
    val ad: String,
    val resim: String,
    val metin: String,
    /** Dokununca acilacak yer: gonderi id'si, "Koleksiyon/belgeId" ya da kullanici uid'si. */
    val hedef: String,
    val tarihMs: Long,
    val okundu: Boolean,
) {
    /** Listede gosterilecek cumle. */
    val cumle: String
        get() = when (tur) {
            BildirimTuru.BEGENI -> "$ad paylaşımını beğendi"
            BildirimTuru.YORUM -> "$ad paylaşımına yorum yaptı" + if (metin.isBlank()) "" else ": \"$metin\""
            BildirimTuru.TAKIP -> "$ad seni takip etmeye başladı"
            BildirimTuru.FAYDALI -> "$ad yorumunu faydalı buldu" + if (metin.isBlank()) "" else " ($metin)"
        }
}

/**
 * Uygulama ici bildirimler: Kullanicilar/{alici}/Bildirimler/{id}
 * Islemi yapan kisi alicinin kutusuna yazar; alici okur, okundu isaretler, siler.
 */
object BildirimDepo {

    private val db get() = FirebaseFirestore.getInstance()
    private val auth get() = FirebaseAuth.getInstance()

    private fun kutu(uid: String) = db.collection("Kullanicilar").document(uid).collection("Bildirimler")

    /** En iyi caba ile gonderir: bildirim yazilamazsa asil islem bozulmaz. */
    suspend fun gonder(alici: String, tur: BildirimTuru, metin: String, hedef: String) {
        val ben = auth.currentUser ?: return
        if (alici.isBlank() || alici == ben.uid) return
        runCatching {
            kutu(alici).add(
                hashMapOf(
                    "tur" to tur.kod,
                    "kimden" to ben.uid,
                    "ad" to (ben.displayName?.takeIf { it.isNotBlank() } ?: "Bir gezgin"),
                    "resim" to (ben.photoUrl?.toString() ?: ""),
                    "metin" to metin.take(120),
                    "hedef" to hedef.take(300),
                    "okundu" to false,
                    "tarih" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    fun dinle(dinleyici: (List<Bildirim>) -> Unit): ListenerRegistration? {
        val uid = auth.currentUser?.uid ?: return null
        return kutu(uid).orderBy("tarih", Query.Direction.DESCENDING).limit(100)
            .addSnapshotListener { snap, _ -> dinleyici(snap?.documents.orEmpty().mapNotNull(::donustur)) }
    }

    private fun donustur(d: DocumentSnapshot): Bildirim? {
        val tur = BildirimTuru.bul(d.getString("tur")) ?: return null
        return Bildirim(
            id = d.id, tur = tur,
            kimden = d.getString("kimden").orEmpty(),
            ad = d.getString("ad").orEmpty().ifBlank { "Bir gezgin" },
            resim = d.getString("resim").orEmpty(),
            metin = d.getString("metin").orEmpty(),
            hedef = d.getString("hedef").orEmpty(),
            tarihMs = d.getTimestamp("tarih")?.toDate()?.time ?: System.currentTimeMillis(),
            okundu = d.getBoolean("okundu") ?: false,
        )
    }

    suspend fun hepsiniOkunduYap(liste: List<Bildirim>) {
        val uid = auth.currentUser?.uid ?: return
        val okunmamis = liste.filter { !it.okundu }
        if (okunmamis.isEmpty()) return
        okunmamis.chunked(400).forEach { parca ->
            db.runBatch { b -> parca.forEach { b.update(kutu(uid).document(it.id), "okundu", true) } }.await()
        }
    }

    suspend fun sil(id: String) {
        val uid = auth.currentUser?.uid ?: return
        kutu(uid).document(id).delete().await()
    }
}
