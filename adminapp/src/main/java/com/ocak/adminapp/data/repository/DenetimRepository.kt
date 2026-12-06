package com.ocak.adminapp.data.repository

import com.ocak.adminapp.domain.model.DenetimKaydi
import com.ocak.ordu.core.data.firebase.tarihMs

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Ziyaretci degerlendirmelerinin denetimi. Sikayet okuma ve yorum silme Firestore
 * kurallarinda yalnizca yoneticiye aciktir.
 */
interface DenetimRepository {
    suspend fun sikayetler(): List<DenetimKaydi>
    suspend fun sonYorumlar(enFazla: Int = 200): List<DenetimKaydi>
    /** Yorumu ve ona ait [sikayetIdleri]'ni tek seferde siler. */
    suspend fun yorumuSil(kayit: DenetimKaydi, sikayetIdleri: List<String>)
    /** Sikayeti kapatir, yorum yerinde kalir. */
    suspend fun sikayetiKapat(sikayetId: String)
}

@Singleton
class FirebaseDenetimRepository @Inject constructor(private val db: FirebaseFirestore) : DenetimRepository {

    override suspend fun sikayetler(): List<DenetimKaydi> =
        db.collection(SIKAYETLER).get().await().documents.map { d ->
            DenetimKaydi(
                koleksiyon = d.getString("koleksiyon").orEmpty(),
                belgeId = d.getString("belgeId").orEmpty(),
                yorumUid = d.getString("yorumUid").orEmpty(),
                ad = d.getString("yorumAd").orEmpty(),
                metin = d.getString("yorumMetni").orEmpty(),
                icerikAdi = d.getString("icerikAdi").orEmpty(),
                puan = 0,
                tarihMs = d.tarihMs() ?: 0L,
                sikayetId = d.id,
                sebep = d.getString("sebep").orEmpty(),
            )
        }.sortedByDescending { it.tarihMs }

    override suspend fun sonYorumlar(enFazla: Int): List<DenetimKaydi> =
        db.collectionGroup(DEGERLENDIRMELER).limit(1000).get().await().documents
            .mapNotNull(::yorumdan).sortedByDescending { it.tarihMs }.take(enFazla)

    private fun yorumdan(d: DocumentSnapshot): DenetimKaydi? {
        val icerik = d.reference.parent.parent ?: return null
        return DenetimKaydi(
            koleksiyon = icerik.parent.id,
            belgeId = icerik.id,
            yorumUid = d.id,
            ad = d.getString("ad").orEmpty(),
            metin = d.getString("metin").orEmpty(),
            icerikAdi = d.getString("icerikAdi").orEmpty(),
            puan = d.getLong("puan")?.toInt() ?: 0,
            tarihMs = d.tarihMs() ?: 0L,
        )
    }

    override suspend fun yorumuSil(kayit: DenetimKaydi, sikayetIdleri: List<String>) {
        val toplu = db.batch()
        toplu.delete(db.collection(kayit.koleksiyon).document(kayit.belgeId).collection(DEGERLENDIRMELER).document(kayit.yorumUid))
        sikayetIdleri.forEach { toplu.delete(db.collection(SIKAYETLER).document(it)) }
        toplu.commit().await()
    }

    override suspend fun sikayetiKapat(sikayetId: String) {
        db.collection(SIKAYETLER).document(sikayetId).delete().await()
    }

    private companion object {
        const val SIKAYETLER = "Sikayetler"
        const val DEGERLENDIRMELER = "Degerlendirmeler"
    }
}
