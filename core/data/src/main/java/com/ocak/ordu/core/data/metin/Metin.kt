package com.ocak.ordu.core.data.metin

import android.annotation.SuppressLint
import android.app.Application
import androidx.annotation.StringRes

/** Veri katmanindan kullaniciya ulasan metinler (hata mesajlari) icin; bkz. core:ui Metin.kt. */
@SuppressLint("PrivateApi", "DiscouragedPrivateApi")
internal fun metin(@StringRes id: Int, vararg argumanlar: Any): String {
    val uygulama = Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null) as Application
    return if (argumanlar.isEmpty()) uygulama.getString(id) else uygulama.getString(id, *argumanlar)
}
