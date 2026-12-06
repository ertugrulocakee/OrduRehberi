package com.ocak.firebaseordu.ui.katalog

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.data.repository.DegerlendirmeRepository
import com.ocak.firebaseordu.domain.DegerlendirmeOzeti
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.firebaseordu.domain.KatalogListeMantigi
import com.ocak.firebaseordu.domain.ListeSiralamasi
import com.ocak.ordu.core.data.repository.KatalogRepository
import com.ocak.ordu.core.domain.model.KatalogOgesi
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.kullaniciMesaji

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Ekranda gosterilen satir: icerik ve varsa "★ 4,3 (12)" rozeti. */
data class KatalogSatiri(val oge: KatalogOgesi, val puanRozeti: String?)

data class KatalogListesiDurumu(
    val tur: KatalogTuru,
    val yukleniyor: Boolean = true,
    val satirlar: List<KatalogSatiri> = emptyList(),
    val sorgu: String = "",
    val siralama: ListeSiralamasi = ListeSiralamasi.VARSAYILAN,
    val hata: String? = null,
) {
    /** Puan/yorum siralamasi yalnizca 1-5 yildizli degerlendirmesi olan turlerde anlamlidir. */
    val siralanabilir get() = tur.yeniYorumlar
    val bosMesaji: String? get() = when {
        yukleniyor || hata != null || satirlar.isNotEmpty() -> null
        sorgu.isNotBlank() -> metin(MR.string.icin_sonuc_bulunamadi, sorgu)
        else -> metin(MR.string.henuz_kayit_yok)
    }
}

@HiltViewModel
class KatalogListesiViewModel @Inject constructor(
    private val kayitli: SavedStateHandle,
    katalog: KatalogRepository,
    private val degerlendirmeler: DegerlendirmeRepository,
) : ViewModel() {

    val tur: KatalogTuru = KatalogTuru.bul(kayitli[EK_TUR]) ?: KatalogTuru.YEMEK

    private val sorgu = kayitli.getStateFlow(SORGU, "")
    private val siralama = kayitli.getStateFlow(SIRALAMA, ListeSiralamasi.VARSAYILAN)
    private val ozetler = MutableStateFlow<Map<String, DegerlendirmeOzeti>>(emptyMap())

    private val kayitlar = katalog.liste(tur)
        .map { Result.success(it) }
        .catch { emit(Result.failure(it)) }

    val durum: StateFlow<KatalogListesiDurumu> = combine(kayitlar, sorgu, siralama, ozetler) { k, q, s, o ->
        val liste = k.getOrNull()
        KatalogListesiDurumu(
            tur = tur,
            yukleniyor = false,
            satirlar = KatalogListeMantigi.uygula(liste.orEmpty(), q, s, o).map { oge ->
                KatalogSatiri(oge, Degerlendirmeler.rozetMetni(o[Degerlendirmeler.anahtar(tur.koleksiyon, oge.id)]))
            },
            sorgu = q,
            siralama = s,
            hata = k.exceptionOrNull()?.kullaniciMesaji(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KatalogListesiDurumu(tur))

    fun ara(q: String) { kayitli[SORGU] = q }

    fun sirala(s: ListeSiralamasi) { kayitli[SIRALAMA] = s }

    /** Ekran her one geldiginde cagrilir: kendi yorumundan donunce rozetler guncel olur. */
    fun puanlariYenile(zorla: Boolean = false) {
        if (!tur.yeniYorumlar) return
        viewModelScope.launch {
            runCatching { degerlendirmeler.ozetler(zorla) }.onSuccess { ozetler.value = it }
        }
    }

    companion object {
        const val EK_TUR = "tur"
        private const val SORGU = "sorgu"
        private const val SIRALAMA = "siralama"
    }
}
