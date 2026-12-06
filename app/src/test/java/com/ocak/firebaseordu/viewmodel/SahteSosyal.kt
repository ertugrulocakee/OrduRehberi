package com.ocak.firebaseordu.viewmodel

import android.net.Uri
import com.ocak.firebaseordu.data.repository.HikayeRepository
import com.ocak.firebaseordu.data.repository.SosyalRepository
import com.ocak.firebaseordu.data.repository.YeniGonderi
import com.ocak.firebaseordu.domain.Hikaye
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.domain.model.GonderiYorumu
import com.ocak.firebaseordu.domain.model.KullaniciProfili
import com.ocak.firebaseordu.domain.model.Mekan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** Bellekte sosyal veri: akis, profiller, mekanlar ve favoriler; cagrilar kaydedilir. */
class SahteSosyalRepository : SosyalRepository {
    val gonderiler = MutableStateFlow<List<AkisGonderisi>>(emptyList())
    val profiller = MutableStateFlow<Map<String, KullaniciProfili>>(emptyMap())
    var mekanlar: List<Mekan> = emptyList()
    val favoriler = MutableStateFlow<Set<String>>(emptySet())
    val cagrilar = mutableListOf<String>()

    override fun profil(uid: String): Flow<KullaniciProfili?> = profiller.map { it[uid] }
    override suspend fun takipEt(hedefUid: String, takipEt: Boolean) { cagrilar += "takip:$hedefUid:$takipEt" }
    override fun akis(): Flow<List<AkisGonderisi>> = gonderiler
    override fun gonderi(id: String) = gonderiler.map { l -> l.firstOrNull { it.id == id } }
    override suspend fun sonGonderiler(limit: Long) = gonderiler.value
    override suspend fun kullaniciGonderileri(uid: String) = gonderiler.value.filter { it.uid == uid }
    override suspend fun paylas(yeni: YeniGonderi) { cagrilar += "paylas" }
    override suspend fun begen(gonderiId: String, begen: Boolean) { cagrilar += "begen:$gonderiId:$begen" }
    override suspend fun gonderiSil(gonderiId: String) {
        cagrilar += "sil:$gonderiId"
        gonderiler.value = gonderiler.value.filterNot { it.id == gonderiId }
    }
    override fun yorumlar(gonderiId: String): Flow<List<GonderiYorumu>> = flowOf(emptyList())
    override suspend fun yorumEkle(gonderiId: String, metin: String) { cagrilar += "yorum:$gonderiId" }
    override suspend fun yorumSil(gonderiId: String, yorumId: String) {}
    override suspend fun mekanlariYukle() = mekanlar
    override fun favoriAnahtarlari(): Flow<Set<String>> = favoriler
    override suspend fun favoriListesi(uid: String) = mekanlar.filter { it.anahtar in favoriler.value }
    override suspend fun favoriDegistir(mekan: Mekan, ekle: Boolean) {
        favoriler.value = if (ekle) favoriler.value + mekan.anahtar else favoriler.value - mekan.anahtar
    }
}

class SahteHikayeRepository : HikayeRepository {
    val hikayeler = MutableStateFlow<List<Hikaye>>(emptyList())
    override fun hikayeler(): Flow<List<Hikaye>> = hikayeler
    override suspend fun aktifler() = hikayeler.value
    override suspend fun ekle(gorsel: Uri, metin: String) {}
    override suspend fun gordum(h: Hikaye) {}
    override suspend fun sil(h: Hikaye) {}
}

fun gonderi(id: String, uid: String, tur: String = "Otel") = AkisGonderisi(
    id = id, uid = uid, kullaniciAdi = uid, kullaniciResmi = "", gorselUrl = "", yorum = "Harika",
    puan = 5f, tekrarYasamakIster = false, deneyimTuru = tur, mekanAdi = "", tarihMs = 1L,
    begenenler = emptyList(), yorumSayisi = 0,
)

/** Degerlendirmeler bellekte; profil istatistikleri icin yeterli. */
class SahteDegerlendirmeRepository : com.ocak.firebaseordu.data.repository.DegerlendirmeRepository {
    var hepsi: List<com.ocak.firebaseordu.domain.Degerlendirme> = emptyList()
    override fun degerlendirmeler(koleksiyon: String, belgeId: String) = flowOf(hepsi)
    override suspend fun belgeIdBul(koleksiyon: String, adAlani: String, ad: String): String? = null
    override suspend fun kaydet(koleksiyon: String, belgeId: String, puan: Int, metin: String, icerikAdi: String, foto: String?) {}
    override suspend fun sil(koleksiyon: String, belgeId: String, uid: String) {}
    override suspend fun faydaliDegistir(d: com.ocak.firebaseordu.domain.Degerlendirme, faydali: Boolean) {}
    override suspend fun sikayetEt(d: com.ocak.firebaseordu.domain.Degerlendirme, sebep: String) {}
    override suspend fun fotoYukle(uri: Uri) = ""
    override suspend fun tumu(zorla: Boolean) = hepsi
}
