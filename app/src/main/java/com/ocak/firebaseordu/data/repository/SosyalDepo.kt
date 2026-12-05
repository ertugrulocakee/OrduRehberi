package com.ocak.firebaseordu.data.repository

import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.domain.model.BildirimTuru
import com.ocak.firebaseordu.domain.model.GonderiYorumu
import com.ocak.firebaseordu.domain.model.Mekan
import com.ocak.firebaseordu.domain.model.MekanKategorisi
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await

/**
 * Sosyal ozelliklerin tum Firestore islemleri.
 *
 * Veri yapisi:
 *  - Post/{id}                       : deneyim paylasimi (+ begenenler[], yorumSayisi, mekanAdi)
 *  - Post/{id}/Yorumlar/{id}         : paylasima yazilan yorumlar
 *  - Kullanicilar/{uid}              : ad, resim, takipEdilenler[], takipciler[]
 *  - Kullanicilar/{uid}/Favoriler/{} : kaydedilen mekanlar
 *  - Oteller | Restorantlar | GeziMekanlari | Stations (+ yorum alt koleksiyonlari): mevcut mekanlar
 */
object SosyalDepo {

    private val db get() = FirebaseFirestore.getInstance()
    private val auth get() = FirebaseAuth.getInstance()

    val aktifUid: String? get() = auth.currentUser?.uid

    // ---------------------------------------------------------------- kullanicilar

    /** Giris yapan kullanicinin herkese acik profil kaydini olusturur / gunceller. */
    fun aktifKullaniciyiKaydet() {
        val kullanici = auth.currentUser ?: return
        val veri = hashMapOf<String, Any>(
            "ad" to (kullanici.displayName ?: "Ordu Gezgini"),
            "resim" to (kullanici.photoUrl?.toString() ?: ""),
            "sonGiris" to Timestamp.now(),
        )
        db.collection("Kullanicilar").document(kullanici.uid).set(veri, SetOptions.merge())
    }

    fun kullaniciyiDinle(uid: String, dinleyici: (DocumentSnapshot?) -> Unit): ListenerRegistration =
        db.collection("Kullanicilar").document(uid).addSnapshotListener { snap, _ -> dinleyici(snap) }

    suspend fun takipEt(hedefUid: String, takipEt: Boolean) {
        val benim = aktifUid ?: return
        if (benim == hedefUid) return
        val islem = if (takipEt) FieldValue.arrayUnion(hedefUid) else FieldValue.arrayRemove(hedefUid)
        val islem2 = if (takipEt) FieldValue.arrayUnion(benim) else FieldValue.arrayRemove(benim)
        db.batch()
            .set(db.collection("Kullanicilar").document(benim), mapOf("takipEdilenler" to islem), SetOptions.merge())
            .set(db.collection("Kullanicilar").document(hedefUid), mapOf("takipciler" to islem2), SetOptions.merge())
            .commit().await()
        if (takipEt) BildirimDepo.gonder(hedefUid, BildirimTuru.TAKIP, "", benim)
    }

    // ---------------------------------------------------------------- akis

    fun akisiDinle(
        hata: (Exception) -> Unit,
        dinleyici: (List<AkisGonderisi>) -> Unit,
    ): ListenerRegistration =
        db.collection("Post").orderBy("tarih", Query.Direction.DESCENDING).limit(200)
            .addSnapshotListener { snap, e ->
                if (e != null) hata(e)
                else dinleyici(snap?.documents.orEmpty().map(::gonderiyeDonustur))
            }

    /** Kesfet izgarasi icin son gonderiler (tek seferlik okuma). */
    suspend fun sonGonderiler(limit: Long = 300): List<AkisGonderisi> =
        db.collection("Post").orderBy("tarih", Query.Direction.DESCENDING).limit(limit).get().await()
            .documents.map(::gonderiyeDonustur)

    /** Tek gonderiyi canli dinler; silinirse null gelir. */
    fun gonderiyiDinle(id: String, dinleyici: (AkisGonderisi?) -> Unit): ListenerRegistration =
        db.collection("Post").document(id).addSnapshotListener { snap, _ ->
            dinleyici(snap?.takeIf { it.exists() }?.let(::gonderiyeDonustur))
        }

    suspend fun kullaniciGonderileri(uid: String): List<AkisGonderisi> =
        db.collection("Post").whereEqualTo("uid", uid).get().await()
            .documents.map(::gonderiyeDonustur).sortedByDescending { it.tarihMs }

    @Suppress("UNCHECKED_CAST")
    private fun gonderiyeDonustur(d: DocumentSnapshot) = AkisGonderisi(
        id = d.id,
        uid = d.getString("uid").orEmpty(),
        kullaniciAdi = d.getString("kullaniciadi").orEmpty().ifBlank { "Ordu Gezgini" },
        kullaniciResmi = d.getString("kullaniciresmi").orEmpty(),
        gorselUrl = d.getString("gorselurl").orEmpty(),
        yorum = d.getString("yorum").orEmpty(),
        puan = Hesaplamalar.puaniCoz(d.getString("puan")) ?: 0f,
        tekrarYasamakIster = d.getString("onaykutusu").orEmpty().contains("isterim"),
        deneyimTuru = d.getString("deneyimTuru").orEmpty(),
        mekanAdi = d.getString("mekanAdi").orEmpty(),
        tarihMs = d.getTimestamp("tarih")?.toDate()?.time ?: 0L,
        begenenler = (d.get("begenenler") as? List<String>).orEmpty(),
        yorumSayisi = d.getLong("yorumSayisi") ?: 0L,
    )

