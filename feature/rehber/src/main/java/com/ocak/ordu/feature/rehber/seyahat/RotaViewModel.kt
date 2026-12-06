package com.ocak.ordu.feature.rehber.seyahat

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.ocak.ordu.core.data.repository.RotaRepository
import com.ocak.ordu.core.domain.model.Konum
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.core.ui.TemelViewModel
import com.ocak.ordu.core.ui.kullaniciMesaji
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RotaDurumu(
    val baslangic: Konum?,
    val varis: Konum?,
    val varisAdi: String,
    val yukleniyor: Boolean = true,
    /** Cizilecek yol; bos ise henuz yok ya da bulunamadi. */
    val yol: List<Konum> = emptyList(),
)

/** Kullanicinin konumundan bir yere surus rotasi. Rota bir kez alinir, ekran donunce korunur. */
@HiltViewModel
class RotaViewModel @Inject constructor(
    kayitli: SavedStateHandle,
    private val rotalar: RotaRepository,
) : TemelViewModel<EkranOlayi>() {

    private val _durum = MutableStateFlow(
        RotaDurumu(
            baslangic = konum(kayitli, EK_BASLANGIC_ENLEM, EK_BASLANGIC_BOYLAM),
            varis = konum(kayitli, EK_VARIS_ENLEM, EK_VARIS_BOYLAM),
            varisAdi = kayitli.get<String>(EK_VARIS_ADI).orEmpty(),
        )
    )
    val durum: StateFlow<RotaDurumu> = _durum.asStateFlow()

    init { yukle() }

    fun yukle() {
        val d = _durum.value
        val baslangic = d.baslangic
        val varis = d.varis
        if (baslangic == null || varis == null) {
            _durum.update { it.copy(yukleniyor = false) }
            return olay(EkranOlayi.Mesaj(metin(MR.string.rota_icin_konum_bilgisi_eksik)))
        }
        _durum.update { it.copy(yukleniyor = true) }
        viewModelScope.launch {
            val yol = runCatching { rotalar.rota(baslangic, varis) }
                .onFailure { olay(EkranOlayi.Mesaj(it.kullaniciMesaji())) }
                .getOrDefault(emptyList())
            _durum.update { it.copy(yukleniyor = false, yol = yol) }
        }
    }

    companion object {
        // Eski baglantilarla uyumlu ek adlari (degerler metin olarak gelir).
        const val EK_VARIS_ENLEM = "latitude"
        const val EK_VARIS_BOYLAM = "longitude"
        const val EK_VARIS_ADI = "ad"
        const val EK_BASLANGIC_ENLEM = "userLatitude"
        const val EK_BASLANGIC_BOYLAM = "userLongitude"

        private fun konum(k: SavedStateHandle, enlem: String, boylam: String): Konum? {
            val e = k.get<Any>(enlem)?.toString()?.toDoubleOrNull() ?: return null
            val b = k.get<Any>(boylam)?.toString()?.toDoubleOrNull() ?: return null
            return Konum(e, b)
        }
    }
}
