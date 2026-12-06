package com.ocak.ordu.core.data.guvenlik

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck

/**
 * Uygulama acilisinda bir kez cagrilir (Application.onCreate).
 * App Check, Firebase'e gelen isteklerin gercekten bu uygulamadan geldigini kanitlar:
 * yayin surumunde Play Integrity, hata ayiklama surumunde debug saglayici kullanilir
 * (debug token'i Logcat'te "DebugAppCheckProvider" satirinda cikar; konsola eklenmelidir).
 */
object Guvenlik {
    fun kur(context: Context) {
        val app = FirebaseApp.initializeApp(context) ?: return // google-services.json yoksa (testler) atla
        FirebaseAppCheck.getInstance(app).installAppCheckProviderFactory(AppCheckSaglayici.fabrika())
    }
}
