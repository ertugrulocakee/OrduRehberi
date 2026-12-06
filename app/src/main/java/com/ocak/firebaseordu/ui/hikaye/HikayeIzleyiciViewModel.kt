package com.ocak.firebaseordu.ui.hikaye

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.data.repository.HikayeRepository
import com.ocak.firebaseordu.domain.Hikaye
import com.ocak.firebaseordu.domain.HikayeGrubu
import com.ocak.firebaseordu.domain.HikayeMantigi
import com.ocak.ordu.core.data.repository.OturumRepository
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.core.ui.TemelViewModel

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** Izleyicinin oynatacagi hikaye gruplari; ekran donse de bir kez yuklenir. */
data class HikayeOynatma(val gruplar: List<HikayeGrubu>, val baslangicGrubu: Int)

@HiltViewModel
class HikayeIzleyiciViewModel @Inject constructor(
    kayitli: SavedStateHandle,
    private val repo: HikayeRepository,
    private val oturum: OturumRepository,
) : TemelViewModel<EkranOlayi>() {

    val benimUid: String? get() = oturum.aktifUid
    private val baslangicUid: String = kayitli.get<String>(HikayeIzleyiciActivity.UID).orEmpty()

    private val _oynatma = MutableStateFlow<HikayeOynatma?>(null)
    val oynatma: StateFlow<HikayeOynatma?> = _oynatma.asStateFlow()

    init {
        calistir {
            val gruplar = HikayeMantigi.grupla(runCatching { repo.aktifler() }.getOrDefault(emptyList()), benimUid)
            if (gruplar.isEmpty()) {
                olay(EkranOlayi.Mesaj(metin(MR.string.hikayenin_suresi_dolmus)))
                olay(EkranOlayi.Kapat)
            } else {
                _oynatma.value = HikayeOynatma(gruplar, gruplar.indexOfFirst { it.uid == baslangicUid }.coerceAtLeast(0))
            }
        }
    }

    fun gordum(h: Hikaye) {
        if (h.uid != benimUid) calistir { runCatching { repo.gordum(h) } }
    }

    fun sil(h: Hikaye) = calistir({ EkranOlayi.Mesaj(metin(MR.string.silinemedi_2)) }) {
        repo.sil(h)
        olay(EkranOlayi.Mesaj(metin(MR.string.hikaye_silindi)))
        olay(EkranOlayi.Kapat)
    }
}
