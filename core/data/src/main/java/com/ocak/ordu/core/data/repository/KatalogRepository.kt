package com.ocak.ordu.core.data.repository

import com.ocak.ordu.core.domain.model.DosyaAlani
import com.ocak.ordu.core.data.firebase.anlik
import com.ocak.ordu.core.data.medya.GorselDeposu
import com.ocak.ordu.core.domain.model.Etkinlik
import com.ocak.ordu.core.domain.model.GeziMekani
import com.ocak.ordu.core.domain.model.Hayvan
import com.ocak.ordu.core.domain.model.Istasyon
import com.ocak.ordu.core.domain.model.KatalogIcerigi
import com.ocak.ordu.core.domain.model.KatalogOgesi
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.Konum
import com.ocak.ordu.core.domain.model.Medya
import com.ocak.ordu.core.domain.model.Muzik
import com.ocak.ordu.core.domain.model.Okul
import com.ocak.ordu.core.domain.model.Otel
import com.ocak.ordu.core.domain.model.Restoran
import com.ocak.ordu.core.domain.model.Sanayi
import com.ocak.ordu.core.domain.model.Spor
import com.ocak.ordu.core.domain.model.TarimUrunu
import com.ocak.ordu.core.domain.model.UlasimBilgisi
import com.ocak.ordu.core.domain.model.Yemek
import com.ocak.ordu.core.domain.model.Yetkili

import com.google.firebase.firestore.DocumentSnapshot
import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/** Rehber iceriklerinin (yemek, turku, otel, gezi yeri...) okunmasi ve yonetimi. */
interface KatalogRepository {
    /** Turun tum kayitlari, canli. */
    fun liste(tur: KatalogTuru): Flow<List<KatalogOgesi>>

    /** Tek icerik, canli; silinirse null. */
    fun icerik(tur: KatalogTuru, id: String): Flow<KatalogIcerigi?>

    /** Eski baglantilar icerigi adiyla acar: adin belge kimligini bulur. */
    suspend fun idBul(tur: KatalogTuru, ad: String): String?

    fun ulasimBilgileri(): Flow<List<UlasimBilgisi>>

    /** Dosyalari yukleyip adreslerini alanlara ekler, yeni belgeyi olusturur; belge kimligini dondurur. */
    suspend fun olustur(tur: KatalogTuru, alanlar: Map<String, Any>, dosyalar: Map<DosyaAlani, Uri>): String

    suspend fun sil(tur: KatalogTuru, id: String)

    /** Ulasim sayfasindaki yazi; yeni gorsel secildiyse o da degisir. [id] yoksa yeni kart olusur. */
    suspend fun ulasimKaydet(id: String?, yazi: String, gorsel: Uri?)
}

