package com.ocak.firebaseordu.data.repository

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.domain.model.Bildirim
import com.ocak.firebaseordu.domain.model.BildirimTuru
import com.ocak.ordu.core.data.firebase.anlik
import com.ocak.ordu.core.data.firebase.tarihMs
import com.ocak.ordu.core.data.repository.OturumRepository

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/** Kullanicilar/{uid}/Bildirimler: begeni, yorum, takip ve "faydali" bildirimleri. */
interface BildirimRepository {
    /** Giris yapan kullanicinin bildirimleri (en yeni once), canli; cikista bos liste. */
    fun bildirimler(): Flow<List<Bildirim>>
    /** En iyi caba ile gonderir: bildirim yazilamazsa asil islem bozulmaz. */
    suspend fun gonder(alici: String, tur: BildirimTuru, metin: String, hedef: String)
    suspend fun hepsiniOkunduYap(liste: List<Bildirim>)
    suspend fun sil(id: String)
}

@Singleton
class FirebaseBildirimRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val oturum: OturumRepository,
) : BildirimRepository {

    private fun kutu(uid: String) = db.collection("Kullanicilar").document(uid).collection("Bildirimler")

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun bildirimler(): Flow<List<Bildirim>> = oturum.kullanici.flatMapLatest { k ->
        if (k == null) flowOf(emptyList())
        else kutu(k.uid).orderBy("tarih", Query.Direction.DESCENDING).limit(100).anlik()
            .map { s -> s.documents.mapNotNull(::donustur) }
    }

    override suspend fun gonder(alici: String, tur: BildirimTuru, metin: String, hedef: String) {
        val ben = oturum.mevcut() ?: return
        if (alici.isBlank() || alici == ben.uid) return
        runCatching {
            kutu(alici).add(hashMapOf(
                "tur" to tur.kod,
                "kimden" to ben.uid,
                "ad" to ben.ad,
                "resim" to ben.resim,
                "metin" to metin.take(120),
                "hedef" to hedef.take(300),
                "okundu" to false,
                "tarih" to FieldValue.serverTimestamp(),
            )).await()
        }
    }

    private fun donustur(d: DocumentSnapshot): Bildirim? {
        val tur = BildirimTuru.bul(d.getString("tur")) ?: return null
        return Bildirim(
            id = d.id, tur = tur,
            kimden = d.getString("kimden").orEmpty(),
            ad = d.getString("ad").orEmpty().ifBlank { metin(MR.string.bir_gezgin) },
            resim = d.getString("resim").orEmpty(),
            metin = d.getString("metin").orEmpty(),
            hedef = d.getString("hedef").orEmpty(),
            tarihMs = d.tarihMs() ?: System.currentTimeMillis(),
            okundu = d.getBoolean("okundu") ?: false,
        )
    }

    override suspend fun hepsiniOkunduYap(liste: List<Bildirim>) {
        val uid = oturum.aktifUid ?: return
        liste.filter { !it.okundu }.chunked(400).forEach { parca ->
            db.runBatch { b -> parca.forEach { b.update(kutu(uid).document(it.id), "okundu", true) } }.await()
        }
    }

    override suspend fun sil(id: String) {
        val uid = oturum.aktifUid ?: return
        kutu(uid).document(id).delete().await()
    }
}
