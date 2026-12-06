package com.ocak.ordu.core.testing

import android.net.Uri
import com.ocak.ordu.core.data.konum.KonumSaglayici
import com.ocak.ordu.core.data.repository.EpostaDogrulanmadi
import com.ocak.ordu.core.data.repository.HavaRepository
import com.ocak.ordu.core.data.repository.KatalogRepository
import com.ocak.ordu.core.data.repository.OturumRepository
import com.ocak.ordu.core.data.repository.YarismaRepository
import com.ocak.ordu.core.data.repository.ZiyaretciYorumRepository
import com.ocak.ordu.core.domain.model.DosyaAlani
import com.ocak.ordu.core.domain.model.HavaDurumu
import com.ocak.ordu.core.domain.model.KatalogIcerigi
import com.ocak.ordu.core.domain.model.KatalogOgesi
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.Konum
import com.ocak.ordu.core.domain.model.Kullanici
import com.ocak.ordu.core.domain.model.Sinav
import com.ocak.ordu.core.domain.model.UlasimBilgisi
import com.ocak.ordu.core.domain.model.ZiyaretciYorumTuru
import com.ocak.ordu.core.domain.model.ZiyaretciYorumu
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

/** Bellekte oturum: giris, dogrulanmamis e-posta ve hata durumlari ayarlanabilir; cagrilar kaydedilir. */
class SahteOturumRepository(baslangic: Kullanici? = null) : OturumRepository {
    override val kullanici = MutableStateFlow(baslangic)
    var dogrulanmamis = false
    var hata: Throwable? = null
    val cagrilar = mutableListOf<String>()

    override fun mevcut() = kullanici.value
    override suspend fun girisYap(eposta: String, sifre: String): Kullanici {
        cagrilar += "giris:$eposta"
        hata?.let { throw it }
        if (dogrulanmamis) throw EpostaDogrulanmadi()
        return Kullanici("u1", "Ayşe", "", eposta, true).also { kullanici.value = it }
    }
    override suspend fun kayitOl(ad: String, eposta: String, sifre: String, foto: Uri?) { cagrilar += "kayit:$ad" }
    override suspend fun sifreSifirlamaGonder(eposta: String) { cagrilar += "sifirla" }
    override suspend fun epostaDegistir(yeniEposta: String) { cagrilar += "eposta" }
    override suspend fun sifreDegistir(yeniSifre: String) { cagrilar += "sifre" }
    override suspend fun hesabiSil() { cagrilar += "sil" }
    override suspend fun profiliKaydet() {}
    override fun cikisYap() { cagrilar += "cikis"; kullanici.value = null }

    companion object {
        val AYSE = Kullanici("u1", "Ayşe", "", "ayse@example.com", true)
    }
}

/** Bellekte katalog: icerikler eklenir, degisiklikler canli akislara yansir. */
class SahteKatalogRepository : KatalogRepository {
    val icerikler = MutableStateFlow<List<KatalogIcerigi>>(emptyList())
    val ulasim = MutableStateFlow<List<UlasimBilgisi>>(emptyList())
    val silinenler = mutableListOf<String>()
    var hata: Throwable? = null

    override fun liste(tur: KatalogTuru): Flow<List<KatalogOgesi>> = icerikler.map { l ->
        hata?.let { throw it }
        l.filter { it.tur == tur }.map { KatalogOgesi(it.tur, it.id, it.ad, it.gorsel) }
    }
    override fun icerik(tur: KatalogTuru, id: String): Flow<KatalogIcerigi?> =
        icerikler.map { l -> l.firstOrNull { it.tur == tur && it.id == id } }
    override suspend fun idBul(tur: KatalogTuru, ad: String) = icerikler.value.firstOrNull { it.tur == tur && it.ad == ad }?.id
    override fun ulasimBilgileri(): Flow<List<UlasimBilgisi>> = ulasim
    override suspend fun olustur(tur: KatalogTuru, alanlar: Map<String, Any>, dosyalar: Map<DosyaAlani, Uri>) = "yeni"
    override suspend fun sil(tur: KatalogTuru, id: String) {
        hata?.let { throw it }
        silinenler += id
        icerikler.value = icerikler.value.filterNot { it.tur == tur && it.id == id }
    }
    override suspend fun ulasimKaydet(id: String?, yazi: String, gorsel: Uri?) {
        ulasim.value = listOf(UlasimBilgisi(id ?: "yeni", gorsel?.toString().orEmpty(), yazi))
    }
}

/** Bellekte ziyaretci yorumlari. */
class SahteZiyaretciYorumRepository : ZiyaretciYorumRepository {
    val yorumlar = MutableStateFlow<List<Pair<String, ZiyaretciYorumu>>>(emptyList())
    val eklenenler = mutableListOf<Triple<String, String, Float>>()

    override fun yorumlar(tur: ZiyaretciYorumTuru, belgeId: String) =
        yorumlar.map { l -> l.filter { it.first == belgeId }.map { it.second } }
    override suspend fun ekle(tur: ZiyaretciYorumTuru, belgeId: String, metin: String, puan: Float) {
        eklenenler += Triple(belgeId, metin, puan)
    }
    override suspend fun sil(tur: ZiyaretciYorumTuru, belgeId: String, yorumId: String) {
        yorumlar.value = yorumlar.value.filterNot { it.first == belgeId && it.second.id == yorumId }
    }
}

/** Sinav akisi elle verilir; kaydedilenler tutulur. */
class SahteYarismaRepository(sinav: Sinav? = null) : YarismaRepository {
    val sinav = MutableStateFlow(sinav)
    val kaydedilenler = mutableListOf<Sinav>()
    override fun sinav(): Flow<Sinav> = this.sinav.filterNotNull()
    override suspend fun kaydet(sinav: Sinav) { kaydedilenler += sinav; this.sinav.value = sinav }
}

/** Sabit hava durumu ya da hata dondurur. */
class SahteHavaRepository(var sonuc: Result<HavaDurumu>) : HavaRepository {
    var cagri = 0
    override suspend fun orduHavasi(): HavaDurumu { cagri++; return sonuc.getOrThrow() }
}

/** Konum servisi yerine sabit konum ve adres. */
class SahteKonumSaglayici(var konum: Konum? = Konum(40.98, 37.88), var adres: String? = "Altınordu, Ordu") : KonumSaglayici {
    override suspend fun simdikiKonum(yuksekHassasiyet: Boolean) = konum
    override suspend fun adres(konum: Konum) = adres
}

/** Sabit rota ya da hata; istenen uc noktalar kaydedilir. */
class SahteRotaRepository(var sonuc: Result<List<Konum>> = Result.success(emptyList())) : com.ocak.ordu.core.data.repository.RotaRepository {
    val istekler = mutableListOf<Pair<Konum, Konum>>()
    override suspend fun rota(baslangic: Konum, varis: Konum): List<Konum> {
        istekler += baslangic to varis
        return sonuc.getOrThrow()
    }
}
