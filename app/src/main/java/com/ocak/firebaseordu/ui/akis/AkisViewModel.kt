package com.ocak.firebaseordu.ui.akis

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.data.repository.HikayeRepository
import com.ocak.firebaseordu.data.repository.SosyalRepository
import com.ocak.firebaseordu.domain.HikayeGrubu
import com.ocak.firebaseordu.domain.HikayeMantigi
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.domain.model.MekanKategorisi
import com.ocak.firebaseordu.ui.ortak.SosyalEylemViewModel
import com.ocak.ordu.core.data.repository.OturumRepository
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.core.ui.kullaniciMesaji

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AkisDurumu(
    val yukleniyor: Boolean = true,
    val liste: List<AkisGonderisi> = emptyList(),
    val filtre: String = AkisViewModel.HEPSI,
    val hata: String? = null,
) {
    val bosMesaji: String? get() = when {
        yukleniyor || liste.isNotEmpty() -> null
        filtre == AkisViewModel.TAKIP -> metin(MR.string.henuz_kimseyi_takip_etmiyorsun_nbir)
        else -> metin(MR.string.bu_kategoride_henuz_deneyim_yok_nilk)
    }
}

/** Sosyal akis: tum deneyimler, takip edilenler veya mekan turune gore filtre; ustte hikayeler. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AkisViewModel @Inject constructor(
    private val kayitli: SavedStateHandle,
    sosyal: SosyalRepository,
    oturum: OturumRepository,
    private val hikayeler: HikayeRepository,
) : SosyalEylemViewModel(sosyal, oturum) {

    val filtreler: List<String> = listOf(HEPSI, TAKIP) + MekanKategorisi.entries.map { it.deneyimTuru }
    private val filtre = kayitli.getStateFlow(FILTRE, HEPSI)
    private val yenileme = MutableStateFlow(0)

    private val gonderiler = yenileme.flatMapLatest {
        sosyal.akis().map { Result.success(it) }.catch { emit(Result.failure(it)) }
    }

    private val takipEdilenler = oturum.kullanici.flatMapLatest { k ->
        if (k == null) flowOf(emptySet()) else sosyal.profil(k.uid).map { it?.takipEdilenler.orEmpty().toSet() }.catch { emit(emptySet()) }
    }

    val durum: StateFlow<AkisDurumu> = combine(gonderiler, takipEdilenler, filtre) { r, takip, f ->
        val tum = r.getOrDefault(emptyList())
        val benim = benimUid
        AkisDurumu(
            yukleniyor = false,
            liste = when (f) {
                HEPSI -> tum
                TAKIP -> tum.filter { it.uid in takip || it.uid == benim }
                else -> tum.filter { it.deneyimTuru == f }
            },
            filtre = f,
            hata = r.exceptionOrNull()?.kullaniciMesaji(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AkisDurumu())

    /** Hikaye halkalari: yalnizca giris yapmis kullanicilar gorur (kurallar boyle). */
    val hikayeGruplari: StateFlow<List<HikayeGrubu>?> = oturum.kullanici.flatMapLatest { k ->
        if (k == null) flowOf(null)
        else hikayeler.hikayeler().map { HikayeMantigi.grupla(it, k.uid) }.catch { emit(emptyList()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun filtrele(f: String) { kayitli[FILTRE] = f }
    fun yenile() { yenileme.value++ }

    fun hikayeEklenebilirMi(): Boolean {
        if (benimUid == null) { olay(EkranOlayi.Mesaj(metin(MR.string.hikaye_paylasmak_icin_giris))); return false }
        return true
    }

    fun hikayeEkle(gorsel: Uri, metin: String) {
        olay(EkranOlayi.Mesaj(metin(MR.string.hikayen_yukleniyor)))
        calistir({ EkranOlayi.Mesaj(metin(MR.string.hikaye_yuklenemedi, it.kullaniciMesaji())) }) {
            hikayeler.ekle(gorsel, metin)
            olay(EkranOlayi.Mesaj(metin(MR.string.hikayen_paylasildi)))
        }
    }

    companion object {
        // Filtre anahtarlari (kaydedilen durum); ekranda filtreAdi() ile cevrilmis hali gosterilir.
        const val HEPSI = "Hepsi"
        const val TAKIP = "Takip Ettiklerim"

        fun filtreAdi(filtre: String): String = when (filtre) {
            HEPSI -> metin(MR.string.hepsi)
            TAKIP -> metin(MR.string.takip_ettiklerim)
            else -> MekanKategorisi.deneyimTurundenBul(filtre)?.baslik ?: filtre
        }
        private const val FILTRE = "filtre"
    }
}
