package com.ocak.adminapp.data.repository

import com.ocak.ordu.core.data.sunucu.Sunucu

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Yonetici yetkisi Firestore/Storage kurallarinda token'daki "yonetici" ozelligiyle kontrol edilir.
 * Bu ozelligi sunucudaki `yoneticiOl` fonksiyonu YONETICI_EPOSTALARI listesine gore verir/geri alir;
 * degistiyse token yenilenir ki kurallar yeni yetkiyi hemen gorsun.
 */
interface YoneticiYetkisi {
    /** Yonetici mi? Sunucuya ulasilamazsa mevcut token'daki deger dondurulur. */
    suspend fun tazele(): Boolean
    /** Tum mekanlarin puan ozetini sunucuda yeniden hesaplatir; guncellenen mekan sayisini dondurur. */
    suspend fun puanOzetleriniYenile(): Int
}

@Singleton
class FirebaseYoneticiYetkisi @Inject constructor(
    private val sunucu: Sunucu,
    private val auth: FirebaseAuth,
) : YoneticiYetkisi {

    override suspend fun tazele(): Boolean {
        val kullanici = auth.currentUser ?: return false
        val yanit = runCatching { sunucu.cagir("yoneticiOl") }.getOrNull()
        if (yanit == null) return kullanici.getIdToken(false).await().claims["yonetici"] == true
        if (yanit.optBoolean("degisti")) kullanici.getIdToken(true).await()
        return yanit.optBoolean("yonetici")
    }

    override suspend fun puanOzetleriniYenile(): Int = sunucu.cagir("puanOzetleriniYenile").optInt("guncellenen")
}
