package com.ocak.adminapp.ui.deneyim

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.ocak.adminapp.data.repository.DeneyimRepository
import com.ocak.adminapp.domain.model.Deneyim
import com.ocak.adminapp.domain.model.DeneyimSekmesi
import com.ocak.adminapp.ui.ortak.EkranOlayi
import com.ocak.adminapp.ui.ortak.TemelViewModel
import com.ocak.adminapp.ui.ortak.kullaniciMesaji
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DeneyimlerDurumu(
    val yukleniyor: Boolean = true,
    val deneyimler: List<Deneyim> = emptyList(),
    val hata: String? = null,
) {
    val bos get() = !yukleniyor && hata == null && deneyimler.isEmpty()
}

/** Bir sekmedeki deneyimler; sekme fragment argumanindan gelir. */
@HiltViewModel
class DeneyimlerViewModel @Inject constructor(
    kayitli: SavedStateHandle,
    private val repo: DeneyimRepository,
) : TemelViewModel<EkranOlayi>() {

    val sekme: DeneyimSekmesi = DeneyimSekmesi.entries.firstOrNull { it.name == kayitli.get<String>(EK_SEKME) } ?: DeneyimSekmesi.HEPSI

    val durum: StateFlow<DeneyimlerDurumu> = repo.deneyimler(sekme.deger)
        .map { DeneyimlerDurumu(false, it) }
        .catch { emit(DeneyimlerDurumu(false, hata = it.kullaniciMesaji())) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DeneyimlerDurumu())

    fun sil(d: Deneyim) = calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
        repo.sil(d.id)
        olay(EkranOlayi.Mesaj("Seçilen deneyim silindi"))
    }

    companion object { const val EK_SEKME = "sekme" }
}
