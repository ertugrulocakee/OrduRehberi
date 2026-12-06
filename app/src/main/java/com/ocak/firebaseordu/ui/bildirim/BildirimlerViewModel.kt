package com.ocak.firebaseordu.ui.bildirim

import androidx.lifecycle.viewModelScope
import com.ocak.firebaseordu.data.repository.BildirimRepository
import com.ocak.firebaseordu.domain.model.Bildirim
import com.ocak.firebaseordu.ui.ortak.EkranOlayi
import com.ocak.firebaseordu.ui.ortak.TemelViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class BildirimlerDurumu(val yukleniyor: Boolean = true, val liste: List<Bildirim> = emptyList()) {
    val bos get() = !yukleniyor && liste.isEmpty()
}

/** Ekran acikken gelen okunmamis bildirimler bir kez okundu isaretlenir. */
@HiltViewModel
class BildirimlerViewModel @Inject constructor(
    private val repo: BildirimRepository,
) : TemelViewModel<EkranOlayi>() {

    private var okunduIsaretlendi = false

    val durum: StateFlow<BildirimlerDurumu> = repo.bildirimler()
        .onEach { l ->
            if (!okunduIsaretlendi && l.isNotEmpty()) {
                okunduIsaretlendi = true
                calistir { runCatching { repo.hepsiniOkunduYap(l) } }
            }
        }
        .map { BildirimlerDurumu(false, it) }
        .catch { emit(BildirimlerDurumu(false)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BildirimlerDurumu())

    fun sil(b: Bildirim) = calistir({ EkranOlayi.Mesaj("Bildirim silinemedi") }) { repo.sil(b.id) }
}
