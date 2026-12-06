package com.ocak.firebaseordu.data.repository

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.domain.Hikaye
import com.ocak.firebaseordu.domain.HikayeMantigi
import com.ocak.ordu.core.data.firebase.anlik
import com.ocak.ordu.core.data.firebase.metinListesi
import com.ocak.ordu.core.data.firebase.tarihMs
import com.ocak.ordu.core.data.medya.GorselDeposu
import com.ocak.ordu.core.data.repository.OturumGerekli
import com.ocak.ordu.core.data.repository.OturumRepository

import android.net.Uri
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/** Hikayeler: 24 saat gorunen, herkesin kendi adina paylastigi fotograflar. */
interface HikayeRepository {
    /** Son 24 saatin hikayeleri (eskiden yeniye), canli. */
    fun hikayeler(): Flow<List<Hikaye>>
    suspend fun aktifler(): List<Hikaye>
    suspend fun ekle(gorsel: Uri, metin: String)
    suspend fun gordum(h: Hikaye)
    suspend fun sil(h: Hikaye)
}

@Singleton
class FirebaseHikayeRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val oturum: OturumRepository,
    private val gorseller: GorselDeposu,
) : HikayeRepository {

    private val koleksiyon get() = db.collection("Hikayeler")

    private fun sonGunSorgusu() = koleksiyon
        .whereGreaterThan("tarih", Timestamp(Date(System.currentTimeMillis() - HikayeMantigi.SURE_MS)))
        .orderBy("tarih", Query.Direction.ASCENDING)

    override fun hikayeler(): Flow<List<Hikaye>> = sonGunSorgusu().anlik().map { s -> s.documents.mapNotNull(::donustur) }

    override suspend fun aktifler(): List<Hikaye> = sonGunSorgusu().get().await().documents.mapNotNull(::donustur)

    private fun donustur(d: DocumentSnapshot): Hikaye? {
        val gorsel = d.getString("gorselUrl").orEmpty()
        if (gorsel.isBlank()) return null
        return Hikaye(
            id = d.id,
            uid = d.getString("uid").orEmpty(),
            ad = d.getString("ad").orEmpty().ifBlank { metin(MR.string.ordu_gezgini) },
            resim = d.getString("resim").orEmpty(),
            gorselUrl = gorsel,
            metin = d.getString("metin").orEmpty(),
            tarihMs = d.tarihMs() ?: System.currentTimeMillis(),
            gorenler = d.metinListesi("gorenler"),
        )
    }

    override suspend fun ekle(gorsel: Uri, metin: String) {
        val k = oturum.mevcut() ?: throw OturumGerekli(metin(MR.string.hikaye_paylasmak_icin_giris))
        val adres = gorseller.yukle(gorsel, GorselDeposu.kullaniciYolu(k.uid, "hikaye_${System.currentTimeMillis()}.jpg"))
        koleksiyon.add(hashMapOf(
            "uid" to k.uid,
            "ad" to k.ad,
            "resim" to k.resim,
            "gorselUrl" to adres,
            "metin" to metin.trim().take(150),
            "gorenler" to emptyList<String>(),
            "tarih" to FieldValue.serverTimestamp(),
        )).await()
    }

    override suspend fun gordum(h: Hikaye) {
        val ben = oturum.aktifUid ?: return
        if (h.gorduMu(ben)) return
        runCatching { koleksiyon.document(h.id).update("gorenler", FieldValue.arrayUnion(ben)).await() }
    }

    override suspend fun sil(h: Hikaye) {
        koleksiyon.document(h.id).delete().await()
    }
}
