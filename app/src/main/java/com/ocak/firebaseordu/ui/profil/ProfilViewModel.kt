package com.ocak.firebaseordu.ui.profil

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.data.repository.DegerlendirmeRepository
import com.ocak.firebaseordu.data.repository.SosyalRepository
import com.ocak.firebaseordu.domain.Degerlendirme
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.domain.model.KullaniciProfili
import com.ocak.firebaseordu.domain.model.Mekan
import com.ocak.firebaseordu.domain.model.ProfilIstatistikleri
import com.ocak.firebaseordu.domain.model.Rozet
import com.ocak.ordu.core.data.repository.OturumRepository
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.core.ui.TemelViewModel
import com.ocak.ordu.core.ui.kullaniciMesaji

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class ProfilDurumu(
    val uid: String = "",
    val benimUid: String? = null,
    val profil: KullaniciProfili? = null,
    val gonderiler: List<AkisGonderisi> = emptyList(),
    val degerlendirmeler: List<Degerlendirme> = emptyList(),
    val favoriler: List<Mekan>? = null,
    val favoriSekmesi: Boolean = false,
    val yenileniyor: Boolean = false,
    val takipIslemi: Boolean = false,
) {
    val girisYok get() = uid.isBlank()
    val kendiProfilim get() = uid.isNotBlank() && uid == benimUid
    val takipciler get() = profil?.takipciler.orEmpty()
    val takipte get() = benimUid != null && benimUid in takipciler
    val ad get() = profil?.ad?.takeIf { it.isNotBlank() } ?: gonderiler.firstOrNull()?.kullaniciAdi?.takeIf { it.isNotBlank() } ?: metin(MR.string.ordu_gezgini)
    val resim get() = profil?.resim?.takeIf { it.isNotBlank() } ?: gonderiler.firstOrNull()?.kullaniciResmi.orEmpty()
    val istatistik: ProfilIstatistikleri get() =
        Hesaplamalar.istatistikHesapla(gonderiler, takipciler.size, profil?.takipEdilenler.orEmpty().size, degerlendirmeler)
    val rozetler: List<Rozet> get() = Hesaplamalar.rozetler(istatistik)
}

/** Bir gezginin profili: istatistikler, rozetler, takip, paylasimlar ve (kendi profilinde) favori mekanlar. */
@HiltViewModel
class ProfilViewModel @Inject constructor(
    private val kayitli: SavedStateHandle,
    private val sosyal: SosyalRepository,
    private val degerlendirmeler: DegerlendirmeRepository,
    private val oturum: OturumRepository,
) : TemelViewModel<EkranOlayi>() {

    /** Profil sahibi; verilmezse oturumdaki kullanici. */
    private val uid: String = kayitli.get<String>(ProfilFragment.UID)?.takeIf { it.isNotBlank() } ?: oturum.aktifUid.orEmpty()
    private val yuklenen = MutableStateFlow(ProfilDurumu(uid = uid))
    private val favoriSekmesi = kayitli.getStateFlow(FAVORI, false)
    private val profil = if (uid.isBlank()) emptyFlow() else sosyal.profil(uid).catch { emit(null) }

    val durum: StateFlow<ProfilDurumu> = combine(yuklenen, profil, favoriSekmesi, oturum.kullanici) { d, p, fav, k ->
        d.copy(profil = p ?: d.profil, favoriSekmesi = fav, benimUid = k?.uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfilDurumu(uid = uid, benimUid = oturum.aktifUid))

    init { if (uid.isNotBlank()) yenile() }

    fun yenile() {
        if (uid.isBlank()) return
        yuklenen.value = yuklenen.value.copy(yenileniyor = true)
        calistir {
            val g = runCatching { sosyal.kullaniciGonderileri(uid) }
                .onFailure { olay(EkranOlayi.Mesaj(it.kullaniciMesaji())) }.getOrNull()
            val d = runCatching { degerlendirmeler.kullanicininkiler(uid) }.getOrNull()
            yuklenen.value = yuklenen.value.copy(
                gonderiler = g ?: yuklenen.value.gonderiler,
                degerlendirmeler = d ?: yuklenen.value.degerlendirmeler,
                yenileniyor = false,
            )
            if (favoriSekmesi.value) favorileriYukle()
        }
    }

    fun sekmeSec(favori: Boolean) {
        kayitli[FAVORI] = favori
        if (favori) favorileriYukle()
    }

    private fun favorileriYukle() = calistir {
        val f = runCatching { sosyal.favoriListesi(uid) }.getOrDefault(emptyList())
        yuklenen.value = yuklenen.value.copy(favoriler = f)
    }

    fun takipDegistir() {
        val d = durum.value
        if (d.benimUid == null || d.kendiProfilim || d.takipIslemi) return
        val takipEt = !d.takipte
        yuklenen.value = yuklenen.value.copy(takipIslemi = true)
        calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
            try {
                sosyal.takipEt(uid, takipEt)
                olay(EkranOlayi.Mesaj(if (takipEt) metin(MR.string.takip_ediliyor, d.ad) else metin(MR.string.takip_birakildi)))
            } finally {
                yuklenen.value = yuklenen.value.copy(takipIslemi = false)
            }
        }
    }

    fun favoriDegistir(mekan: Mekan, ekle: Boolean) = calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
        sosyal.favoriDegistir(mekan, ekle)
        favorileriYukle()
    }

    private companion object { const val FAVORI = "favoriSekmesi" }
}
