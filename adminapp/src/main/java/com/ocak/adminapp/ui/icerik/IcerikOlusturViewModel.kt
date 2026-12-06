package com.ocak.adminapp.ui.icerik

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import com.ocak.adminapp.data.repository.KatalogRepository
import com.ocak.adminapp.domain.IcerikSablonlari
import com.ocak.adminapp.domain.tekil
import com.ocak.adminapp.domain.model.KatalogTuru
import com.ocak.adminapp.domain.model.Konum
import com.ocak.adminapp.ui.ortak.TemelViewModel
import com.ocak.adminapp.ui.ortak.kullaniciMesaji
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Formun ekran donmesinde kaybolmamasi gereken kismi; metin kutulari zaten kendini korur. */
data class OlusturmaDurumu(
    /** Firestore alani -> secilen dosyanin adresi. */
    val dosyalar: Map<String, String> = emptyMap(),
    val konum: Konum? = null,
    /** Tarih / saat gibi diyalogla secilen degerler (alan -> metin). */
    val secimler: Map<String, String> = emptyMap(),
    val kaydediliyor: Boolean = false,
)

sealed interface OlusturmaOlayi {
    data class Mesaj(val metin: String) : OlusturmaOlayi
    /** Form tamam, yalnizca konum eksik: harita acilir. */
    data object KonumSec : OlusturmaOlayi
    data object Kaydedildi : OlusturmaOlayi
}

/** Tum "yeni icerik" formlarinin ortak ViewModel'i: dosya ve konum secimi, dogrulama, yukleme. */
@HiltViewModel
class IcerikOlusturViewModel @Inject constructor(
    private val kayitli: SavedStateHandle,
    private val katalog: KatalogRepository,
) : TemelViewModel<OlusturmaOlayi>() {

    val tur: KatalogTuru = requireNotNull(KatalogTuru.bul(kayitli[EK_TUR])) { "Form tur bilgisi olmadan acildi" }
    val sablon = IcerikSablonlari.sablon(tur)

    private val _durum = MutableStateFlow(
        OlusturmaDurumu(
            dosyalar = kayitli.get<HashMap<String, String>>(DOSYALAR).orEmpty(),
            konum = kayitli.get<DoubleArray>(KONUM)?.let { Konum(it[0], it[1]) },
            secimler = kayitli.get<HashMap<String, String>>(SECIMLER).orEmpty(),
        )
    )
    val durum: StateFlow<OlusturmaDurumu> = _durum.asStateFlow()

    /** Galeri acilirken hangi alan icin secim yapildigi (surec olurse da korunur). */
    var bekleyenDosya: String?
        get() = kayitli[BEKLEYEN]
        set(v) { kayitli[BEKLEYEN] = v }

    fun dosyaSec(uri: Uri) {
        val alan = bekleyenDosya ?: return
        bekleyenDosya = null
        _durum.update { it.copy(dosyalar = it.dosyalar + (alan to uri.toString())) }
        kayitli[DOSYALAR] = HashMap(_durum.value.dosyalar)
    }

    fun konumSec(k: Konum) {
        _durum.update { it.copy(konum = k) }
        kayitli[KONUM] = doubleArrayOf(k.enlem, k.boylam)
    }

    fun secim(alan: String, deger: String) {
        _durum.update { it.copy(secimler = it.secimler + (alan to deger)) }
        kayitli[SECIMLER] = HashMap(_durum.value.secimler)
    }

    /**
     * Formdaki alanlar dogrulanir; yalnizca konum eksikse harita istenir. Diyalog secimleri
     * ([secim]) kayda kendiliginden girmez: form onlari istedigi bicimde [form]'a koyar.
     */
    fun kaydet(alanlar: Map<String, Any>, istegeBagli: Set<String> = emptySet()) {
        val d = _durum.value
        if (d.kaydediliyor) return
        when (val eksik = IcerikSablonlari.eksik(sablon, alanlar, d.dosyalar.keys, d.konum != null, istegeBagli)) {
            null -> Unit
            IcerikSablonlari.Eksik.KONUM -> return olay(OlusturmaOlayi.KonumSec)
            else -> return olay(OlusturmaOlayi.Mesaj(eksik.mesaj))
        }
        val konumAlanlari = d.konum?.let { mapOf("latitude" to it.enlem.toString(), "longitude" to it.boylam.toString()) }.orEmpty()
        _durum.update { it.copy(kaydediliyor = true) }
        calistir({ OlusturmaOlayi.Mesaj(it.kullaniciMesaji()) }) {
            try {
                katalog.olustur(tur, alanlar + konumAlanlari, d.dosyalar.mapKeys { sablon.dosya(it.key) }.mapValues { Uri.parse(it.value) })
                olay(OlusturmaOlayi.Mesaj("${tur.tekil} eklendi"))
                olay(OlusturmaOlayi.Kaydedildi)
            } finally {
                _durum.update { it.copy(kaydediliyor = false) }
            }
        }
    }

    companion object {
        const val EK_TUR = "tur"
        private const val DOSYALAR = "dosyalar"
        private const val KONUM = "konum"
        private const val SECIMLER = "secimler"
        private const val BEKLEYEN = "bekleyenDosya"
    }
}
