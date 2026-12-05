package com.ocak.firebaseordu.data.repository

import com.ocak.firebaseordu.domain.OrdusporMantigi
import com.ocak.firebaseordu.domain.model.Mac
import com.ocak.firebaseordu.domain.model.Tahmin
import com.ocak.firebaseordu.domain.model.TribunMesaji
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/**
 * Orduspor bolumunun Firestore islemleri.
 *
 *  - OrdusporMaclari/{macId}                    : rakip, tarih, icSaha, lig, stat, ordusporGol?, rakipGol?
 *  - OrdusporMaclari/{macId}/Tahminler/{uid}    : uid, ad, ordusporGol, rakipGol, tarih
 *  - OrdusporTribun/{mesajId}                   : uid, ad, resim, metin, tarih, begenenler[]
 *  - Orduspor/kulup                             : tarihce (yonetici uygulamasindan duzenlenir)
 */
object OrdusporDepo {

    private val db get() = FirebaseFirestore.getInstance()
    private val auth get() = FirebaseAuth.getInstance()
    val aktifUid: String? get() = auth.currentUser?.uid

    // ---------------------------------------------------------------- maclar

    fun maclariDinle(hata: (Exception) -> Unit, dinleyici: (List<Mac>) -> Unit): ListenerRegistration =
        db.collection("OrdusporMaclari").orderBy("tarih", Query.Direction.DESCENDING).limit(100)
            .addSnapshotListener { snap, e ->
                if (e != null) hata(e) else dinleyici(snap?.documents.orEmpty().mapNotNull(::macaDonustur))
            }

    private fun macaDonustur(d: DocumentSnapshot): Mac? {
        val rakip = d.getString("rakip")?.takeIf { it.isNotBlank() } ?: return null
        return Mac(
            id = d.id,
            rakip = rakip,
            tarihMs = d.getTimestamp("tarih")?.toDate()?.time ?: return null,
            icSaha = d.getBoolean("icSaha") ?: true,
            lig = d.getString("lig").orEmpty(),
            stat = d.getString("stat").orEmpty(),
            ordusporGol = d.getLong("ordusporGol")?.toInt(),
            rakipGol = d.getLong("rakipGol")?.toInt(),
        )
    }

    // ---------------------------------------------------------------- tahminler

    fun tahminleriDinle(macId: String, dinleyici: (List<Tahmin>) -> Unit): ListenerRegistration =
        db.collection("OrdusporMaclari").document(macId).collection("Tahminler")
            .addSnapshotListener { snap, _ -> dinleyici(snap?.documents.orEmpty().mapNotNull(::tahmineDonustur)) }

    private fun tahmineDonustur(d: DocumentSnapshot): Tahmin? {
        val o = d.getLong("ordusporGol") ?: return null
        val r = d.getLong("rakipGol") ?: return null
        return Tahmin(d.getString("uid") ?: d.id, o.toInt(), r.toInt())
    }

    suspend fun tahminKaydet(macId: String, ordusporGol: Int, rakipGol: Int) {
        val k = auth.currentUser ?: throw IllegalStateException("Tahmin için giriş yapmalısınız")
        db.collection("OrdusporMaclari").document(macId).collection("Tahminler").document(k.uid).set(
            hashMapOf(
                "uid" to k.uid,
                "ad" to (k.displayName ?: "Ordulu Taraftar"),
                "ordusporGol" to ordusporGol.toLong(),
                "rakipGol" to rakipGol.toLong(),
                "tarih" to Timestamp.now(),
            )
        ).await()
    }

    data class TahminKrali(val uid: String, val ad: String, val puan: Int, val tamSkor: Int)

    /** Oynanmis maclardaki tum tahminlerden "Tahmin Krali" siralamasi. */
    suspend fun tahminKrallari(oynananMaclar: List<Mac>, adet: Int = 5): List<TahminKrali> {
        if (oynananMaclar.isEmpty()) return emptyList()
        val maclar = oynananMaclar.associateBy { it.id }
        val belgeler = db.collectionGroup("Tahminler").get().await().documents
        val toplam = HashMap<String, TahminKrali>()
        for (d in belgeler) {
            val mac = d.reference.parent.parent?.id?.let { maclar[it] } ?: continue
            val t = tahmineDonustur(d) ?: continue
            val puan = OrdusporMantigi.tahminPuani(t, mac)
            val eski = toplam[t.uid] ?: TahminKrali(t.uid, d.getString("ad").orEmpty().ifBlank { "Taraftar" }, 0, 0)
            toplam[t.uid] = eski.copy(puan = eski.puan + puan, tamSkor = eski.tamSkor + if (puan == 3) 1 else 0)
        }
        return toplam.values.filter { it.puan > 0 }
            .sortedWith(compareByDescending<TahminKrali> { it.puan }.thenByDescending { it.tamSkor }.thenBy { it.ad })
            .take(adet)
    }

    // ---------------------------------------------------------------- tribun

    @Suppress("UNCHECKED_CAST")
    fun tribunuDinle(dinleyici: (List<TribunMesaji>) -> Unit): ListenerRegistration =
        db.collection("OrdusporTribun").orderBy("tarih", Query.Direction.DESCENDING).limit(50)
            .addSnapshotListener { snap, _ ->
                dinleyici(snap?.documents.orEmpty().map { d ->
                    TribunMesaji(
                        id = d.id,
                        uid = d.getString("uid").orEmpty(),
                        ad = d.getString("ad").orEmpty().ifBlank { "Ordulu Taraftar" },
                        resim = d.getString("resim").orEmpty(),
                        metin = d.getString("metin").orEmpty(),
                        tarihMs = d.getTimestamp("tarih")?.toDate()?.time ?: System.currentTimeMillis(),
                        begenenler = (d.get("begenenler") as? List<String>).orEmpty(),
                    )
                })
            }

    suspend fun tribuneYaz(metin: String) {
        val k = auth.currentUser ?: throw IllegalStateException("Yazmak için giriş yapmalısınız")
        db.collection("OrdusporTribun").add(
            hashMapOf(
                "uid" to k.uid,
                "ad" to (k.displayName ?: "Ordulu Taraftar"),
                "resim" to (k.photoUrl?.toString() ?: ""),
                "metin" to metin,
                "tarih" to Timestamp.now(),
                "begenenler" to emptyList<String>(),
            )
        ).await()
    }

    suspend fun tribunBegen(mesajId: String, begen: Boolean) {
        val uid = aktifUid ?: return
        db.collection("OrdusporTribun").document(mesajId)
            .update("begenenler", if (begen) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)).await()
    }

    suspend fun tribunSil(mesajId: String) {
        db.collection("OrdusporTribun").document(mesajId).delete().await()
    }

    // ---------------------------------------------------------------- kulup

    suspend fun kulupTarihcesi(): String? =
        runCatching { db.collection("Orduspor").document("kulup").get().await().getString("tarihce") }
            .getOrNull()?.takeIf { it.isNotBlank() }
}
