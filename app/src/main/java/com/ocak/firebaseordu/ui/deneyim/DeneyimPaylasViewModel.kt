package com.ocak.firebaseordu.ui.deneyim

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.data.repository.SosyalRepository
import com.ocak.firebaseordu.data.repository.YeniGonderi
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.core.ui.TemelViewModel
import com.ocak.ordu.core.ui.kullaniciMesaji

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** Yeni deneyim paylasimi: secilen foto ekran donse de korunur, yukleme sirasinda form kilitlenir. */
@HiltViewModel
class DeneyimPaylasViewModel @Inject constructor(
    private val kayitli: SavedStateHandle,
    private val sosyal: SosyalRepository,
) : TemelViewModel<EkranOlayi>() {

    val gorsel: StateFlow<Uri?> = kayitli.getStateFlow<Uri?>(GORSEL, null)
    private val _paylasiliyor = MutableStateFlow(false)
    val paylasiliyor: StateFlow<Boolean> = _paylasiliyor.asStateFlow()

    fun gorselSec(uri: Uri) { kayitli[GORSEL] = uri }

    fun paylas(yorum: String, puan: Float, tekrar: Boolean, deneyimTuru: String?, mekanAdi: String) {
        val foto = gorsel.value
        eksik(yorum, foto != null, deneyimTuru)?.let { return olay(EkranOlayi.Mesaj(it)) }
        if (_paylasiliyor.value) return
        _paylasiliyor.value = true
        calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
            try {
                sosyal.paylas(YeniGonderi(foto!!, yorum, puan, tekrar, deneyimTuru!!, mekanAdi))
                olay(EkranOlayi.Mesaj(metin(MR.string.paylasim_basarili)))
                olay(EkranOlayi.Kapat)
            } finally { _paylasiliyor.value = false }
        }
    }

    companion object {
        private const val GORSEL = "gorsel"

        fun eksik(yorum: String, gorselVar: Boolean, deneyimTuru: String?): String? = when {
            deneyimTuru.isNullOrBlank() -> metin(MR.string.deneyim_turunu_secin)
            !gorselVar -> metin(MR.string.bir_fotograf_secin)
            yorum.isBlank() -> metin(MR.string.deneyiminizi_birkac_cumleyle_anlatin)
            else -> null
        }
    }
}
