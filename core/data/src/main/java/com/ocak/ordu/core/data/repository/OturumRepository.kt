package com.ocak.ordu.core.data.repository

import com.ocak.ordu.core.data.R
import com.ocak.ordu.core.data.metin.metin

import com.ocak.ordu.core.data.di.UygulamaKapsami
import com.ocak.ordu.core.domain.model.Kullanici
import com.ocak.ordu.core.data.medya.GorselDeposu

import android.net.Uri
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/** Giris yapilmadan yapilamayan islemlerde firlatilir; ekran giris sayfasina yonlendirebilir. */
class OturumGerekli(mesaj: String) : IllegalStateException(mesaj)

/** Kimlik dogrulama ve hesap islemleri. */
interface OturumRepository {
    /** Giris yapan kullanici (cikista null), canli. */
    val kullanici: StateFlow<Kullanici?>
    fun mevcut(): Kullanici?
    val aktifUid: String? get() = mevcut()?.uid

    /** Basarili giriste kullaniciyi dondurur; e-posta dogrulanmamissa oturumu kapatip hata firlatir. */
    suspend fun girisYap(eposta: String, sifre: String): Kullanici
    suspend fun kayitOl(ad: String, eposta: String, sifre: String, foto: Uri?)
    suspend fun sifreSifirlamaGonder(eposta: String)
    suspend fun epostaDegistir(yeniEposta: String)
    suspend fun sifreDegistir(yeniSifre: String)
    suspend fun hesabiSil()
    /** Herkese acik profil kaydini (Kullanicilar/{uid}) gunceller. */
    suspend fun profiliKaydet()
    fun cikisYap()
}

class EpostaDogrulanmadi : IllegalStateException() {
    override val message: String get() = metin(R.string.veri_eposta_dogrulanmadi)
}

@Singleton
class FirebaseOturumRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val gorseller: GorselDeposu,
    @UygulamaKapsami kapsam: CoroutineScope,
) : OturumRepository {

    override val kullanici: StateFlow<Kullanici?> = callbackFlow {
        val dinleyici = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.cevir()) }
        auth.addAuthStateListener(dinleyici)
        awaitClose { auth.removeAuthStateListener(dinleyici) }
    }.stateIn(kapsam, SharingStarted.WhileSubscribed(5_000), auth.currentUser?.cevir())

    override fun mevcut(): Kullanici? = auth.currentUser?.cevir()

    override suspend fun girisYap(eposta: String, sifre: String): Kullanici {
        val u = auth.signInWithEmailAndPassword(eposta.trim(), sifre).await().user ?: error(metin(R.string.veri_giris_yapilamadi))
        if (!u.isEmailVerified) { auth.signOut(); throw EpostaDogrulanmadi() }
        profiliKaydet()
        return u.cevir()
    }

    override suspend fun kayitOl(ad: String, eposta: String, sifre: String, foto: Uri?) {
        val u = auth.createUserWithEmailAndPassword(eposta.trim(), sifre).await().user ?: error(metin(R.string.veri_hesap_olusturulamadi))
        val resim = foto?.let { gorseller.yukle(it, "Userimages/${u.uid}/avatar.jpg", enFazla = 512) }
        u.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(ad).apply {
            if (resim != null) photoUri = Uri.parse(resim)
        }.build()).await()
        u.sendEmailVerification().await()
        // Dogrulanana kadar oturum acik kalmaz: giris ekranindan dogrulanmis hesapla girilir.
        auth.signOut()
    }

    override suspend fun sifreSifirlamaGonder(eposta: String) {
        auth.sendPasswordResetEmail(eposta.trim()).await()
    }

    override suspend fun epostaDegistir(yeniEposta: String) {
        val u = auth.currentUser ?: throw OturumGerekli(metin(R.string.veri_giris_yapmalisiniz))
        // Yeni adres dogrulaninca degisir; o zamana dek eski adres gecerlidir.
        u.verifyBeforeUpdateEmail(yeniEposta.trim()).await()
    }

    override suspend fun sifreDegistir(yeniSifre: String) {
        val u = auth.currentUser ?: throw OturumGerekli(metin(R.string.veri_giris_yapmalisiniz))
        u.updatePassword(yeniSifre).await()
    }

    override suspend fun hesabiSil() {
        val u = auth.currentUser ?: throw OturumGerekli(metin(R.string.veri_giris_yapmalisiniz))
        u.delete().await()
    }

    override suspend fun profiliKaydet() {
        val u = auth.currentUser ?: return
        runCatching {
            db.collection("Kullanicilar").document(u.uid).set(hashMapOf<String, Any>(
                "ad" to (u.displayName ?: "Ordu Gezgini"),
                "resim" to (u.photoUrl?.toString() ?: ""),
                "sonGiris" to Timestamp.now(),
            ), SetOptions.merge()).await()
        }
    }

    override fun cikisYap() = auth.signOut()

    private fun FirebaseUser.cevir() = Kullanici(
        uid = uid,
        ad = displayName?.takeIf { it.isNotBlank() } ?: "Ordu Gezgini",
        resim = photoUrl?.toString().orEmpty(),
        eposta = email.orEmpty(),
        epostaDogrulandi = isEmailVerified,
    )
}
