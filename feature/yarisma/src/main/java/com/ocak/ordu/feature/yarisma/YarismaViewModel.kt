package com.ocak.ordu.feature.yarisma

import com.ocak.ordu.core.ui.sinavUnvani

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.data.repository.YarismaRepository
import com.ocak.ordu.core.domain.model.Sinav
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.core.ui.TemelViewModel
import com.ocak.ordu.core.ui.kullaniciMesaji

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** "Ne kadar Ordulusun?" testi: sorular Firestore'dan, cevaplar ve sonuc ekran donse de korunur. */
@HiltViewModel
class YarismaViewModel @Inject constructor(
    private val kayitli: SavedStateHandle,
    yarisma: YarismaRepository,
) : TemelViewModel<EkranOlayi>() {

    val sinav: StateFlow<Sinav?> = yarisma.sinav()
        .catch { olay(EkranOlayi.Mesaj(it.kullaniciMesaji())) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Sonuc metni ("80 / 100\nOrdu'yu cok iyi taniyorsun"); henuz bitirilmediyse null. */
    val sonuc: StateFlow<String?> = kayitli.getStateFlow(SONUC, null)

    private val cevaplar: HashMap<Int, String>
        get() = kayitli.get<HashMap<Int, String>>(CEVAPLAR) ?: hashMapOf()

    /** Soru sirasi -> secilen sik harfi; ekran yeniden kurulunca secimleri geri yukler. */
    val secimler: Map<Int, String> get() = cevaplar

    fun cevapla(soru: Int, sik: String) {
        kayitli[CEVAPLAR] = HashMap(cevaplar).apply { put(soru, sik) }
    }

    fun bitir() {
        val s = sinav.value ?: return
        val c = cevaplar
        if (c.size < s.sorular.size) return olay(EkranOlayi.Mesaj(metin(MR.string.cozulmemis_soru_var)))
        val puan = s.puanla(c)
        kayitli[SONUC] = "$puan / 100\n${sinavUnvani(puan)}"
    }

    private companion object {
        const val CEVAPLAR = "cevaplar"
        const val SONUC = "sonuc"
    }
}