@Singleton
class FirebaseKatalogRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val dosyalar: GorselDeposu,
) : KatalogRepository {

    private suspend fun yukle(d: DosyaAlani, uri: Uri): String {
        val yol = "${d.klasor}/${UUID.randomUUID()}" + if (d.gorsel) ".jpg" else ""
        return if (d.gorsel) dosyalar.yukle(uri, yol) else dosyalar.dosyaYukle(uri, yol)
    }

    override suspend fun olustur(tur: KatalogTuru, alanlar: Map<String, Any>, dosyalar: Map<DosyaAlani, Uri>): String {
        val adresler = dosyalar.map { (d, uri) -> d.alan to yukle(d, uri) }.toMap()
        return db.collection(tur.koleksiyon).add(alanlar + adresler).await().id
    }

    override suspend fun sil(tur: KatalogTuru, id: String) {
        db.collection(tur.koleksiyon).document(id).delete().await()
    }

    override suspend fun ulasimKaydet(id: String?, yazi: String, gorsel: Uri?) {
        val veri = buildMap<String, Any> {
            put("ulasimyazisi", yazi)
            if (gorsel != null) put("ulasimgorseli", yukle(DosyaAlani("ulasimgorseli", "ulasimgorseli"), gorsel))
        }
        if (id == null) db.collection("Ulasim").add(veri).await()
        else db.collection("Ulasim").document(id).set(veri, SetOptions.merge()).await()
    }

    override fun liste(tur: KatalogTuru): Flow<List<KatalogOgesi>> =
        db.collection(tur.koleksiyon).anlik().map { s ->
            s.documents.map { d ->
                KatalogOgesi(tur, d.id, d.m(tur.adAlani), if (tur.gorselAlani.isEmpty()) "" else d.m(tur.gorselAlani))
            }.filter { it.ad.isNotBlank() }
        }

    override fun icerik(tur: KatalogTuru, id: String): Flow<KatalogIcerigi?> =
        db.collection(tur.koleksiyon).document(id).anlik().map { d -> if (d.exists()) esle(tur, d) else null }

    override suspend fun idBul(tur: KatalogTuru, ad: String): String? =
        db.collection(tur.koleksiyon).whereEqualTo(tur.adAlani, ad).limit(1).get().await().documents.firstOrNull()?.id

    override fun ulasimBilgileri(): Flow<List<UlasimBilgisi>> =
        db.collection("Ulasim").anlik().map { s ->
            s.documents.map { UlasimBilgisi(it.id, it.m("ulasimgorseli"), it.m("ulasimyazisi")) }
        }

    companion object {
        private fun DocumentSnapshot.m(alan: String) = getString(alan).orEmpty()

        private fun DocumentSnapshot.konum(): Konum? {
            val e = getString("latitude")?.replace(',', '.')?.toDoubleOrNull() ?: return null
            val b = getString("longitude")?.replace(',', '.')?.toDoubleOrNull() ?: return null
            return Konum(e, b)
        }

        private val OTEL_OLANAKLARI = listOf("otelhavuz", "otelspamasaj", "otelsporsalonu", "otelsauna", "otelwifi",
            "otelcamasirhane", "otelrestorant", "otelbar", "otelacikbufekahvalti", "otelpark", "oteltoplantiodasi",
            "otelcocuk", "otelevcilhayvan")
        private val RESTORAN_OLANAKLARI = listOf("icmekan", "dismekan", "yerindeservis", "paketservis", "gelal",
            "sigaraalani", "cocukalani", "wifi")
        val GUNLER = listOf("pazartesi", "sali", "carsamba", "persembe", "cuma", "cumartesi", "pazar")

        /** Firestore belgesini turun tipli modeline cevirir. */
        fun esle(tur: KatalogTuru, d: DocumentSnapshot): KatalogIcerigi {
            val id = d.id
            val ad = d.m(tur.adAlani)
            val gorsel = if (tur.gorselAlani.isEmpty()) "" else d.m(tur.gorselAlani)
            return when (tur) {
                KatalogTuru.YEMEK -> Yemek(id, ad, gorsel, d.m("yemekturu"), d.m("yemekmalzemesi"), d.m("yemektarifi"))
                KatalogTuru.MUZIK -> Muzik(id, ad, d.m("muzikturu"), d.m("muzikseslendiren"), d.m("muzikdosyasi"))
                KatalogTuru.ETKINLIK -> Etkinlik(id, ad, gorsel, d.m("etkinlikalani"), d.m("etkinlikbaslangic"),
                    d.m("etkinlikbitis"), d.m("etkinlikaciklama"), d.konum())
                KatalogTuru.TARIM -> TarimUrunu(id, ad, gorsel, d.m("tarimurunubakimi"))
                KatalogTuru.HAYVAN -> Hayvan(id, ad, gorsel, d.m("hayvanbakimi"))
                KatalogTuru.MEDYA -> Medya(id, ad, gorsel, d.m("medyaturu"), d.m("medyafrekans"), d.m("medyaaciklama"), d.m("medyaweb"))
                KatalogTuru.SPOR -> Spor(id, ad, gorsel, d.m("sporturu"), d.m("sporAlani"), d.m("sporAciklama"))
                KatalogTuru.YETKILI -> Yetkili(id, ad, gorsel, d.m("yetkiliuniversite"), d.m("yetkilibolum"),
                    d.m("yetkilimemleket"), d.m("yetkilimakam"), d.m("yetkilidogumtarihi"), d.m("yetkiligorevbaslangic"),
                    d.m("yetkiliaciklama"))
                KatalogTuru.SANAYI -> Sanayi(id, ad, gorsel, d.m("sanayialani"), d.m("sanayiaciklama"), d.m("sanayitelefon"),
                    d.m("sanayiWeb"), d.konum())
                KatalogTuru.OKUL -> Okul(id, ad, gorsel, d.m("okulseviyesi"), d.m("okulturu"), d.m("okulaciklama"),
                    d.m("okultelefon"), d.m("okulweb"), d.konum())
                KatalogTuru.OTEL -> Otel(id, ad, gorsel, d.m("otelYildizSayisi"), d.m("otelAciklama"), d.m("otelTelefon"),
                    d.m("otelWeb"), d.konum(), OTEL_OLANAKLARI.associateWith { d.m(it) })
                KatalogTuru.RESTORAN -> Restoran(id, ad, gorsel, d.m("restorantTipi"), d.m("menuGorseli"),
                    d.m("restorantTelefonu"), d.m("ortalamaTutar"), d.konum(),
                    RESTORAN_OLANAKLARI.associateWith { d.m(it) }, GUNLER.associateWith { d.m(it) })
                KatalogTuru.MEKAN -> GeziMekani(id, ad, gorsel, d.m("mekanTipi"), d.m("mekanAciklama"), d.konum())
                KatalogTuru.ISTASYON -> Istasyon(id, ad, gorsel, d.m("istasyonTipi"), d.m("stationkapasite"),
                    d.m("faaliyettarihi"), d.m("istasyonTelefonu"), d.m("istasyonWeb"), d.konum())
            }
        }
    }
}
