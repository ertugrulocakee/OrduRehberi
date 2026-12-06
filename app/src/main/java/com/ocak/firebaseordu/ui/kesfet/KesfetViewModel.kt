package com.ocak.firebaseordu.ui.kesfet

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.data.repository.SosyalRepository
import com.ocak.firebaseordu.domain.KesfetMantigi
import com.ocak.firebaseordu.domain.Siralama
import com.ocak.firebaseordu.domain.model.Mekan
import com.ocak.firebaseordu.domain.model.MekanKategorisi
import com.ocak.ordu.core.data.konum.KonumSaglayici
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.core.ui.TemelViewModel
import com.ocak.ordu.core.ui.kullaniciMesaji

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class KesfetDurumu(
    val yukleniyor: Boolean = true,
    val kategori: MekanKategorisi? = null,
    val siralama: Siralama = Siralama.EN_IYI,
    val sorgu: String = "",
    val konum: Pair<Double, Double>? = null,
    val sonuc: List<Mekan> = emptyList(),
    val enIyiler: List<Mekan> = emptyList(),
) {
    val vitrinGorunur get() = sorgu.isBlank() && enIyiler.isNotEmpty()
    val siraGoster get() = siralama == Siralama.EN_IYI && sorgu.isBlank()
    val baslik get() = metin(MR.string.yer_yorum, kategori?.baslik ?: metin(MR.string.tum_mekanlar), sonuc.size, sonuc.sumOf { it.yorumSayisi })
    val bos get() = !yukleniyor && sonuc.isEmpty()
    /** Yakinimda secili ama konum henuz yok: ekran konum istemeli. */
    val konumGerekli get() = siralama == Siralama.YAKINIMDA && konum == null
}

/**
 * TripAdvisor tarzi kesif: mekanlar gezgin puanlarina gore siralanir,
 * kategori / arama / yakinlik ile filtrelenir. Hesaplamalar [KesfetMantigi]'nda.
 */
@HiltViewModel
class KesfetViewModel @Inject constructor(
    private val kayitli: SavedStateHandle,
    private val sosyal: SosyalRepository,
    private val konumSaglayici: KonumSaglayici,
) : TemelViewModel<EkranOlayi>() {

    private val mekanlar = MutableStateFlow<List<Mekan>?>(null)
    private val kategori = kayitli.getStateFlow<MekanKategorisi?>(KATEGORI, null)
    private val siralama = kayitli.getStateFlow(SIRALAMA, Siralama.EN_IYI)
    private val sorgu = kayitli.getStateFlow(SORGU, "")
    private val konum = MutableStateFlow<Pair<Double, Double>?>(null)
    private var sonYukleme = 0L

    val favoriler: StateFlow<Set<String>> = sosyal.favoriAnahtarlari()
        .catch { emit(emptySet()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val durum: StateFlow<KesfetDurumu> = combine(mekanlar, kategori, siralama, sorgu, konum) { m, k, s, q, yer ->
        val liste = m.orEmpty()
        KesfetDurumu(
            yukleniyor = m == null,
            kategori = k, siralama = s, sorgu = q, konum = yer,
            sonuc = KesfetMantigi.uygula(liste, k, q, s, yer),
            enIyiler = KesfetMantigi.enIyiler(liste, k),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KesfetDurumu())

    init { yukle() }

    fun yukle() {
        sonYukleme = System.currentTimeMillis()
        calistir {
            runCatching { sosyal.mekanlariYukle() }
                .onSuccess { mekanlar.value = it }
                .onFailure { mekanlar.value = mekanlar.value.orEmpty(); olay(EkranOlayi.Mesaj(it.kullaniciMesaji())) }
        }
    }

    /** Ayrinti ekraninda yorum yapilmis olabilir: puanlari ara ara tazele. */
    fun gerekirseTazele() {
        if (System.currentTimeMillis() - sonYukleme > 2 * 60_000) yukle()
    }

    fun kategoriSec(k: MekanKategorisi?) { kayitli[KATEGORI] = k }
    fun siralamaSec(s: Siralama) { kayitli[SIRALAMA] = s }
    fun ara(q: String) { kayitli[SORGU] = q }
    fun konumGeldi(enlem: Double, boylam: Double) { konum.value = enlem to boylam }

    /** Izin verildikten sonra cagrilir: konumu alir, alinamazsa siralamayi geri alir. */
    fun konumuAl() = calistir {
        val yer = konumSaglayici.simdikiKonum()
        if (yer == null) konumAlinamadi(metin(MR.string.konum_alinamadi_konum_servisinin))
        else konumGeldi(yer.enlem, yer.boylam)
    }
    fun konumAlinamadi(mesaj: String) {
        olay(EkranOlayi.Mesaj(mesaj))
        siralamaSec(Siralama.EN_IYI)
    }

    fun favoriDegistir(mekan: Mekan, ekle: Boolean) = calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
        sosyal.favoriDegistir(mekan, ekle)
        olay(EkranOlayi.Mesaj(if (ekle) metin(MR.string.favorilerine_eklendi, mekan.ad) else metin(MR.string.favorilerden_cikarildi)))
    }

    private companion object {
        const val KATEGORI = "kategori"
        const val SIRALAMA = "siralama"
        const val SORGU = "sorgu"
    }
}
