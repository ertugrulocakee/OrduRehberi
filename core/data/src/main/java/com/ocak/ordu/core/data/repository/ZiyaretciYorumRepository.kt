package com.ocak.ordu.core.data.repository

import com.ocak.ordu.core.data.R
import com.ocak.ordu.core.data.metin.metin

import com.ocak.ordu.core.data.firebase.anlik
import com.ocak.ordu.core.data.firebase.tarihMs
import com.ocak.ordu.core.domain.model.ZiyaretciYorumTuru
import com.ocak.ordu.core.domain.model.ZiyaretciYorumu

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/** Otel / restoran / gezi yeri / istasyon yorumlari (eski alt koleksiyonlar). */
interface ZiyaretciYorumRepository {
    fun yorumlar(tur: ZiyaretciYorumTuru, belgeId: String): Flow<List<ZiyaretciYorumu>>
    suspend fun ekle(tur: ZiyaretciYorumTuru, belgeId: String, metin: String, puan: Float)
    suspend fun sil(tur: ZiyaretciYorumTuru, belgeId: String, yorumId: String)

    companion object { const val EN_FAZLA_KARAKTER = 120 }
}

@Singleton
class FirebaseZiyaretciYorumRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val oturum: OturumRepository,
) : ZiyaretciYorumRepository {

    private fun alt(tur: ZiyaretciYorumTuru, id: String) =
        db.collection(tur.katalog.koleksiyon).document(id).collection(tur.altKoleksiyon)

    override fun yorumlar(tur: ZiyaretciYorumTuru, belgeId: String): Flow<List<ZiyaretciYorumu>> =
        alt(tur, belgeId).orderBy("tarih", Query.Direction.DESCENDING).anlik().map { s ->
            s.documents.map { d ->
                ZiyaretciYorumu(
                    id = d.id,
                    kullaniciUid = d.getString("kullaniciUid").orEmpty(),
                    kullaniciAdi = d.getString("yorumuYapanKullanici").orEmpty().ifBlank { "Ordu Gezgini" },
                    metin = d.getString("${tur.alanOneki}Yorumu").orEmpty(),
                    puan = d.getString("${tur.alanOneki}Puan").orEmpty(),
                    tarihMs = d.tarihMs() ?: 0L,
                )
            }
        }

    override suspend fun ekle(tur: ZiyaretciYorumTuru, belgeId: String, metin: String, puan: Float) {
        val k = oturum.mevcut() ?: throw OturumGerekli(metin(R.string.veri_yorum_icin_giris))
        alt(tur, belgeId).add(hashMapOf(
            "${tur.alanOneki}Yorumu" to metin.trim().take(ZiyaretciYorumRepository.EN_FAZLA_KARAKTER),
            "yorumuYapanKullanici" to k.ad,
            "tarih" to Timestamp.now(),
            "${tur.alanOneki}Puan" to puan.toString(),
            "kullaniciUid" to k.uid,
        )).await()
    }

    override suspend fun sil(tur: ZiyaretciYorumTuru, belgeId: String, yorumId: String) {
        alt(tur, belgeId).document(yorumId).delete().await()
    }
}
