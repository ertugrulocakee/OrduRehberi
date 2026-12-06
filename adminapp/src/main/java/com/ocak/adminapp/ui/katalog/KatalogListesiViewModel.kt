package com.ocak.adminapp.ui.katalog

import com.ocak.adminapp.domain.tekil
import com.ocak.ordu.core.data.repository.KatalogRepository
import com.ocak.ordu.core.domain.MetinArama
import com.ocak.ordu.core.domain.model.KatalogOgesi
import com.ocak.ordu.core.domain.model.KatalogTuru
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Liste satiri; [siliniyor] ise soluk gosterilir ve tekrar silinemez. */
data class KatalogSatiri(val oge: KatalogOgesi, val siliniyor: Boolean)

data class KatalogListesiDurumu(
    val tur: KatalogTuru,
    val yukleniyor: Boolean = true,
    val ogeler: List<KatalogOgesi> = emptyList(),
    val sorgu: String = "",
    /** Silinmekte olan kayitlar: satirlari soluk gosterilir, ikinci kez silinemez. */
    val siliniyor: Set<String> = emptySet(),
    val hata: String? = null,
) {
    /** Ekrandaki satirlar: silinmekte olanlar isaretli. */
    val satirlar: List<KatalogSatiri> get() = ogeler.map { KatalogSatiri(it, it.id in siliniyor) }

    val bosMesaji: String? get() = when {
        yukleniyor || hata != null || ogeler.isNotEmpty() -> null
        sorgu.isNotBlank() -> "\"$sorgu\" için sonuç bulunamadı"
        else -> "Henüz kayıt yok. Sağ üstteki + ile ekleyebilirsiniz."
    }
}

/** Yonetici listesi: arama, canli liste ve silme. */
@HiltViewModel
class KatalogListesiViewModel @Inject constructor(
    private val kayitli: SavedStateHandle,
    private val katalog: KatalogRepository,
) : TemelViewModel<EkranOlayi>() {

    val tur: KatalogTuru = KatalogTuru.bul(kayitli[EK_TUR]) ?: KatalogTuru.YEMEK

    private val sorgu = kayitli.getStateFlow(SORGU, "")
    private val siliniyor = MutableStateFlow<Set<String>>(emptySet())

    private val kayitlar = katalog.liste(tur)
        .map { Result.success(it) }
        .catch { emit(Result.failure(it)) }

    val durum: StateFlow<KatalogListesiDurumu> = combine(kayitlar, sorgu, siliniyor) { k, q, s ->
        KatalogListesiDurumu(
            tur = tur,
            yukleniyor = false,
            ogeler = k.getOrNull().orEmpty()
                .filter { MetinArama.iceriyor(it.ad, q) }
                .sortedBy { MetinArama.normallestir(it.ad) },
            sorgu = q,
            siliniyor = s,
            hata = k.exceptionOrNull()?.kullaniciMesaji(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KatalogListesiDurumu(tur))

    fun ara(q: String) { kayitli[SORGU] = q }

    fun sil(oge: KatalogOgesi) {
        if (oge.id in siliniyor.value) return
        siliniyor.update { it + oge.id }
        calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
            try {
                katalog.sil(tur, oge.id)
                olay(EkranOlayi.Mesaj("${tur.tekil} silindi: ${oge.ad}"))
            } finally {
                siliniyor.update { it - oge.id }
            }
        }
    }

    companion object {
        const val EK_TUR = "tur"
        private const val SORGU = "sorgu"
    }
}
