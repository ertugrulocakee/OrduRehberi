package com.ocak.firebaseordu.data.repository

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.domain.model.BildirimTuru
import com.ocak.firebaseordu.domain.model.GonderiYorumu
import com.ocak.firebaseordu.domain.model.KullaniciProfili
import com.ocak.firebaseordu.domain.model.Mekan
import com.ocak.firebaseordu.domain.model.MekanKategorisi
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
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sosyal ozellikler:
 *  - Post/{id}                       : deneyim paylasimi (+ begenenler[], yorumSayisi, mekanAdi)
 *  - Post/{id}/Yorumlar/{id}         : paylasima yazilan yorumlar
 *  - Kullanicilar/{uid}              : ad, resim, takipEdilenler[], takipciler[]
 *  - Kullanicilar/{uid}/Favoriler/{} : kaydedilen mekanlar
 */
interface SosyalRepository {
    fun profil(uid: String): Flow<KullaniciProfili?>
    suspend fun takipEt(hedefUid: String, takipEt: Boolean)

    fun akis(): Flow<List<AkisGonderisi>>
    fun gonderi(id: String): Flow<AkisGonderisi?>
    suspend fun sonGonderiler(limit: Long = 300): List<AkisGonderisi>
    suspend fun kullaniciGonderileri(uid: String): List<AkisGonderisi>
    suspend fun paylas(yeni: YeniGonderi)
    suspend fun begen(gonderiId: String, begen: Boolean)
    suspend fun gonderiSil(gonderiId: String)

    fun yorumlar(gonderiId: String): Flow<List<GonderiYorumu>>
    suspend fun yorumEkle(gonderiId: String, metin: String)
    suspend fun yorumSil(gonderiId: String, yorumId: String)

    suspend fun mekanlariYukle(): List<Mekan>
    /** Giris yapan kullanicinin favori mekan anahtarlari, canli. */
    fun favoriAnahtarlari(): Flow<Set<String>>
    suspend fun favoriListesi(uid: String): List<Mekan>
    suspend fun favoriDegistir(mekan: Mekan, ekle: Boolean)
}

data class YeniGonderi(
    val gorsel: Uri,
    val yorum: String,
    val puan: Float,
    val tekrarYasamakIster: Boolean,
    val deneyimTuru: String,
    val mekanAdi: String,
)

