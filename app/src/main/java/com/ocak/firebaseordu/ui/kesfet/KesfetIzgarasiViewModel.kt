package com.ocak.firebaseordu.ui.kesfet

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.data.repository.SosyalRepository
import com.ocak.firebaseordu.domain.Etiketler
import com.ocak.firebaseordu.domain.model.AkisGonderisi

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class IzgaraDurumu(
    val yukleniyor: Boolean = true,
    val sorgu: String = "",
    val gundem: List<Pair<String, Int>> = emptyList(),
    val gorunen: List<AkisGonderisi> = emptyList(),
) {
    val baslik: String get() = when {
        sorgu.isBlank() -> metin(MR.string.populer_deneyimler)
        sorgu.trim().startsWith("#") -> metin(MR.string.gonderi, sorgu.trim(), gorunen.size)
        else -> metin(MR.string.icin_sonuc, sorgu.trim(), gorunen.size)
    }
    val bosMesaji: String? get() = when {
        yukleniyor || gorunen.isNotEmpty() -> null
        sorgu.isBlank() -> metin(MR.string.henuz_fotografli_deneyim_yok_nilk)
        else -> metin(MR.string.sonuc_bulunamadi_npaylasimlarina)
    }
}

/** Instagram Kesfet'i gibi: fotografli deneyimler populerlige gore; #etiket, mekan, kullanici aramasi. */
@HiltViewModel
class KesfetIzgarasiViewModel @Inject constructor(
    private val kayitli: SavedStateHandle,
    sosyal: SosyalRepository,
) : ViewModel() {

    private val gonderiler = MutableStateFlow<List<AkisGonderisi>?>(null)
    private val sorgu = kayitli.getStateFlow(KesfetIzgarasiActivity.SORGU, "")

    val durum: StateFlow<IzgaraDurumu> = combine(gonderiler, sorgu) { l, q ->
        val tumu = l.orEmpty()
        val fotografli = Etiketler.populerSirala(tumu.filter { it.gorselUrl.isNotBlank() })
        IzgaraDurumu(l == null, q, Etiketler.gundem(tumu), Etiketler.ara(fotografli, q))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), IzgaraDurumu(sorgu = sorgu.value))

    init {
        viewModelScope.launch { gonderiler.value = runCatching { sosyal.sonGonderiler() }.getOrDefault(emptyList()) }
    }

    fun ara(q: String) { kayitli[KesfetIzgarasiActivity.SORGU] = q }
}
