package com.ocak.ordu.feature.rehber.seyahat

import com.ocak.ordu.core.data.repository.KatalogRepository
import com.ocak.ordu.core.domain.model.UlasimBilgisi
import com.ocak.ordu.core.ui.kullaniciMesaji

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class UlasimDurumu(val yukleniyor: Boolean = true, val bilgi: UlasimBilgisi? = null, val hata: String? = null)

@HiltViewModel
class UlasimViewModel @Inject constructor(katalog: KatalogRepository) : ViewModel() {

    val durum: StateFlow<UlasimDurumu> = katalog.ulasimBilgileri()
        .map { l -> UlasimDurumu(false, l.firstOrNull { it.id == ANA_BELGE } ?: l.firstOrNull()) }
        .catch { emit(UlasimDurumu(false, hata = it.kullaniciMesaji())) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UlasimDurumu())

    companion object { const val ANA_BELGE = "N06fB0gksEIAZuEPSf8d" }
}
