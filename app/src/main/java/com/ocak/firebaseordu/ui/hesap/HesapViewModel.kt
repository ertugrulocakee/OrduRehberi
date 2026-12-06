package com.ocak.firebaseordu.ui.hesap

import android.net.Uri
import com.ocak.firebaseordu.data.repository.EpostaDogrulanmadi
import com.ocak.firebaseordu.data.repository.OturumRepository
import com.ocak.firebaseordu.domain.model.Kullanici
import com.ocak.firebaseordu.ui.ortak.TemelViewModel
import com.ocak.firebaseordu.ui.ortak.kullaniciMesaji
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
        if (eposta.isBlank() || sifre.isBlank()) return olay(HesapOlayi.Mesaj("Boş kısım bırakmayın !"))
        is_ {
            try {
                val k = oturum.girisYap(eposta, sifre)
                olay(HesapOlayi.Mesaj("Hoşgeldiniz ${k.ad} !"))
                olay(HesapOlayi.AnaSayfayaGec)
            } catch (e: EpostaDogrulanmadi) {
                olay(HesapOlayi.Mesaj("Hesabın doğrulanmış değil. Lütfen e-postandaki bağlantıyla doğrula"))
            }
        }
    }

    fun sifremiUnuttum(eposta: String) {
        if (eposta.isBlank()) return olay(HesapOlayi.Mesaj("E-mail adresinizi yazdıktan sonra bu butona tıklayınız!"))
        is_ {
            oturum.sifreSifirlamaGonder(eposta)
            olay(HesapOlayi.Mesaj("Şifre sıfırlama e-postası gönderildi!"))
        }
    }

    fun kayitOl(ad: String, soyad: String, eposta: String, sifre: String, sifreTekrar: String, foto: Uri?) {
        kayitHatasi(ad, soyad, eposta, sifre, sifreTekrar, foto != null)?.let { return olay(HesapOlayi.Mesaj(it)) }
        is_ {
            oturum.kayitOl("${ad.trim()} ${soyad.trim()}", eposta, sifre, foto)
            olay(HesapOlayi.Mesaj("Hesap doğrulama postası gönderildi! Doğruladıktan sonra giriş yapabilirsiniz."))
            olay(HesapOlayi.Kapat)
        }
    }

    fun epostaDegistir(yeni: String) {
        if (!yeni.contains('@')) return olay(HesapOlayi.Mesaj("Geçerli bir e-posta adresi yazın"))
        is_ {
            oturum.epostaDegistir(yeni)
            olay(HesapOlayi.Mesaj("Yeni adresinize doğrulama bağlantısı gönderildi. Onayladığınızda adresiniz güncellenecek."))
            oturum.cikisYap()
            olay(HesapOlayi.GiriseDon)
        }
    }

    fun sifreDegistir(sifre: String, tekrar: String) {
        sifreHatasi(sifre, tekrar)?.let { return olay(HesapOlayi.Mesaj(it)) }
        is_ {
            oturum.sifreDegistir(sifre)
            olay(HesapOlayi.Mesaj("Şifreniz başarıyla güncellendi!"))
            olay(HesapOlayi.Kapat)
        }
    }

    fun hesabiSil() = is_ {
        oturum.hesabiSil()
        olay(HesapOlayi.Mesaj("Kullanıcı silindi!"))
        olay(HesapOlayi.GiriseDon)
    }

    fun cikisYap() {
        oturum.cikisYap()
        olay(HesapOlayi.GiriseDon)
    }

    companion object {
        const val EN_KISA_SIFRE = 6

        fun sifreHatasi(sifre: String, tekrar: String): String? = when {
            sifre.length < EN_KISA_SIFRE -> "Şifre en az $EN_KISA_SIFRE karakter olmalı"
            sifre != tekrar -> "Şifreler birbiriyle aynı değil"
            else -> null
        }

        fun kayitHatasi(ad: String, soyad: String, eposta: String, sifre: String, tekrar: String, fotoVar: Boolean): String? = when {
            listOf(ad, soyad, eposta, sifre, tekrar).any { it.isBlank() } -> "Boş yer bırakmayınız!"
            !fotoVar -> "Lütfen bir profil fotoğrafı seçin"
            !eposta.contains('@') -> "Geçerli bir e-posta adresi yazın"
            else -> sifreHatasi(sifre, tekrar)
        }
    }
}
