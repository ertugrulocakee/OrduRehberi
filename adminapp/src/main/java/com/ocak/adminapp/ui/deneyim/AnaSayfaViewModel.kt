package com.ocak.adminapp.ui.deneyim

import com.ocak.adminapp.data.repository.OrnekVeriRepository
import com.ocak.adminapp.data.repository.OturumRepository
import com.ocak.adminapp.ui.ortak.TemelViewModel
import com.ocak.adminapp.ui.ortak.kullaniciMesaji
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** Ornek veri isleminin ilerlemesi; null: calisan is yok. */
data class OrnekVeriIsi(val yukleniyor: Boolean, val mesaj: String)

sealed interface AnaSayfaOlayi {
    data object GiriseDon : AnaSayfaOlayi
    data class OrnekVeriBitti(val yuklendi: Boolean, val basarili: Boolean, val mesaj: String) : AnaSayfaOlayi
}

/** Yonetici ana ekrani: cikis ve ornek veri islemleri. Deneyim sekmelerinin kendi ViewModel'leri vardir. */
@HiltViewModel
class AnaSayfaViewModel @Inject constructor(
    private val oturum: OturumRepository,
    private val ornekVeri: OrnekVeriRepository,
) : TemelViewModel<AnaSayfaOlayi>() {

    private val _ornekIs = MutableStateFlow<OrnekVeriIsi?>(null)
    val ornekIs: StateFlow<OrnekVeriIsi?> = _ornekIs.asStateFlow()

    fun cikisYap() {
        oturum.cikisYap()
        olay(AnaSayfaOlayi.GiriseDon)
    }

    /** Ekran donse de is surer; ilerleme [ornekIs] ile izlenir. */
    fun ornekVeri(yukle: Boolean) {
        if (_ornekIs.value != null) return
        _ornekIs.value = OrnekVeriIsi(yukle, "Hazırlanıyor…")
        calistir {
            val ilerle: (String) -> Unit = { m -> _ornekIs.value = OrnekVeriIsi(yukle, m) }
            val sonuc = runCatching { if (yukle) ornekVeri.yukle(ilerle) else ornekVeri.kaldir(ilerle) }
            _ornekIs.value = null
            olay(AnaSayfaOlayi.OrnekVeriBitti(yukle, sonuc.isSuccess, sonuc.getOrElse { it.kullaniciMesaji() }))
        }
    }
}
