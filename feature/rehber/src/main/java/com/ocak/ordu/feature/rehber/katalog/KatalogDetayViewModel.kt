package com.ocak.ordu.feature.rehber.katalog

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.data.konum.KonumSaglayici
import com.ocak.ordu.core.data.repository.KatalogRepository
import com.ocak.ordu.core.data.repository.OturumRepository
import com.ocak.ordu.core.data.repository.ZiyaretciYorumRepository
import com.ocak.ordu.core.domain.model.KatalogIcerigi
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.Konum
import com.ocak.ordu.core.domain.model.ZiyaretciYorumTuru
import com.ocak.ordu.core.ui.TemelViewModel
import com.ocak.ordu.core.ui.kullaniciMesaji

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class KatalogDetayDurumu(
    val yukleniyor: Boolean = true,
    val icerik: KatalogIcerigi? = null,
    val hata: String? = null,
)

/** Otel / restoran / gezi yeri / istasyon sayfalarindaki kisa yorum formu. */
data class ZiyaretciFormu(val gonderiliyor: Boolean = false, val metinHatasi: String? = null)

sealed interface DetayOlayi {
    data class Mesaj(val metin: String) : DetayOlayi
    data object GirisGerekli : DetayOlayi
    data object YorumGonderildi : DetayOlayi
    /** Kullanicinin konumu alindi; ekran rota icin onay ister. */
    data class RotaOnayi(val hedefAd: String, val varis: Konum, val baslangic: Konum, val adres: String) : DetayOlayi
}

/**
 * Tum detay ekranlarinin ortak ViewModel'i. Icerigi belge kimligiyle (yoksa eski baglantilardaki
 * adla) bulur ve canli dinler; ziyaretci yorumu gonderimini yonetir.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class KatalogDetayViewModel @Inject constructor(
    kayitli: SavedStateHandle,
    private val katalog: KatalogRepository,
    private val ziyaretciYorumlari: ZiyaretciYorumRepository,
    private val oturum: OturumRepository,
    private val konumSaglayici: KonumSaglayici,
) : TemelViewModel<DetayOlayi>() {

    val tur: KatalogTuru = requireNotNull(KatalogTuru.bul(kayitli[EK_TUR])) { "Detay ekrani tur bilgisi olmadan acildi" }
    private val ad: String = kayitli.get<String>(EK_AD).orEmpty()

    /** null: henuz cozulmedi, "": bulunamadi. */
    private val belgeId = MutableStateFlow(kayitli.get<String>(EK_ID)?.takeIf { it.isNotBlank() && it != "null" })

    private val _form = MutableStateFlow(ZiyaretciFormu())
    val form: StateFlow<ZiyaretciFormu> = _form.asStateFlow()

    init {
        if (belgeId.value == null) viewModelScope.launch {
            belgeId.value = runCatching { if (ad.isBlank()) null else katalog.idBul(tur, ad) }.getOrNull().orEmpty()
        }
    }

    val durum: StateFlow<KatalogDetayDurumu> = belgeId.filterNotNull()
        .flatMapLatest { id ->
            if (id.isEmpty()) flowOf(KatalogDetayDurumu(false, hata = BULUNAMADI))
            else katalog.icerik(tur, id).map { KatalogDetayDurumu(false, it, if (it == null) BULUNAMADI else null) }
        }
        .catch { emit(KatalogDetayDurumu(false, hata = it.kullaniciMesaji())) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KatalogDetayDurumu())

    fun ziyaretciYorumuGonder(metin: String, puan: Float) {
        val yorumTuru = ZiyaretciYorumTuru.katalogdan(tur) ?: return
        val id = durum.value.icerik?.id ?: return olay(DetayOlayi.Mesaj(BULUNAMADI))
        if (oturum.mevcut() == null) return olay(DetayOlayi.GirisGerekli)
        val hata = ziyaretciYorumuHatasi(metin, puan)
        _form.update { it.copy(metinHatasi = hata?.takeIf { metin.isBlank() }) }
        if (hata != null) { if (metin.isNotBlank()) olay(DetayOlayi.Mesaj(hata)); return }
        _form.update { it.copy(gonderiliyor = true) }
        calistir({ DetayOlayi.Mesaj(it.kullaniciMesaji()) }) {
            try {
                ziyaretciYorumlari.ekle(yorumTuru, id, metin, puan)
                olay(DetayOlayi.Mesaj(metin(MR.string.yorumunuz_paylasildi_tesekkurler)))
                olay(DetayOlayi.YorumGonderildi)
            } finally {
                _form.update { it.copy(gonderiliyor = false) }
            }
        }
    }

    /** Konum izni verildikten sonra cagrilir: kullanicinin konumunu ve adresini bulur. */
    fun rotaHazirla() {
        val hedef = durum.value.icerik ?: return
        val varis = hedef.konum ?: return olay(DetayOlayi.Mesaj(metin(MR.string.bu_yer_icin_konum_bilgisi_yok)))
        calistir({ DetayOlayi.Mesaj(it.kullaniciMesaji()) }) {
            val baslangic = konumSaglayici.simdikiKonum(yuksekHassasiyet = true)
                ?: return@calistir olay(DetayOlayi.Mesaj(metin(MR.string.konumunuz_alinamadi)))
            val adres = konumSaglayici.adres(baslangic)
                ?: "%.4f, %.4f".format(java.util.Locale.US, baslangic.enlem, baslangic.boylam)
            olay(DetayOlayi.RotaOnayi(hedef.ad, varis, baslangic, adres))
        }
    }

    companion object {
        const val EK_TUR = "tur"
        const val EK_ID = "id"
        const val EK_AD = "ad"
        val BULUNAMADI: String get() = metin(MR.string.bu_icerik_bulunamadi)

        fun ziyaretciYorumuHatasi(metin: String, puan: Float): String? = when {
            metin.isBlank() -> metin(MR.string.lutfen_yorumunuzu_yazin)
            puan <= 0f -> metin(MR.string.lutfen_yildizlarla_bir_puan_verin)
            else -> null
        }
    }
}
