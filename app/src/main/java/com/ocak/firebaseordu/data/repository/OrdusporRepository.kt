package com.ocak.firebaseordu.data.repository

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.domain.OrdusporMantigi
import com.ocak.firebaseordu.domain.model.Mac
import com.ocak.firebaseordu.domain.model.Tahmin
import com.ocak.firebaseordu.domain.model.TahminKrali
import com.ocak.firebaseordu.domain.model.TribunMesaji
import com.ocak.ordu.core.data.firebase.anlik
import com.ocak.ordu.core.data.firebase.metinListesi
import com.ocak.ordu.core.data.firebase.tarihMs
import com.ocak.ordu.core.data.repository.OturumGerekli
import com.ocak.ordu.core.data.repository.OturumRepository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 *  - OrdusporMaclari/{macId}                    : rakip, tarih, icSaha, lig, stat, ordusporGol?, rakipGol?
 *  - OrdusporMaclari/{macId}/Tahminler/{uid}    : uid, ad, ordusporGol, rakipGol, tarih
 *  - OrdusporTribun/{mesajId}                   : uid, ad, resim, metin, tarih, begenenler[]
 *  - Orduspor/kulup                             : tarihce (yonetici uygulamasindan duzenlenir)
 */
interface OrdusporRepository {
    fun maclar(): Flow<List<Mac>>
    fun tahminler(macId: String): Flow<List<Tahmin>>
    suspend fun tahminKaydet(macId: String, ordusporGol: Int, rakipGol: Int)
    suspend fun tahminKrallari(oynananMaclar: List<Mac>, adet: Int = 5): List<TahminKrali>
    fun tribun(): Flow<List<TribunMesaji>>
    suspend fun tribuneYaz(metin: String)
    suspend fun tribunBegen(mesajId: String, begen: Boolean)
    suspend fun tribunSil(mesajId: String)
    suspend fun kulupTarihcesi(): String?
}

@Singleton
class FirebaseOrdusporRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val oturum: OturumRepository,
) : OrdusporRepository {

    private val maclarK get() = db.collection("OrdusporMaclari")
    private val tribunK get() = db.collection("OrdusporTribun")

    override fun maclar(): Flow<List<Mac>> =
        maclarK.orderBy("tarih", Query.Direction.DESCENDING).limit(100).anlik().map { s -> s.documents.mapNotNull(::mac) }

    private fun mac(d: DocumentSnapshot): Mac? {
        val rakip = d.getString("rakip")?.takeIf { it.isNotBlank() } ?: return null
        return Mac(
            id = d.id,
            rakip = rakip,
            tarihMs = d.tarihMs() ?: return null,
            icSaha = d.getBoolean("icSaha") ?: true,
            lig = d.getString("lig").orEmpty(),
            stat = d.getString("stat").orEmpty(),
            ordusporGol = d.getLong("ordusporGol")?.toInt(),
            rakipGol = d.getLong("rakipGol")?.toInt(),
        )
    }

    override fun tahminler(macId: String): Flow<List<Tahmin>> =
        maclarK.document(macId).collection("Tahminler").anlik().map { s -> s.documents.mapNotNull(::tahmin) }

    private fun tahmin(d: DocumentSnapshot): Tahmin? {
        val o = d.getLong("ordusporGol") ?: return null
        val r = d.getLong("rakipGol") ?: return null
        return Tahmin(d.getString("uid") ?: d.id, o.toInt(), r.toInt())
    }

    override suspend fun tahminKaydet(macId: String, ordusporGol: Int, rakipGol: Int) {
        val k = oturum.mevcut() ?: throw OturumGerekli(metin(MR.string.tahmin_icin_giris_yapmalisiniz))
        maclarK.document(macId).collection("Tahminler").document(k.uid).set(hashMapOf(
            "uid" to k.uid,
            "ad" to k.ad,
            "ordusporGol" to ordusporGol.toLong(),
            "rakipGol" to rakipGol.toLong(),
            "tarih" to Timestamp.now(),
        )).await()
    }

    override suspend fun tahminKrallari(oynananMaclar: List<Mac>, adet: Int): List<TahminKrali> {
        if (oynananMaclar.isEmpty()) return emptyList()
        val belgeler = db.collectionGroup("Tahminler").get().await().documents
        val satirlar = belgeler.mapNotNull { d ->
            val macId = d.reference.parent.parent?.id ?: return@mapNotNull null
            val t = tahmin(d) ?: return@mapNotNull null
            Triple(macId, t, d.getString("ad").orEmpty())
        }
        return OrdusporMantigi.tahminKrallari(oynananMaclar, satirlar, adet)
    }

    override fun tribun(): Flow<List<TribunMesaji>> =
        tribunK.orderBy("tarih", Query.Direction.DESCENDING).limit(50).anlik().map { s ->
            s.documents.map { d ->
                TribunMesaji(
                    id = d.id,
                    uid = d.getString("uid").orEmpty(),
                    ad = d.getString("ad").orEmpty().ifBlank { metin(MR.string.ordulu_taraftar) },
                    resim = d.getString("resim").orEmpty(),
                    metin = d.getString("metin").orEmpty(),
                    tarihMs = d.tarihMs() ?: System.currentTimeMillis(),
                    begenenler = d.metinListesi("begenenler"),
                )
            }
        }

    override suspend fun tribuneYaz(metin: String) {
        val k = oturum.mevcut() ?: throw OturumGerekli(metin(MR.string.yazmak_icin_giris_yapmalisiniz))
        tribunK.add(hashMapOf(
            "uid" to k.uid, "ad" to k.ad, "resim" to k.resim, "metin" to metin,
            "tarih" to Timestamp.now(), "begenenler" to emptyList<String>(),
        )).await()
    }

    override suspend fun tribunBegen(mesajId: String, begen: Boolean) {
        val uid = oturum.aktifUid ?: throw OturumGerekli(metin(MR.string.begenmek_icin_giris_yapmalisiniz))
        tribunK.document(mesajId).update("begenenler", if (begen) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)).await()
    }

    override suspend fun tribunSil(mesajId: String) {
        tribunK.document(mesajId).delete().await()
    }

    override suspend fun kulupTarihcesi(): String? =
        runCatching { db.collection("Orduspor").document("kulup").get().await().getString("tarihce") }
            .getOrNull()?.takeIf { it.isNotBlank() }
}
