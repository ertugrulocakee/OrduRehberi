package com.ocak.ordu.feature.hesap

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.Kullanici
import com.ocak.ordu.core.data.repository.EpostaDogrulanmadi
import com.ocak.ordu.core.data.repository.OturumRepository
import com.ocak.ordu.core.ui.TemelViewModel
import com.ocak.ordu.core.ui.kullaniciMesaji

import android.net.Uri
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

sealed interface HesapOlayi {
    data class Mesaj(val metin: String) : HesapOlayi
    /** Giris basarili: ana sayfaya gec. */
    data object AnaSayfayaGec : HesapOlayi
    /** Oturum kapandi ya da hesap silindi: giris ekranina don. */
    data object GiriseDon : HesapOlayi
    data object Kapat : HesapOlayi
}

/** Giris, kayit ve hesap ayarlari ekranlarinin ortak ViewModel'i; dogrulama kurallari da burada. */
@HiltViewModel
class HesapViewModel @Inject constructor(
    private val oturum: OturumRepository,
) : TemelViewModel<HesapOlayi>() {

    val kullanici: StateFlow<Kullanici?> = oturum.kullanici

    private val _mesgul = MutableStateFlow(false)
    val mesgul: StateFlow<Boolean> = _mesgul.asStateFlow()

    /** Dogrulanmis oturum varsa giris ekrani atlanir. */
    val dogrulanmisOturumVar: Boolean get() = oturum.mevcut()?.epostaDogrulandi == true

    private fun is_(blok: suspend () -> Unit) {
        if (_mesgul.value) return
        _mesgul.value = true
        calistir({ HesapOlayi.Mesaj(it.kullaniciMesaji()) }) {
            try { blok() } finally { _mesgul.value = false }
        }
    }

    fun girisYap(eposta: String, sifre: String) {
        if (eposta.isBlank() || sifre.isBlank()) return olay(HesapOlayi.Mesaj(metin(MR.string.bos_kisim_birakmayin)))
        is_ {
            try {
                val k = oturum.girisYap(eposta, sifre)
                olay(HesapOlayi.Mesaj(metin(MR.string.hosgeldiniz, k.ad)))
                olay(HesapOlayi.AnaSayfayaGec)
            } catch (e: EpostaDogrulanmadi) {
                olay(HesapOlayi.Mesaj(metin(MR.string.hesabin_dogrulanmis_degil_lutfen_e)))
            }
        }
    }

    fun sifremiUnuttum(eposta: String) {
        if (eposta.isBlank()) return olay(HesapOlayi.Mesaj(metin(MR.string.e_mail_adresinizi_yazdiktan_sonra_bu)))
        is_ {
            oturum.sifreSifirlamaGonder(eposta)
            olay(HesapOlayi.Mesaj(metin(MR.string.sifre_sifirlama_e_postasi_gonderildi)))
        }
    }

    fun kayitOl(ad: String, soyad: String, eposta: String, sifre: String, sifreTekrar: String, foto: Uri?) {
        kayitHatasi(ad, soyad, eposta, sifre, sifreTekrar, foto != null)?.let { return olay(HesapOlayi.Mesaj(it)) }
        is_ {
            oturum.kayitOl("${ad.trim()} ${soyad.trim()}", eposta, sifre, foto)
            olay(HesapOlayi.Mesaj(metin(MR.string.hesap_dogrulama_postasi_gonderildi)))
            olay(HesapOlayi.Kapat)
        }
    }

    fun epostaDegistir(yeni: String) {
        if (!yeni.contains('@')) return olay(HesapOlayi.Mesaj(metin(MR.string.gecerli_bir_e_posta_adresi_yazin)))
        is_ {
            oturum.epostaDegistir(yeni)
            olay(HesapOlayi.Mesaj(metin(MR.string.yeni_adresinize_dogrulama_baglantisi)))
            oturum.cikisYap()
            olay(HesapOlayi.GiriseDon)
        }
    }

    fun sifreDegistir(sifre: String, tekrar: String) {
        sifreHatasi(sifre, tekrar)?.let { return olay(HesapOlayi.Mesaj(it)) }
        is_ {
            oturum.sifreDegistir(sifre)
            olay(HesapOlayi.Mesaj(metin(MR.string.sifreniz_basariyla_guncellendi)))
            olay(HesapOlayi.Kapat)
        }
    }

    fun hesabiSil() = is_ {
        oturum.hesabiSil()
        olay(HesapOlayi.Mesaj(metin(MR.string.kullanici_silindi)))
        olay(HesapOlayi.GiriseDon)
    }

    fun cikisYap() {
        oturum.cikisYap()
        olay(HesapOlayi.GiriseDon)
    }

    companion object {
        const val EN_KISA_SIFRE = 6

        fun sifreHatasi(sifre: String, tekrar: String): String? = when {
            sifre.length < EN_KISA_SIFRE -> metin(MR.string.sifre_en_az_karakter_olmali, EN_KISA_SIFRE)
            sifre != tekrar -> metin(MR.string.sifreler_birbiriyle_ayni_degil)
            else -> null
        }

        fun kayitHatasi(ad: String, soyad: String, eposta: String, sifre: String, tekrar: String, fotoVar: Boolean): String? = when {
            listOf(ad, soyad, eposta, sifre, tekrar).any { it.isBlank() } -> metin(MR.string.bos_yer_birakmayiniz)
            !fotoVar -> metin(MR.string.lutfen_bir_profil_fotografi_secin)
            !eposta.contains('@') -> metin(MR.string.gecerli_bir_e_posta_adresi_yazin)
            else -> sifreHatasi(sifre, tekrar)
        }
    }
}
