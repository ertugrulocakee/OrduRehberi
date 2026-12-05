package com.ocak.firebaseordu.sosyal

import android.content.Context
import android.net.Uri
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Date

/** 24 saat gorunen fotograf hikayesi (Firestore: Hikayeler). */
data class Hikaye(
    val id: String,
    val uid: String,
    val ad: String,
    val resim: String,
    val gorselUrl: String,
    val metin: String,
    val tarihMs: Long,
    val gorenler: List<String>,
) {
    fun gorduMu(benimUid: String?) = benimUid != null && (benimUid == uid || benimUid in gorenler)
}

/** Akistaki tek bir halka: bir kullanicinin aktif hikayeleri (eskiden yeniye). */
data class HikayeGrubu(
    val uid: String,
    val ad: String,
    val resim: String,
    val hikayeler: List<Hikaye>,
    val hepsiGoruldu: Boolean,
) {
    val sonTarihMs get() = hikayeler.maxOfOrNull { it.tarihMs } ?: 0L
    /** Izlemeye ilk gorulmemis hikayeden baslanir. */
    fun baslangicSirasi(benimUid: String?) = hikayeler.indexOfFirst { !it.gorduMu(benimUid) }.takeIf { it >= 0 } ?: 0
}

object HikayeMantigi {

    const val SURE_MS = 24 * 60 * 60 * 1000L

    fun aktifMi(h: Hikaye, simdiMs: Long) = simdiMs - h.tarihMs < SURE_MS

    /**
     * Halkalar: once kendi hikayem, sonra izlenmemisler (en yeni once), en sonda izlenmisler.
     * Suresi dolanlar ayiklanir.
     */
    fun grupla(hikayeler: List<Hikaye>, benimUid: String?, simdiMs: Long = System.currentTimeMillis()): List<HikayeGrubu> =
        hikayeler.filter { aktifMi(it, simdiMs) }
            .groupBy { it.uid }
            .map { (uid, liste) ->
                val sirali = liste.sortedBy { it.tarihMs }
                val son = sirali.last()
                HikayeGrubu(uid, son.ad, son.resim, sirali, sirali.all { it.gorduMu(benimUid) })
            }
            .sortedWith(
                compareByDescending<HikayeGrubu> { it.uid == benimUid }
                    .thenBy { it.hepsiGoruldu }
                    .thenByDescending { it.sonTarihMs }
            )
}

object HikayeDepo {

    private val db get() = FirebaseFirestore.getInstance()
    private val auth get() = FirebaseAuth.getInstance()
    private val koleksiyon get() = db.collection("Hikayeler")

    private fun sonGunSorgusu() = koleksiyon
        .whereGreaterThan("tarih", Timestamp(Date(System.currentTimeMillis() - HikayeMantigi.SURE_MS)))
        .orderBy("tarih", Query.Direction.ASCENDING)

    fun dinle(dinleyici: (List<Hikaye>) -> Unit): ListenerRegistration =
        sonGunSorgusu().addSnapshotListener { snap, _ -> dinleyici(snap?.documents.orEmpty().mapNotNull(::donustur)) }

    suspend fun aktifler(): List<Hikaye> = sonGunSorgusu().get().await().documents.mapNotNull(::donustur)

    private fun donustur(d: DocumentSnapshot): Hikaye? {
        val gorsel = d.getString("gorselUrl").orEmpty()
        if (gorsel.isBlank()) return null
        @Suppress("UNCHECKED_CAST")
        return Hikaye(
            id = d.id,
            uid = d.getString("uid").orEmpty(),
            ad = d.getString("ad").orEmpty().ifBlank { "Ordu Gezgini" },
            resim = d.getString("resim").orEmpty(),
            gorselUrl = gorsel,
            metin = d.getString("metin").orEmpty(),
            tarihMs = d.getTimestamp("tarih")?.toDate()?.time ?: System.currentTimeMillis(),
            gorenler = (d.get("gorenler") as? List<*>)?.filterIsInstance<String>().orEmpty(),
        )
    }

    suspend fun ekle(context: Context, uri: Uri, metin: String) {
        val k = auth.currentUser ?: throw IllegalStateException("Hikâye paylaşmak için giriş yapmalısınız")
        val bayt = withContext(Dispatchers.IO) { DegerlendirmeDepo.kucult(context, uri) }
        val ref = FirebaseStorage.getInstance().reference.child("images").child("hikaye_${k.uid}_${System.currentTimeMillis()}.jpg")
        ref.putBytes(bayt, StorageMetadata.Builder().setContentType("image/jpeg").build()).await()
        val adres = ref.downloadUrl.await().toString()
        koleksiyon.add(
            hashMapOf(
                "uid" to k.uid,
                "ad" to (k.displayName?.takeIf { it.isNotBlank() } ?: "Ordu Gezgini"),
                "resim" to (k.photoUrl?.toString() ?: ""),
                "gorselUrl" to adres,
                "metin" to metin.trim().take(150),
                "gorenler" to emptyList<String>(),
                "tarih" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun gordum(h: Hikaye) {
        val ben = auth.currentUser?.uid ?: return
        if (h.gorduMu(ben)) return
        runCatching { koleksiyon.document(h.id).update("gorenler", FieldValue.arrayUnion(ben)).await() }
    }

    suspend fun sil(h: Hikaye) {
        koleksiyon.document(h.id).delete().await()
    }
}