@Singleton
class FirebaseSosyalRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val oturum: OturumRepository,
    private val bildirimler: BildirimRepository,
    private val gorseller: GorselDeposu,
) : SosyalRepository {

    private val gonderiler get() = db.collection("Post")
    private fun kullanici(uid: String) = db.collection("Kullanicilar").document(uid)

    // ---------------------------------------------------------------- kullanicilar

    override fun profil(uid: String): Flow<KullaniciProfili?> = kullanici(uid).anlik().map { d ->
        if (!d.exists()) null else KullaniciProfili(
            uid = uid,
            ad = d.getString("ad").orEmpty().ifBlank { metin(MR.string.ordu_gezgini) },
            resim = d.getString("resim").orEmpty(),
            takipciler = d.metinListesi("takipciler"),
            takipEdilenler = d.metinListesi("takipEdilenler"),
        )
    }

    override suspend fun takipEt(hedefUid: String, takipEt: Boolean) {
        val benim = oturum.aktifUid ?: throw OturumGerekli(metin(MR.string.takip_etmek_icin_giris_yapmalisiniz))
        if (benim == hedefUid) return
        val islem = if (takipEt) FieldValue.arrayUnion(hedefUid) else FieldValue.arrayRemove(hedefUid)
        val islem2 = if (takipEt) FieldValue.arrayUnion(benim) else FieldValue.arrayRemove(benim)
        db.batch()
            .set(kullanici(benim), mapOf("takipEdilenler" to islem), SetOptions.merge())
            .set(kullanici(hedefUid), mapOf("takipciler" to islem2), SetOptions.merge())
            .commit().await()
        if (takipEt) bildirimler.gonder(hedefUid, BildirimTuru.TAKIP, "", benim)
    }

    // ---------------------------------------------------------------- gonderiler

    override fun akis(): Flow<List<AkisGonderisi>> =
        gonderiler.orderBy("tarih", Query.Direction.DESCENDING).limit(200).anlik().map { s -> s.documents.map(::donustur) }

    override fun gonderi(id: String): Flow<AkisGonderisi?> =
        gonderiler.document(id).anlik().map { d -> if (d.exists()) donustur(d) else null }

    override suspend fun sonGonderiler(limit: Long): List<AkisGonderisi> =
        gonderiler.orderBy("tarih", Query.Direction.DESCENDING).limit(limit).get().await().documents.map(::donustur)

    override suspend fun kullaniciGonderileri(uid: String): List<AkisGonderisi> =
        gonderiler.whereEqualTo("uid", uid).get().await().documents.map(::donustur).sortedByDescending { it.tarihMs }

    override suspend fun paylas(yeni: YeniGonderi) {
        val k = oturum.mevcut() ?: throw OturumGerekli(metin(MR.string.paylasmak_icin_giris_yapmalisiniz))
        val adres = gorseller.yukle(yeni.gorsel, GorselDeposu.kullaniciYolu(k.uid, "${UUID.randomUUID()}.jpg"))
        gonderiler.add(hashMapOf<String, Any>(
            "gorselurl" to adres,
            "tarih" to Timestamp.now(),
            "puan" to yeni.puan.toString(),
            "yorum" to yeni.yorum.trim(),
            "kullaniciadi" to k.ad,
            "kullaniciresmi" to k.resim,
            "onaykutusu" to if (yeni.tekrarYasamakIster) "Bu deneyimi tekrar yaşamak isterim." else "Bu deneyimi tekrar yaşamak istemem.",
            "uid" to k.uid,
            "deneyimTuru" to yeni.deneyimTuru,
            "mekanAdi" to yeni.mekanAdi.trim(),
            "begenenler" to emptyList<String>(),
            "yorumSayisi" to 0L,
        )).await()
    }

    override suspend fun begen(gonderiId: String, begen: Boolean) {
        val uid = oturum.aktifUid ?: throw OturumGerekli(metin(MR.string.begenmek_icin_giris_yapmalisiniz))
        val islem = if (begen) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)
        gonderiler.document(gonderiId).update("begenenler", islem).await()
        if (begen) sahibineBildir(gonderiId, BildirimTuru.BEGENI, "")
    }

    private suspend fun sahibineBildir(gonderiId: String, tur: BildirimTuru, metin: String) {
        val sahip = runCatching { gonderiler.document(gonderiId).get().await().getString("uid") }.getOrNull()
        if (!sahip.isNullOrBlank()) bildirimler.gonder(sahip, tur, metin, gonderiId)
    }

    override suspend fun gonderiSil(gonderiId: String) {
        gonderiler.document(gonderiId).delete().await()
    }

    // ---------------------------------------------------------------- yorumlar

    override fun yorumlar(gonderiId: String): Flow<List<GonderiYorumu>> =
        gonderiler.document(gonderiId).collection("Yorumlar").orderBy("tarih", Query.Direction.ASCENDING).anlik()
            .map { s ->
                s.documents.map { d ->
                    GonderiYorumu(
                        id = d.id,
                        uid = d.getString("uid").orEmpty(),
                        kullaniciAdi = d.getString("kullaniciAdi").orEmpty().ifBlank { metin(MR.string.ordu_gezgini) },
                        kullaniciResmi = d.getString("kullaniciResmi").orEmpty(),
                        metin = d.getString("metin").orEmpty(),
                        tarihMs = d.tarihMs() ?: System.currentTimeMillis(),
                    )
                }
            }

    override suspend fun yorumEkle(gonderiId: String, metin: String) {
        val k = oturum.mevcut() ?: throw OturumGerekli(metin(MR.string.yorum_icin_giris_yapmalisiniz))
        val gonderi = gonderiler.document(gonderiId)
        db.batch()
            .set(gonderi.collection("Yorumlar").document(), hashMapOf(
                "uid" to k.uid,
                "kullaniciAdi" to k.ad,
                "kullaniciResmi" to k.resim,
                "metin" to metin,
                "tarih" to Timestamp.now(),
            ))
            .update(gonderi, "yorumSayisi", FieldValue.increment(1))
            .commit().await()
        sahibineBildir(gonderiId, BildirimTuru.YORUM, metin.take(60))
    }

    override suspend fun yorumSil(gonderiId: String, yorumId: String) {
        val gonderi = gonderiler.document(gonderiId)
        db.batch()
            .delete(gonderi.collection("Yorumlar").document(yorumId))
            .update(gonderi, "yorumSayisi", FieldValue.increment(-1))
            .commit().await()
    }

    // ---------------------------------------------------------------- mekanlar ve favoriler

    override suspend fun mekanlariYukle(): List<Mekan> = coroutineScope {
        MekanKategorisi.entries.map { async { kategoriYukle(it) } }.awaitAll().flatten()
    }

    /**
     * Mekanlar puan ozetiyle birlikte okunur: sunucu (functions/index.js) her yorumda mekan belgesindeki
     * puanSayisi + puanToplami alanlarini gunceller. Ozeti henuz olmayan (sunucu kurulmadan once eklenmis)
     * mekanlarin yorumlari eskisi gibi tek tek okunur.
     */
    private suspend fun kategoriYukle(kategori: MekanKategorisi): List<Mekan> = coroutineScope {
        val belgeler = runCatching { db.collection(kategori.koleksiyon).get().await().documents }.getOrDefault(emptyList())
        belgeler.map { d ->
            async {
                val sayi = d.getLong("puanSayisi")
                val (yorumSayisi, toplam) = if (sayi != null) {
                    sayi.toInt() to (d.getDouble("puanToplami") ?: 0.0).toFloat()
                } else {
                    val puanlar = runCatching {
                        d.reference.collection(kategori.yorumKoleksiyonu).get().await().documents
                            .mapNotNull { Hesaplamalar.puaniCoz(it.getString(kategori.puanAlani)) }
                            .filter { it > 0f }
                    }.getOrDefault(emptyList())
                    puanlar.size to puanlar.sum()
                }
                Mekan(
                    id = d.id,
                    ad = d.getString(kategori.adAlani).orEmpty(),
                    gorsel = d.getString(kategori.gorselAlani).orEmpty(),
                    kategori = kategori,
                    enlem = d.getString("latitude")?.toDoubleOrNull(),
                    boylam = d.getString("longitude")?.toDoubleOrNull(),
                    yorumSayisi = yorumSayisi,
                    puanToplami = toplam,
                )
            }
        }.awaitAll().filter { it.ad.isNotBlank() }
    }

    private fun favoriler(uid: String) = kullanici(uid).collection("Favoriler")

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun favoriAnahtarlari(): Flow<Set<String>> = oturum.kullanici.flatMapLatest { k ->
        if (k == null) flowOf(emptySet()) else favoriler(k.uid).anlik().map { s -> s.documents.map { it.id }.toSet() }
    }

    override suspend fun favoriListesi(uid: String): List<Mekan> =
        favoriler(uid).orderBy("tarih", Query.Direction.DESCENDING).get().await().documents.mapNotNull { d ->
            val kategori = runCatching { MekanKategorisi.valueOf(d.getString("kategori").orEmpty()) }.getOrNull()
                ?: return@mapNotNull null
            Mekan(d.getString("mekanId").orEmpty(), d.getString("ad").orEmpty(), d.getString("gorsel").orEmpty(),
                kategori, null, null, 0, 0f)
        }

    override suspend fun favoriDegistir(mekan: Mekan, ekle: Boolean) {
        val uid = oturum.aktifUid ?: throw OturumGerekli(metin(MR.string.favoriler_icin_giris_yapmalisiniz))
        val belge = favoriler(uid).document(mekan.anahtar)
        if (ekle) belge.set(hashMapOf(
            "mekanId" to mekan.id, "ad" to mekan.ad, "gorsel" to mekan.gorsel,
            "kategori" to mekan.kategori.name, "tarih" to Timestamp.now(),
        )).await()
        else belge.delete().await()
    }

    companion object {
        fun donustur(d: DocumentSnapshot) = AkisGonderisi(
            id = d.id,
            uid = d.getString("uid").orEmpty(),
            kullaniciAdi = d.getString("kullaniciadi").orEmpty().ifBlank { metin(MR.string.ordu_gezgini) },
            kullaniciResmi = d.getString("kullaniciresmi").orEmpty(),
            gorselUrl = d.getString("gorselurl").orEmpty(),
            yorum = d.getString("yorum").orEmpty(),
            puan = Hesaplamalar.puaniCoz(d.getString("puan")) ?: 0f,
            tekrarYasamakIster = d.getString("onaykutusu").orEmpty().contains("isterim"),
            deneyimTuru = d.getString("deneyimTuru").orEmpty(),
            mekanAdi = d.getString("mekanAdi").orEmpty(),
            tarihMs = d.tarihMs() ?: 0L,
            begenenler = d.metinListesi("begenenler"),
            yorumSayisi = d.getLong("yorumSayisi") ?: 0L,
        )
    }
}
