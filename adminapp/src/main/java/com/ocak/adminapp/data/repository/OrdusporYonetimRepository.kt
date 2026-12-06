package com.ocak.adminapp.data.repository

import com.ocak.adminapp.domain.model.Mac
import com.ocak.ordu.core.data.firebase.anlik
import com.ocak.ordu.core.data.firebase.tarihMs

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/** Orduspor fiksturu ve kulup tarihcesi; ziyaretci uygulamasi ayni belgeleri okur. */
interface OrdusporYonetimRepository {
    fun maclar(): Flow<List<Mac>>
    suspend fun macEkle(rakip: String, lig: String, stat: String, icSaha: Boolean, tarihMs: Long)
    suspend fun skorGir(macId: String, orduspor: Long, rakip: Long)
    suspend fun skoruTemizle(macId: String)
    suspend fun macSil(macId: String)
    suspend fun tarihce(): String
    suspend fun tarihceKaydet(metin: String)
}

@Singleton
class FirebaseOrdusporYonetimRepository @Inject constructor(private val db: FirebaseFirestore) : OrdusporYonetimRepository {

    private val maclar get() = db.collection("OrdusporMaclari")
    private val kulup get() = db.collection("Orduspor").document("kulup")

    override fun maclar(): Flow<List<Mac>> = maclar.orderBy("tarih", Query.Direction.DESCENDING).anlik().map { s ->
        s.documents.map { d ->
            Mac(
                id = d.id,
                rakip = d.getString("rakip").orEmpty(),
                lig = d.getString("lig").orEmpty(),
                stat = d.getString("stat").orEmpty(),
                icSaha = d.getBoolean("icSaha") ?: true,
                tarihMs = d.tarihMs() ?: 0L,
                ordusporGol = d.getLong("ordusporGol"),
                rakipGol = d.getLong("rakipGol"),
            )
        }
    }

    override suspend fun macEkle(rakip: String, lig: String, stat: String, icSaha: Boolean, tarihMs: Long) {
        maclar.add(hashMapOf(
            "rakip" to rakip, "lig" to lig, "stat" to stat, "icSaha" to icSaha, "tarih" to Timestamp(Date(tarihMs)),
        )).await()
    }

    override suspend fun skorGir(macId: String, orduspor: Long, rakip: Long) {
        maclar.document(macId).update(mapOf("ordusporGol" to orduspor, "rakipGol" to rakip)).await()
    }

    override suspend fun skoruTemizle(macId: String) {
        maclar.document(macId).update(mapOf("ordusporGol" to FieldValue.delete(), "rakipGol" to FieldValue.delete())).await()
    }

    override suspend fun macSil(macId: String) {
        maclar.document(macId).delete().await()
    }

    override suspend fun tarihce(): String = kulup.get().await().getString("tarihce").orEmpty()

    override suspend fun tarihceKaydet(metin: String) {
        kulup.set(mapOf("tarihce" to metin.trim()), SetOptions.merge()).await()
    }
}
