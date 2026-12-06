package com.ocak.firebaseordu.data.repository

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.domain.Degerlendirme
import com.ocak.firebaseordu.domain.DegerlendirmeOzeti
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.firebaseordu.domain.model.BildirimTuru
import com.ocak.ordu.core.data.firebase.anlik
import com.ocak.ordu.core.data.firebase.metinListesi
import com.ocak.ordu.core.data.firebase.tarihMs
import com.ocak.ordu.core.data.medya.GorselDeposu
import com.ocak.ordu.core.data.repository.OturumGerekli
import com.ocak.ordu.core.data.repository.OturumRepository
import com.ocak.ordu.core.domain.model.KatalogTuru

import android.net.Uri
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Tum icerik turleri icin ortak yorum/puan deposu.
 *   {Koleksiyon}/{belgeId}/Degerlendirmeler/{uid}
 *     uid, ad, resim, metin, puan (1-5), tarih, icerikAdi, foto, faydali[]
 * Belge kimligi kullanicinin uid'sidir: herkes bir icerige tek degerlendirme yapar, yeniden yazarsa guncellenir.
 */
interface DegerlendirmeRepository {
    fun degerlendirmeler(koleksiyon: String, belgeId: String): Flow<List<Degerlendirme>>
    suspend fun belgeIdBul(koleksiyon: String, adAlani: String, ad: String): String?
    /** Yorumu yazar ya da gunceller; [foto] null ise mevcut fotograf degismez, "" ise kaldirilir. */
    suspend fun kaydet(koleksiyon: String, belgeId: String, puan: Int, metin: String, icerikAdi: String, foto: String?)
    suspend fun sil(koleksiyon: String, belgeId: String, uid: String)
    suspend fun faydaliDegistir(d: Degerlendirme, faydali: Boolean)
    suspend fun sikayetEt(d: Degerlendirme, sebep: String)
    suspend fun fotoYukle(uri: Uri): String
    /** Tum iceriklerin tum yorumlari (tek sorgu, 1 dakika onbellek). */
    suspend fun tumu(zorla: Boolean = false): List<Degerlendirme>
    /** Liste ekranlari icin: "Koleksiyon/belgeId" -> ozet. */
    suspend fun ozetler(zorla: Boolean = false): Map<String, DegerlendirmeOzeti> = Degerlendirmeler.icerikOzetleri(tumu(zorla))
    suspend fun kullanicininkiler(uid: String): List<Degerlendirme> =
        tumu().filter { it.uid == uid }.sortedByDescending { it.tarihMs }
}

