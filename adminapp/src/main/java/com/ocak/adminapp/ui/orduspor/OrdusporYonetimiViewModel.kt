package com.ocak.adminapp.ui.orduspor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.ocak.adminapp.data.repository.OrdusporYonetimRepository
import com.ocak.adminapp.domain.model.Mac
import com.ocak.adminapp.ui.ortak.TemelViewModel
import com.ocak.adminapp.ui.ortak.kullaniciMesaji
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

sealed interface OrdusporOlayi {
    data class Mesaj(val metin: String) : OrdusporOlayi
    /** Mac eklendi: form temizlenir. */
    data object MacEklendi : OrdusporOlayi
    data class TarihceDuzenle(val metin: String) : OrdusporOlayi
}

data class MacFormu(val tarihMs: Long? = null, val kaydediliyor: Boolean = false)

/** Orduspor yonetimi: mac ekleme, skor, silme ve kulup tarihcesi. */
@HiltViewModel
class OrdusporYonetimiViewModel @Inject constructor(
    private val kayitli: SavedStateHandle,
    private val repo: OrdusporYonetimRepository,
) : TemelViewModel<OrdusporOlayi>() {

    val maclar: StateFlow<List<Mac>> = repo.maclar()
        .catch { olay(OrdusporOlayi.Mesaj(it.kullaniciMesaji())); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _form = MutableStateFlow(MacFormu(tarihMs = kayitli[TARIH]))
    val form: StateFlow<MacFormu> = _form.asStateFlow()

    private fun hata(e: Throwable) = OrdusporOlayi.Mesaj(e.kullaniciMesaji())

    fun tarihSec(ms: Long) {
        kayitli[TARIH] = ms
        _form.update { it.copy(tarihMs = ms) }
    }

    fun macEkle(rakip: String, lig: String, stat: String, icSaha: Boolean) {
        val tarih = _form.value.tarihMs
        if (rakip.isBlank() || tarih == null) return olay(OrdusporOlayi.Mesaj("Rakip ve maç tarihi zorunludur"))
        if (_form.value.kaydediliyor) return
        _form.update { it.copy(kaydediliyor = true) }
        calistir(::hata) {
            try {
                repo.macEkle(rakip.trim(), lig.trim(), stat.trim(), icSaha, tarih)
                kayitli[TARIH] = null
                _form.update { it.copy(tarihMs = null) }
                olay(OrdusporOlayi.Mesaj("Maç eklendi"))
                olay(OrdusporOlayi.MacEklendi)
            } finally {
                _form.update { it.copy(kaydediliyor = false) }
            }
        }
    }

    fun skorGir(mac: Mac, orduspor: String, rakip: String) {
        val o = orduspor.trim().toLongOrNull()
        val r = rakip.trim().toLongOrNull()
        if (o == null || r == null || o < 0 || r < 0) return olay(OrdusporOlayi.Mesaj("İki skoru da girin"))
        calistir(::hata) {
            repo.skorGir(mac.id, o, r)
            olay(OrdusporOlayi.Mesaj("Skor kaydedildi; tahmin puanları otomatik hesaplanır"))
        }
    }

    fun skoruTemizle(mac: Mac) = calistir(::hata) { repo.skoruTemizle(mac.id) }

    fun macSil(mac: Mac) = calistir(::hata) {
        repo.macSil(mac.id)
        olay(OrdusporOlayi.Mesaj("Maç silindi"))
    }

    /** Tarihceyi okuyup duzenleme penceresini actirir. */
    fun tarihceyiAc() = calistir(::hata) { olay(OrdusporOlayi.TarihceDuzenle(repo.tarihce())) }

    fun tarihceKaydet(metin: String) = calistir(::hata) {
        repo.tarihceKaydet(metin)
        olay(OrdusporOlayi.Mesaj("Tarihçe güncellendi"))
    }

    private companion object { const val TARIH = "macTarihi" }
}