    suspend fun begen(gonderiId: String, begen: Boolean) {
        val uid = aktifUid ?: return
        val islem = if (begen) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)
        db.collection("Post").document(gonderiId).update("begenenler", islem).await()
        if (begen) gonderiSahibineBildir(gonderiId, BildirimTuru.BEGENI, "")
    }

    private suspend fun gonderiSahibineBildir(gonderiId: String, tur: BildirimTuru, metin: String) {
        val sahip = runCatching { db.collection("Post").document(gonderiId).get().await().getString("uid") }.getOrNull()
        if (!sahip.isNullOrBlank()) BildirimDepo.gonder(sahip, tur, metin, gonderiId)
    }

    suspend fun gonderiSil(gonderiId: String) {
        db.collection("Post").document(gonderiId).delete().await()
    }

    // ---------------------------------------------------------------- yorumlar

    fun yorumlariDinle(gonderiId: String, dinleyici: (List<GonderiYorumu>) -> Unit): ListenerRegistration =
        db.collection("Post").document(gonderiId).collection("Yorumlar")
            .orderBy("tarih", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                dinleyici(snap?.documents.orEmpty().map { d ->
                    GonderiYorumu(
                        id = d.id,
                        uid = d.getString("uid").orEmpty(),
                        kullaniciAdi = d.getString("kullaniciAdi").orEmpty().ifBlank { "Ordu Gezgini" },
                        kullaniciResmi = d.getString("kullaniciResmi").orEmpty(),
                        metin = d.getString("metin").orEmpty(),
                        tarihMs = d.getTimestamp("tarih")?.toDate()?.time ?: System.currentTimeMillis(),
                    )
                })
            }

    suspend fun yorumEkle(gonderiId: String, metin: String) {
        val kullanici = auth.currentUser ?: throw IllegalStateException("Yorum için giriş yapmalısınız")
        val gonderi = db.collection("Post").document(gonderiId)
        val yorum = gonderi.collection("Yorumlar").document()
        db.batch()
            .set(yorum, hashMapOf(
                "uid" to kullanici.uid,
                "kullaniciAdi" to (kullanici.displayName ?: "Ordu Gezgini"),
                "kullaniciResmi" to (kullanici.photoUrl?.toString() ?: ""),
                "metin" to metin,
                "tarih" to Timestamp.now(),
            ))
            .update(gonderi, "yorumSayisi", FieldValue.increment(1))
            .commit().await()
        gonderiSahibineBildir(gonderiId, BildirimTuru.YORUM, metin.take(60))
    }

    suspend fun yorumSil(gonderiId: String, yorumId: String) {
        val gonderi = db.collection("Post").document(gonderiId)
        db.batch()
            .delete(gonderi.collection("Yorumlar").document(yorumId))
            .update(gonderi, "yorumSayisi", FieldValue.increment(-1))
            .commit().await()
    }

    // ---------------------------------------------------------------- mekanlar

    /** Tum kategorilerdeki mekanlari, yorum puanlariyla birlikte paralel olarak yukler. */
    suspend fun mekanlariYukle(): List<Mekan> = coroutineScope {
        MekanKategorisi.entries.map { kategori ->
            async { kategoriYukle(kategori) }
        }.awaitAll().flatten()
    }

    private suspend fun kategoriYukle(kategori: MekanKategorisi): List<Mekan> = coroutineScope {
        val belgeler = runCatching { db.collection(kategori.koleksiyon).get().await().documents }
            .getOrDefault(emptyList())
        belgeler.map { d ->
            async {
                val puanlar = runCatching {
                    d.reference.collection(kategori.yorumKoleksiyonu).get().await().documents
                        .mapNotNull { Hesaplamalar.puaniCoz(it.getString(kategori.puanAlani)) }
                        .filter { it > 0f }
                }.getOrDefault(emptyList())
                Mekan(
                    id = d.id,
                    ad = d.getString(kategori.adAlani).orEmpty(),
                    gorsel = d.getString(kategori.gorselAlani).orEmpty(),
                    kategori = kategori,
                    enlem = d.getString("latitude")?.toDoubleOrNull(),
                    boylam = d.getString("longitude")?.toDoubleOrNull(),
                    puanlar = puanlar,
                )
            }
        }.awaitAll().filter { it.ad.isNotBlank() }
    }

    // ---------------------------------------------------------------- favoriler

    private fun favoriler(uid: String) = db.collection("Kullanicilar").document(uid).collection("Favoriler")

    fun favorileriDinle(dinleyici: (Set<String>) -> Unit): ListenerRegistration? {
        val uid = aktifUid ?: return null
        return favoriler(uid).addSnapshotListener { snap, _ ->
            dinleyici(snap?.documents.orEmpty().map { it.id }.toSet())
        }
    }

    suspend fun favoriListesi(uid: String): List<Mekan> =
        favoriler(uid).orderBy("tarih", Query.Direction.DESCENDING).get().await().documents.mapNotNull { d ->
            val kategori = runCatching { MekanKategorisi.valueOf(d.getString("kategori").orEmpty()) }.getOrNull()
                ?: return@mapNotNull null
            Mekan(d.getString("mekanId").orEmpty(), d.getString("ad").orEmpty(), d.getString("gorsel").orEmpty(),
                kategori, null, null, emptyList())
        }

    suspend fun favoriDegistir(mekan: Mekan, ekle: Boolean) {
        val uid = aktifUid ?: throw IllegalStateException("Favoriler için giriş yapmalısınız")
        val belge = favoriler(uid).document(mekan.anahtar)
        if (ekle) {
            belge.set(hashMapOf(
                "mekanId" to mekan.id, "ad" to mekan.ad, "gorsel" to mekan.gorsel,
                "kategori" to mekan.kategori.name, "tarih" to Timestamp.now(),
            )).await()
        } else {
            belge.delete().await()
        }
    }
}