@Singleton
class FirebaseDegerlendirmeRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val oturum: OturumRepository,
    private val bildirimler: BildirimRepository,
    private val gorseller: GorselDeposu,
) : DegerlendirmeRepository {

    private fun yorumlar(koleksiyon: String, belgeId: String) =
        db.collection(koleksiyon).document(belgeId).collection(ALT_KOLEKSIYON)

    override fun degerlendirmeler(koleksiyon: String, belgeId: String): Flow<List<Degerlendirme>> =
        yorumlar(koleksiyon, belgeId).orderBy("tarih", Query.Direction.DESCENDING).limit(300).anlik()
            .map { s -> s.documents.mapNotNull(::donustur) }

    override suspend fun belgeIdBul(koleksiyon: String, adAlani: String, ad: String): String? =
        db.collection(koleksiyon).whereEqualTo(adAlani, ad).limit(1).get().await().documents.firstOrNull()?.id

    override suspend fun kaydet(koleksiyon: String, belgeId: String, puan: Int, metin: String, icerikAdi: String, foto: String?) {
        val k = oturum.mevcut() ?: throw OturumGerekli(metin(MR.string.yorum_yapmak_icin_giris_yapmalisiniz))
        val veri = hashMapOf<String, Any>(
            "uid" to k.uid,
            "ad" to k.ad,
            "resim" to k.resim,
            "metin" to metin.trim().take(Degerlendirmeler.EN_FAZLA_KARAKTER),
            "puan" to puan.toLong(),
            "icerikAdi" to icerikAdi.take(200),
            "tarih" to FieldValue.serverTimestamp(),
        )
        if (foto != null) veri["foto"] = foto
        yorumlar(koleksiyon, belgeId).document(k.uid).set(veri, SetOptions.merge()).await()
        onbellek = null
    }

    override suspend fun sil(koleksiyon: String, belgeId: String, uid: String) {
        yorumlar(koleksiyon, belgeId).document(uid).delete().await()
        onbellek = null
    }

    override suspend fun faydaliDegistir(d: Degerlendirme, faydali: Boolean) {
        val ben = oturum.aktifUid ?: throw OturumGerekli(metin(MR.string.giris_yapmalisiniz))
        val islem = if (faydali) FieldValue.arrayUnion(ben) else FieldValue.arrayRemove(ben)
        yorumlar(d.koleksiyon, d.belgeId).document(d.uid).update("faydali", islem).await()
        if (faydali) bildirimler.gonder(d.uid, BildirimTuru.FAYDALI, d.icerikAdi.ifBlank { d.metin.take(60) }, d.koleksiyon + "/" + d.belgeId)
    }

    override suspend fun sikayetEt(d: Degerlendirme, sebep: String) {
        val ben = oturum.aktifUid ?: throw OturumGerekli(metin(MR.string.giris_yapmalisiniz))
        db.collection(SIKAYETLER).add(hashMapOf(
            "koleksiyon" to d.koleksiyon,
            "belgeId" to d.belgeId,
            "yorumUid" to d.uid,
            "yorumAd" to d.ad,
            "yorumMetni" to d.metin.take(500),
            "icerikAdi" to d.icerikAdi.take(200),
            "sebep" to sebep.take(300),
            "sikayetEden" to ben,
            "tarih" to FieldValue.serverTimestamp(),
        )).await()
    }

    override suspend fun fotoYukle(uri: Uri): String {
        val uid = oturum.aktifUid ?: throw OturumGerekli(metin(MR.string.giris_yapmalisiniz))
        return gorseller.yukle(uri, GorselDeposu.kullaniciYolu(uid, "yorum_${System.currentTimeMillis()}.jpg"))
    }

    @Volatile private var onbellek: Pair<Long, List<Degerlendirme>>? = null

    /** Yalnizca bu kullanicinin yorumlari okunur (firestore.indexes.json'daki koleksiyon grubu indeksi). */
    override suspend fun kullanicininkiler(uid: String): List<Degerlendirme> {
        val katalog = KatalogTuru.entries.filter { it.yeniYorumlar }.map { it.koleksiyon }.toSet()
        return db.collectionGroup(ALT_KOLEKSIYON).whereEqualTo("uid", uid).get().await().documents
            .mapNotNull(::donustur).filter { it.koleksiyon in katalog }.sortedByDescending { it.tarihMs }
    }

    override suspend fun tumu(zorla: Boolean): List<Degerlendirme> {
        val o = onbellek
        if (!zorla && o != null && System.currentTimeMillis() - o.first < 60_000) return o.second
        val katalog = KatalogTuru.entries.filter { it.yeniYorumlar }.map { it.koleksiyon }.toSet()
        val liste = db.collectionGroup(ALT_KOLEKSIYON).limit(5000).get().await().documents
            .mapNotNull(::donustur).filter { it.koleksiyon in katalog }
        onbellek = System.currentTimeMillis() to liste
        return liste
    }

    companion object {
        const val ALT_KOLEKSIYON = "Degerlendirmeler"
        const val SIKAYETLER = "Sikayetler"

        fun donustur(d: DocumentSnapshot): Degerlendirme? {
            val puan = d.getLong("puan")?.toInt() ?: return null
            val icerik = d.reference.parent.parent
            return Degerlendirme(
                uid = d.getString("uid") ?: d.id,
                ad = d.getString("ad").orEmpty().ifBlank { metin(MR.string.ordu_gezgini) },
                resim = d.getString("resim").orEmpty(),
                metin = d.getString("metin").orEmpty(),
                puan = puan,
                tarihMs = d.tarihMs() ?: System.currentTimeMillis(),
                foto = d.getString("foto").orEmpty(),
                faydali = d.metinListesi("faydali"),
                koleksiyon = icerik?.parent?.id.orEmpty(),
                belgeId = icerik?.id.orEmpty(),
                icerikAdi = d.getString("icerikAdi").orEmpty(),
            )
        }
    }
}
