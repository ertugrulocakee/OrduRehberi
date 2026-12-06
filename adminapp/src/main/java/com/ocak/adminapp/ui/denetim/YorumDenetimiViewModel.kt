package com.ocak.adminapp.ui.denetim

import androidx.lifecycle.SavedStateHandle
import com.ocak.adminapp.data.repository.DenetimRepository
import com.ocak.adminapp.domain.model.DenetimKaydi
import com.ocak.adminapp.ui.ortak.EkranOlayi
import com.ocak.adminapp.ui.ortak.TemelViewModel
import com.ocak.adminapp.ui.ortak.kullaniciMesaji
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class DenetimDurumu(
    val sikayetModu: Boolean = true,
    val yukleniyor: Boolean = true,
    val kayitlar: List<DenetimKaydi> = emptyList(),
) {
    val bosMesaji: String? get() = when {
        yukleniyor || kayitlar.isNotEmpty() -> null
        sikayetModu -> "Bekleyen şikâyet yok 🎉"
        else -> "Henüz yorum yok"
    }
    val sikayetSekmesi get() = if (sikayetModu && !yukleniyor) "Şikâyetler (${kayitlar.size})" else "Şikâyetler"
}

/**
 * Ziyaretci uygulamasindaki degerlendirmelerin denetimi:
 * sikayet edilen yorumlar ya da tum iceriklerdeki en yeni yorumlar.
 */
@HiltViewModel
class YorumDenetimiViewModel @Inject constructor(
    private val kayitli: SavedStateHandle,
    private val repo: DenetimRepository,
) : TemelViewModel<EkranOlayi>() {

    private val _durum = MutableStateFlow(DenetimDurumu(sikayetModu = kayitli[MOD] ?: true))
    val durum: StateFlow<DenetimDurumu> = _durum.asStateFlow()
    private var yukleme: Job? = null

    init { yenile() }

    fun modSec(sikayetler: Boolean) {
        if (sikayetler == _durum.value.sikayetModu) return
        kayitli[MOD] = sikayetler
        _durum.update { it.copy(sikayetModu = sikayetler, kayitlar = emptyList()) }
        yenile()
    }

    fun yenile() {
        val mod = _durum.value.sikayetModu
        yukleme?.cancel()
        _durum.update { it.copy(yukleniyor = true) }
        yukleme = calistir({ EkranOlayi.Mesaj("Yüklenemedi: ${it.kullaniciMesaji()}\nYönetici hesabıyla giriş yaptığınızdan emin olun.") }) {
            try {
                val liste = if (mod) repo.sikayetler() else repo.sonYorumlar()
                _durum.update { it.copy(kayitlar = liste) }
            } finally {
                _durum.update { it.copy(yukleniyor = false) }
            }
        }
    }

    /** Yorumu ve ayni yoruma ait tum acik sikayetleri siler. */
    fun yorumuSil(k: DenetimKaydi) = calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
        val sikayetler = _durum.value.kayitlar.filter { it.sikayet && it.ayniYorum(k) }.mapNotNull { it.sikayetId }
        repo.yorumuSil(k, sikayetler)
        olay(EkranOlayi.Mesaj("Yorum silindi"))
        yenile()
    }

    fun sikayetiKapat(k: DenetimKaydi) {
        val id = k.sikayetId ?: return
        calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
            repo.sikayetiKapat(id)
            olay(EkranOlayi.Mesaj("Şikâyet kapatıldı, yorum yerinde kaldı"))
            yenile()
        }
    }

    private companion object { const val MOD = "sikayetModu" }
}
