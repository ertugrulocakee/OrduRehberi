package com.ocak.firebaseordu.ui.degerlendirme

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.data.repository.DegerlendirmeRepository
import com.ocak.firebaseordu.domain.Degerlendirme
import com.ocak.firebaseordu.domain.DegerlendirmeOzeti
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.ordu.core.data.repository.OturumRepository
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.TemelViewModel
import com.ocak.ordu.core.ui.kullaniciMesaji

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

sealed interface YorumOlayi {
    data class Mesaj(val metin: String) : YorumOlayi
    data object GirisGerekli : YorumOlayi
    /** Kendi yorumu silindi: form temizlenmeli. */
    data object Silindi : YorumOlayi
}

/**
 * Yorum listelerinin ortak eylemleri: "faydali" oyu (iyimser guncelleme ile) ve sikayet.
 * Bekleyen oylar sunucu cevabi gelene kadar listeye uygulanir.
 */
abstract class DegerlendirmeEylemViewModel(
    protected val repo: DegerlendirmeRepository,
    protected val oturum: OturumRepository,
) : TemelViewModel<YorumOlayi>() {

    val benimUid: String? get() = oturum.aktifUid
    protected val bekleyen = MutableStateFlow<Map<String, Degerlendirme>>(emptyMap())

    private fun Degerlendirme.anahtar() = "${koleksiyon}/${belgeId}/$uid"
    protected fun List<Degerlendirme>.bekleyenleUygula(b: Map<String, Degerlendirme>) =
        if (b.isEmpty()) this else map { b[it.anahtar()] ?: it }

    fun faydaliDegistir(d: Degerlendirme, faydali: Boolean) {
        val uid = benimUid ?: return olay(YorumOlayi.Mesaj(metin(MR.string.oy_vermek_icin_giris_yapin)))
        val k = d.anahtar()
        bekleyen.update { it + (k to d.copy(faydali = if (faydali) d.faydali + uid else d.faydali - uid)) }
        calistir {
            try { repo.faydaliDegistir(d, faydali) } catch (e: CancellationException) { throw e } catch (e: Exception) {
                bekleyen.update { it - k }
                olay(YorumOlayi.Mesaj(metin(MR.string.oy_kaydedilemedi)))
            }
        }
    }

    fun sikayetEt(d: Degerlendirme, sebep: String) {
        if (benimUid == null) return olay(YorumOlayi.Mesaj(metin(MR.string.sikayet_icin_giris_yapin)))
        calistir({ YorumOlayi.Mesaj(metin(MR.string.sikayet_gonderilemedi)) }) {
            repo.sikayetEt(d, sebep)
            olay(YorumOlayi.Mesaj(metin(MR.string.tesekkurler_yorum_incelenecek)))
        }
    }
}

/* ---------------- Detay ekranlarindaki "Yorumlar ve Puanlar" bolumu ---------------- */

data class YorumFormu(
    val gonderiliyor: Boolean = false,
    val fotoYukleniyor: Boolean = false,
    val secilenFoto: Uri? = null,
    val fotoKaldirildi: Boolean = false,
)

