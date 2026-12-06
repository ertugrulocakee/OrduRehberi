package com.ocak.firebaseordu.ui.anasayfa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ocak.firebaseordu.data.repository.BildirimRepository
import com.ocak.firebaseordu.data.repository.OturumRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Ana ekran: okunmamis bildirim rozeti ve oturum islemleri. */
@HiltViewModel
class AnaSayfaViewModel @Inject constructor(
    private val oturum: OturumRepository,
    bildirimler: BildirimRepository,
) : ViewModel() {

    val benimUid: String get() = oturum.aktifUid.orEmpty()

    val okunmamis: StateFlow<Int> = bildirimler.bildirimler()
        .map { l -> l.count { !it.okundu } }
        .catch { emit(0) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    init {
        // Ad ve resim Kullanicilar'a yazilir: yorumlar, takip ve bildirimler bunu kullanir.
        viewModelScope.launch { oturum.profiliKaydet() }
    }

    fun cikisYap() = oturum.cikisYap()

    companion object {
        fun rozetMetni(sayi: Int): String? = when {
            sayi <= 0 -> null
            sayi > 9 -> "9+"
            else -> sayi.toString()
        }
    }
}
