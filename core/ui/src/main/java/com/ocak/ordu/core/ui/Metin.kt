package com.ocak.ordu.core.ui

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import androidx.annotation.StringRes

/**
 * Cihazin diline gore metin (values/ Turkce, values-en/ Ingilizce).
 * Context'i olmayan yerlerde (ViewModel, ekran mantigi) kullanilir; Activity/Fragment'ta
 * getString de olur. Uygulama nesnesi Android'in kendisinden alinir, kurulum gerekmez.
 */
fun metin(@StringRes id: Int, vararg argumanlar: Any): String =
    if (argumanlar.isEmpty()) MetinKaynagi.baglam.getString(id) else MetinKaynagi.baglam.getString(id, *argumanlar)

object MetinKaynagi {
    /** Testler kendi Context'ini verebilir; verilmezse calisan uygulama kullanilir. */
    var ozel: Context? = null

    val baglam: Context
        get() = ozel ?: uygulama()

    @SuppressLint("PrivateApi", "DiscouragedPrivateApi")
    private fun uygulama(): Application =
        Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null) as Application
}
