package com.ocak.firebaseordu.ui.gonderi

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.ocak.firebaseordu.data.repository.OturumRepository
import com.ocak.firebaseordu.data.repository.SosyalRepository
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.domain.model.GonderiYorumu
import com.ocak.firebaseordu.ui.ortak.EkranOlayi
import com.ocak.firebaseordu.ui.ortak.SosyalEylemViewModel
import com.ocak.firebaseordu.ui.ortak.TemelViewModel
import com.ocak.firebaseordu.ui.ortak.kullaniciMesaji
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class GonderiDetayDurumu(val yukleniyor: Boolean = true, val gonderi: AkisGonderisi? = null)

/** Izgaradan (Kesfet, profil) acilan tek gonderi, canli. */
@HiltViewModel
class GonderiDetayViewModel @Inject constructor(
    kayitli: SavedStateHandle,
    sosyal: SosyalRepository,
    oturum: OturumRepository,
) : SosyalEylemViewModel(sosyal, oturum) {

    private val id: String = kayitli.get<String>(GonderiDetayActivity.GONDERI_ID).orEmpty()

    val durum: StateFlow<GonderiDetayDurumu> =
        (if (id.isBlank()) flowOf(null) else sosyal.gonderi(id))
            .map { GonderiDetayDurumu(false, it) }
            .catch { emit(GonderiDetayDurumu(false)) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GonderiDetayDurumu())

    override fun gonderiSilindi(g: AkisGonderisi) = olay(EkranOlayi.Kapat)
}

data class GonderiYorumlariDurumu(
    val yukleniyor: Boolean = true,
    val yorumlar: List<GonderiYorumu> = emptyList(),
    val gonderiliyor: Boolean = false,
) {
    val bos get() = !yukleniyor && yorumlar.isEmpty()
}

sealed interface GonderiYorumOlayi {
    data class Mesaj(val metin: String) : GonderiYorumOlayi
    data object Gonderildi : GonderiYorumOlayi
}

@HiltViewModel
class GonderiYorumlariViewModel @Inject constructor(
    kayitli: SavedStateHandle,
    private val sosyal: SosyalRepository,
    private val oturum: OturumRepository,
) : TemelViewModel<GonderiYorumOlayi>() {

    private val gonderiId: String = kayitli.get<String>(GonderiYorumlariActivity.GONDERI_ID).orEmpty()
    val benimUid: String? get() = oturum.aktifUid
    private val gonderiliyor = MutableStateFlow(false)
    val gonderimSuruyor: StateFlow<Boolean> = gonderiliyor.asStateFlow()

    val durum: StateFlow<GonderiYorumlariDurumu> = sosyal.yorumlar(gonderiId)
        .map { GonderiYorumlariDurumu(false, it) }
        .catch { emit(GonderiYorumlariDurumu(false)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GonderiYorumlariDurumu())

    fun gonder(metin: String) {
        val m = metin.trim()
        if (m.isEmpty() || gonderiliyor.value) return
        gonderiliyor.value = true
        calistir({ GonderiYorumOlayi.Mesaj(it.kullaniciMesaji()) }) {
            try {
                sosyal.yorumEkle(gonderiId, m)
                olay(GonderiYorumOlayi.Gonderildi)
            } finally { gonderiliyor.value = false }
        }
    }

    fun sil(y: GonderiYorumu) {
        if (y.uid != benimUid) return
        calistir({ GonderiYorumOlayi.Mesaj(it.kullaniciMesaji()) }) { sosyal.yorumSil(gonderiId, y.id) }
    }
}
