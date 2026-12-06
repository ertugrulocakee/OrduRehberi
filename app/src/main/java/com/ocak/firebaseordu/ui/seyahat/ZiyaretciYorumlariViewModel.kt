package com.ocak.firebaseordu.ui.seyahat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.ocak.firebaseordu.data.repository.OturumRepository
import com.ocak.firebaseordu.data.repository.ZiyaretciYorumRepository
import com.ocak.firebaseordu.domain.model.ZiyaretciYorumTuru
import com.ocak.firebaseordu.domain.model.ZiyaretciYorumu
import com.ocak.firebaseordu.ui.ortak.EkranOlayi
import com.ocak.firebaseordu.ui.ortak.TemelViewModel
import com.ocak.firebaseordu.ui.ortak.kullaniciMesaji
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Ekrandaki yorum: kullanicinin kendi yorumuysa silinebilir. */
data class ZiyaretciYorumSatiri(val yorum: ZiyaretciYorumu, val silinebilir: Boolean)

data class ZiyaretciYorumlariDurumu(
    val yukleniyor: Boolean = true,
    val satirlar: List<ZiyaretciYorumSatiri> = emptyList(),
    val hata: String? = null,
) {
    val bos get() = !yukleniyor && hata == null && satirlar.isEmpty()
}

@HiltViewModel
class ZiyaretciYorumlariViewModel @Inject constructor(
    kayitli: SavedStateHandle,
    private val yorumlar: ZiyaretciYorumRepository,
    oturum: OturumRepository,
) : TemelViewModel<EkranOlayi>() {

    val tur: ZiyaretciYorumTuru = requireNotNull(ZiyaretciYorumTuru.bul(kayitli[EK_TUR]))
    private val belgeId: String = kayitli.get<String>(EK_ID).orEmpty()

    val durum: StateFlow<ZiyaretciYorumlariDurumu> =
        combine(yorumlar.yorumlar(tur, belgeId), oturum.kullanici) { liste, k ->
            ZiyaretciYorumlariDurumu(false, liste.map { ZiyaretciYorumSatiri(it, k != null && it.kullaniciUid == k.uid) })
        }
            .catch { emit(ZiyaretciYorumlariDurumu(false, hata = it.kullaniciMesaji())) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ZiyaretciYorumlariDurumu())

    fun sil(yorum: ZiyaretciYorumu) = calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
        yorumlar.sil(tur, belgeId, yorum.id)
        olay(EkranOlayi.Mesaj("Yorum başarıyla silindi."))
    }

    companion object {
        const val EK_TUR = "yorumTuru"
        const val EK_ID = "belgeId"
    }
}
