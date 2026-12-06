package com.ocak.adminapp.data.repository

import com.ocak.adminapp.domain.model.Deneyim
import com.ocak.ordu.core.data.firebase.anlik
import com.ocak.ordu.core.data.firebase.tarihMs
import com.ocak.ordu.core.data.medya.GorselDeposu
import com.ocak.ordu.core.data.repository.OturumGerekli
import com.ocak.ordu.core.data.repository.OturumRepository

import android.net.Uri
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** Ziyaretci deneyimlerinin (Post) listelenmesi, silinmesi ve yonetici adina paylasilmasi. */
interface DeneyimRepository {
    /** [deneyimTuru] null ise tumu; en yeni ustte, canli. */
    fun deneyimler(deneyimTuru: String?): Flow<List<Deneyim>>
    suspend fun sil(id: String)
    suspend fun paylas(deneyimTuru: String, puan: Float, yorum: String, tekrarYasar: Boolean, gorsel: Uri)
}

@Singleton
class FirebaseDeneyimRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val oturum: OturumRepository,
    private val gorseller: GorselDeposu,
) : DeneyimRepository {

    override fun deneyimler(deneyimTuru: String?): Flow<List<Deneyim>> {
        val temel = db.collection(KOLEKSIYON)
        val sorgu = if (deneyimTuru == null) temel else temel.whereEqualTo("deneyimTuru", deneyimTuru)
        return sorgu.orderBy("tarih", Query.Direction.DESCENDING).anlik().map { s ->
            s.documents.map { d ->
                Deneyim(
                    id = d.id,
                    uid = d.getString("uid").orEmpty(),
                    kullaniciAdi = d.getString("kullaniciadi").orEmpty(),
                    kullaniciResmi = d.getString("kullaniciresmi").orEmpty(),
                    gorselUrl = d.getString("gorselurl").orEmpty(),
                    yorum = d.getString("yorum").orEmpty(),
                    puan = d.getString("puan").orEmpty(),
                    onay = d.getString("onaykutusu").orEmpty(),
                    deneyimTuru = d.getString("deneyimTuru").orEmpty(),
                    tarihMs = d.tarihMs() ?: 0L,
                )
            }
        }
    }

    override suspend fun sil(id: String) {
        db.collection(KOLEKSIYON).document(id).delete().await()
    }

    override suspend fun paylas(deneyimTuru: String, puan: Float, yorum: String, tekrarYasar: Boolean, gorsel: Uri) {
        val k = oturum.mevcut() ?: throw OturumGerekli("Paylaşmak için giriş yapın")
        val adres = gorseller.yukle(gorsel, "images/${UUID.randomUUID()}.jpg")
        db.collection(KOLEKSIYON).add(hashMapOf(
            "gorselurl" to adres,
            "tarih" to Timestamp.now(),
            "puan" to puan.toString(),
            "yorum" to yorum.trim(),
            "kullaniciadi" to k.ad,
            "kullaniciresmi" to k.resim,
            "onaykutusu" to if (tekrarYasar) "Bu deneyimi tekrar yaşamak isterim." else "Bu deneyimi tekrar yaşamak istemem.",
            "uid" to k.uid,
            "deneyimTuru" to deneyimTuru,
        )).await()
    }

    private companion object { const val KOLEKSIYON = "Post" }
}
