package com.ocak.ordu.core.data.sunucu

import com.ocak.ordu.core.data.R
import com.ocak.ordu.core.data.metin.metin

import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** Sunucu fonksiyonu hata verdi; [kod] Firebase'in hata kodudur (UNAUTHENTICATED, UNAVAILABLE...). */
class SunucuHatasi(val kod: String, mesaj: String) : IllegalStateException(mesaj)

/**
 * Cloud Functions cagrilari (functions/index.js). Gizli anahtar isteyen servisler
 * (hava durumu, yol tarifi) uygulamadan dogrudan degil, bu fonksiyonlar uzerinden cagrilir.
 */
interface Sunucu {
    suspend fun cagir(fonksiyon: String, veri: Map<String, Any?> = emptyMap()): JSONObject
}

@Singleton
class FirebaseSunucu @Inject constructor(private val functions: FirebaseFunctions) : Sunucu {

    override suspend fun cagir(fonksiyon: String, veri: Map<String, Any?>): JSONObject {
        val sonuc = try {
            functions.getHttpsCallable(fonksiyon).apply { setTimeout(20, TimeUnit.SECONDS) }.call(veri).await()
        } catch (e: FirebaseFunctionsException) {
            throw SunucuHatasi(e.code.name, e.message ?: metin(R.string.veri_sunucu_hatasi))
        }
        return when (val d = sonuc.getData()) {
            is Map<*, *> -> JSONObject(d)
            null -> JSONObject()
            else -> throw SunucuHatasi("INTERNAL", metin(R.string.veri_beklenmeyen_yanit))
        }
    }
}
