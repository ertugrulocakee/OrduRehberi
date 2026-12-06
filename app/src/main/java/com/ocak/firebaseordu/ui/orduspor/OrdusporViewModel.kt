package com.ocak.firebaseordu.ui.orduspor

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.data.repository.OrdusporRepository
import com.ocak.firebaseordu.domain.OrdusporMantigi
import com.ocak.firebaseordu.domain.model.Mac
import com.ocak.firebaseordu.domain.model.Tahmin
import com.ocak.firebaseordu.domain.model.TahminKrali
import com.ocak.firebaseordu.domain.model.TribunMesaji
import com.ocak.ordu.core.data.repository.OturumRepository
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.core.ui.TemelViewModel
import com.ocak.ordu.core.ui.kullaniciMesaji

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Siradaki macin tahmin karti: ekrandaki sayaclar ev sahibi / deplasman sirasindadir. */
data class TahminPaneli(
    val mac: Mac? = null,
    val tahminler: List<Tahmin> = emptyList(),
    val benim: Tahmin? = null,
    val evGol: Int = 0,
    val depGol: Int = 0,
    val kaydediliyor: Boolean = false,
) {
    val dagilim get() = OrdusporMantigi.tahminDagilimi(tahminler)
    val benimMetni: String get() {
        val m = mac ?: return ""
        val t = benim ?: return metin(MR.string.henuz_tahmin_yapmadin)
        return metin(MR.string.kayitli_tahminin, m.evSahibi, m.evGolu(t), m.depGolu(t), m.deplasman)
    }
}

private fun Mac.evGolu(t: Tahmin) = if (icSaha) t.ordusporGol else t.rakipGol
private fun Mac.depGolu(t: Tahmin) = if (icSaha) t.rakipGol else t.ordusporGol

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class OrdusporViewModel @Inject constructor(
    private val repo: OrdusporRepository,
    private val oturum: OturumRepository,
) : TemelViewModel<EkranOlayi>() {

    val benimUid: String? get() = oturum.aktifUid

    val maclar: StateFlow<List<Mac>> = repo.maclar()
        .catch { olay(EkranOlayi.Mesaj(it.kullaniciMesaji())); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val siradaki = maclar.map { OrdusporMantigi.siradakiMac(it, System.currentTimeMillis()) }
        .distinctUntilChanged { a, b -> a?.id == b?.id && a == b }

    /** Kullanici sayaclara dokunduysa kayitli tahmin sayaclarin uzerine yazilmaz. */
    private val sayac = MutableStateFlow<Pair<Int, Int>?>(null)
    private val kaydediliyor = MutableStateFlow(false)

    private val tahminler = siradaki.map { it?.id }.distinctUntilChanged().onEach { sayac.value = null }
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repo.tahminler(id).catch { emit(emptyList()) } }

    val tahmin: StateFlow<TahminPaneli> = combine(siradaki, tahminler, sayac, kaydediliyor) { m, t, s, k ->
        val benim = t.firstOrNull { it.uid == benimUid }
        val (ev, dep) = s ?: if (m != null && benim != null) m.evGolu(benim) to m.depGolu(benim) else 0 to 0
        TahminPaneli(m, t, benim, ev, dep, k)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TahminPaneli())

    val tribun: StateFlow<List<TribunMesaji>?> = repo.tribun()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val krallar: StateFlow<List<TahminKrali>> = maclar
        .map { OrdusporMantigi.oynananlar(it) }.distinctUntilChanged()
        .mapLatest { runCatching { repo.tahminKrallari(it) }.getOrDefault(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _tarihce = MutableStateFlow<String?>(null)
    val tarihce: StateFlow<String?> = _tarihce.asStateFlow()

    private val _tribunGonderiliyor = MutableStateFlow(false)
    val tribunGonderiliyor: StateFlow<Boolean> = _tribunGonderiliyor.asStateFlow()
    private val _tribunTemizle = MutableStateFlow(0)
    /** Her basarili gonderimde artar; ekran metin kutusunu temizler. */
    val tribunTemizle: StateFlow<Int> = _tribunTemizle.asStateFlow()

    init {
        calistir { _tarihce.value = runCatching { repo.kulupTarihcesi() }.getOrNull() }
    }

    fun sayacDegistir(ev: Int = 0, dep: Int = 0) {
        val p = tahmin.value
        sayac.value = (p.evGol + ev).coerceIn(0, 15) to (p.depGol + dep).coerceIn(0, 15)
    }

    fun tahminiKaydet() {
        val p = tahmin.value
        val m = p.mac ?: return
        if (benimUid == null) return olay(EkranOlayi.Mesaj(metin(MR.string.tahmin_yapmak_icin_giris)))
        if (!OrdusporMantigi.tahminAcik(m, System.currentTimeMillis())) return olay(EkranOlayi.Mesaj(metin(MR.string.bu_mac_icin_tahminler_kapandi)))
        val ordusporGol = if (m.icSaha) p.evGol else p.depGol
        val rakipGol = if (m.icSaha) p.depGol else p.evGol
        kaydediliyor.value = true
        calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
            try {
                repo.tahminKaydet(m.id, ordusporGol, rakipGol)
                sayac.value = null
                olay(EkranOlayi.Mesaj(metin(MR.string.tahminin_kaydedildi_bol_sans)))
            } finally { kaydediliyor.value = false }
        }
    }

    fun tribuneYaz(metin: String) {
        val m = metin.trim()
        if (m.isEmpty() || _tribunGonderiliyor.value) return
        _tribunGonderiliyor.value = true
        calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
            try {
                repo.tribuneYaz(m)
                _tribunTemizle.update { it + 1 }
            } finally { _tribunGonderiliyor.value = false }
        }
    }

    fun tribunBegen(m: TribunMesaji, begen: Boolean) =
        calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) { repo.tribunBegen(m.id, begen) }

    fun tribunSil(m: TribunMesaji) =
        calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) { repo.tribunSil(m.id) }
}