data class YorumBolumuDurumu(
    val yukleniyor: Boolean = true,
    val girisli: Boolean = false,
    val ozet: DegerlendirmeOzeti = DegerlendirmeOzeti.BOS,
    val sonYorumlar: List<Degerlendirme> = emptyList(),
    val toplam: Int = 0,
    val benimki: Degerlendirme? = null,
    val form: YorumFormu = YorumFormu(),
    val hata: String? = null,
) {
    /** Onizlemede gosterilecek foto: yeni secilen (Uri) ya da kayitli adres. */
    val kayitliFoto: String? get() = benimki?.foto?.takeIf { it.isNotBlank() && !form.fotoKaldirildi && form.secilenFoto == null }
    val fotoVar get() = form.secilenFoto != null || kayitliFoto != null
    val bosMesaji: String? get() = when {
        yukleniyor -> null
        hata != null -> hata
        toplam == 0 -> metin(MR.string.henuz_degerlendirme_yok_ilk_yorumu)
        else -> null
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class YorumBolumuViewModel @Inject constructor(
    kayitli: SavedStateHandle,
    repo: DegerlendirmeRepository,
    oturum: OturumRepository,
) : DegerlendirmeEylemViewModel(repo, oturum) {

    val tur: KatalogTuru = requireNotNull(KatalogTuru.bul(kayitli[EK_TUR]))
    val belgeId: String = kayitli.get<String>(EK_ID).orEmpty()
    val baslik: String = kayitli.get<String>(EK_BASLIK).orEmpty()

    private val form = MutableStateFlow(YorumFormu())

    /** Giris/cikis yapildiginda dinleyici yeniden kurulur (kurallar okumayi girise bagliyor). */
    private val liste: Flow<Result<List<Degerlendirme>>> = oturum.kullanici.map { it?.uid }.distinctUntilChanged()
        .flatMapLatest {
            repo.degerlendirmeler(tur.koleksiyon, belgeId).map { l -> Result.success(l) }.catch { e -> emit(Result.failure(e)) }
        }

    val durum: StateFlow<YorumBolumuDurumu> = combine(liste, oturum.kullanici, bekleyen, form) { r, k, b, f ->
        val uid = k?.uid
        val l = r.getOrDefault(emptyList()).bekleyenleUygula(b)
        YorumBolumuDurumu(
            yukleniyor = false,
            girisli = uid != null,
            ozet = Degerlendirmeler.ozetle(l),
            sonYorumlar = Degerlendirmeler.sirala(l, uid).take(SON_YORUM_SAYISI),
            toplam = l.size,
            benimki = l.firstOrNull { it.uid == uid },
            form = f,
            hata = r.exceptionOrNull()?.let { if (uid == null) metin(MR.string.yorumlari_gormek_icin_giris_yapin) else metin(MR.string.bu_icerik_icin_yorumlar_su_an) },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), YorumBolumuDurumu())

    fun fotoSec(uri: Uri) = form.update { it.copy(secilenFoto = uri, fotoKaldirildi = false) }
    fun fotoKaldir() = form.update { it.copy(secilenFoto = null, fotoKaldirildi = true) }

    fun gonder(puan: Int, metin: String) {
        if (benimUid == null) return olay(YorumOlayi.GirisGerekli)
        Degerlendirmeler.dogrula(metin, puan)?.let { return olay(YorumOlayi.Mesaj(it)) }
        val f = form.value
        if (f.gonderiliyor) return
        val guncelleme = durum.value.benimki != null
        form.update { it.copy(gonderiliyor = true) }
        calistir({ YorumOlayi.Mesaj(metin(MR.string.yorum_gonderilemedi, it.kullaniciMesaji())) }) {
            try {
                val foto = when {
                    f.secilenFoto != null -> {
                        form.update { it.copy(fotoYukleniyor = true) }
                        repo.fotoYukle(f.secilenFoto)
                    }
                    f.fotoKaldirildi -> ""
                    else -> null
                }
                repo.kaydet(tur.koleksiyon, belgeId, puan, metin, baslik, foto)
                form.value = YorumFormu()
                olay(YorumOlayi.Mesaj(if (guncelleme) metin(MR.string.degerlendirmen_guncellendi) else metin(MR.string.tesekkurler_yorumun_paylasildi)))
            } finally {
                form.update { it.copy(gonderiliyor = false, fotoYukleniyor = false) }
            }
        }
    }

    fun sil() {
        val uid = benimUid ?: return
        calistir({ YorumOlayi.Mesaj(metin(MR.string.silinemedi, it.kullaniciMesaji())) }) {
            repo.sil(tur.koleksiyon, belgeId, uid)
            form.value = YorumFormu()
            olay(YorumOlayi.Silindi)
            olay(YorumOlayi.Mesaj(metin(MR.string.yorumun_silindi)))
        }
    }

    companion object {
        const val EK_TUR = "tur"
        const val EK_ID = "belgeId"
        const val EK_BASLIK = "baslik"
        const val SON_YORUM_SAYISI = 3
    }
}

/* ---------------- Bir icerigin tum yorumlari ---------------- */

data class TumDegerlendirmelerDurumu(
    val yukleniyor: Boolean = true,
    val liste: List<Degerlendirme> = emptyList(),
    val faydaliyaGore: Boolean = false,
    val ozet: DegerlendirmeOzeti = DegerlendirmeOzeti.BOS,
    val fotoSayisi: Int = 0,
    val hata: String? = null,
)

@HiltViewModel
class TumDegerlendirmelerViewModel @Inject constructor(
    kayitli: SavedStateHandle,
    repo: DegerlendirmeRepository,
    oturum: OturumRepository,
) : DegerlendirmeEylemViewModel(repo, oturum) {

    val baslik: String = kayitli.get<String>(EK_BASLIK).orEmpty()
    private val koleksiyon: String = kayitli.get<String>(EK_KOLEKSIYON).orEmpty()
    private val belgeId: String = kayitli.get<String>(EK_ID).orEmpty()
    private val faydaliyaGore = kayitli.getStateFlow(FAYDALI, false)
    private val kayitliDurum = kayitli

    val durum: StateFlow<TumDegerlendirmelerDurumu> =
        combine(repo.degerlendirmeler(koleksiyon, belgeId), faydaliyaGore, bekleyen) { l0, faydali, b ->
            val l = l0.bekleyenleUygula(b)
            val uid = benimUid
            TumDegerlendirmelerDurumu(
                yukleniyor = false,
                liste = if (faydali) Degerlendirmeler.faydaliyaGoreSirala(l, uid) else Degerlendirmeler.sirala(l, uid),
                faydaliyaGore = faydali,
                ozet = Degerlendirmeler.ozetle(l),
                fotoSayisi = l.count { it.foto.isNotBlank() },
            )
        }
            .catch { emit(TumDegerlendirmelerDurumu(false, hata = metin(MR.string.yorumlar_yuklenemedi))) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TumDegerlendirmelerDurumu())

    fun siralamaSec(faydaliyaGore: Boolean) { kayitliDurum[FAYDALI] = faydaliyaGore }

    companion object {
        const val EK_KOLEKSIYON = "koleksiyon"
        const val EK_ID = "belgeId"
        const val EK_BASLIK = "baslik"
        private const val FAYDALI = "faydaliyaGore"
    }
}

/* ---------------- Bir kullanicinin tum degerlendirmeleri ---------------- */

data class KullaniciYorumlariDurumu(
    val yukleniyor: Boolean = true,
    val benimMi: Boolean = false,
    val liste: List<Degerlendirme> = emptyList(),
) {
    val ortalama get() = Degerlendirmeler.ozetle(liste).ortalama
    val faydaliOy get() = liste.sumOf { it.faydaliSayisi }
}

@HiltViewModel
class KullaniciYorumlariViewModel @Inject constructor(
    kayitli: SavedStateHandle,
    repo: DegerlendirmeRepository,
    oturum: OturumRepository,
) : DegerlendirmeEylemViewModel(repo, oturum) {

    private val uid: String = kayitli.get<String>(EK_UID).orEmpty()
    private val yuklenen = MutableStateFlow<List<Degerlendirme>?>(null)

    val durum: StateFlow<KullaniciYorumlariDurumu> = combine(yuklenen, bekleyen) { l, b ->
        KullaniciYorumlariDurumu(l == null, uid == benimUid, l.orEmpty().bekleyenleUygula(b))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KullaniciYorumlariDurumu(benimMi = uid == oturum.aktifUid))

    fun yenile() = calistir {
        yuklenen.value = runCatching { repo.kullanicininkiler(uid) }.getOrDefault(emptyList())
    }

    companion object { const val EK_UID = "uid" }
}
