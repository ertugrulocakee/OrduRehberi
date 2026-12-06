package com.ocak.ordu.feature.hesap

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.ui.kisaMesaj
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.core.ui.yonlendirici

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.LifecycleOwner

/** Hesap ekranlarinin ortak olay isleyicisi. */
internal fun <A> A.hesapOlaylariniIsle(vm: HesapViewModel) where A : Activity, A : LifecycleOwner {
    topla(vm.olaylar) { o ->
        when (o) {
            is HesapOlayi.Mesaj -> kisaMesaj(o.metin)
            HesapOlayi.AnaSayfayaGec -> { startActivity(yonlendirici.anaSayfa(this)); finish() }
            HesapOlayi.GiriseDon -> {
                startActivity(Intent(this, UygulamaGirisActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                finish()
            }
            HesapOlayi.Kapat -> finish()
        }
    }
}

internal fun Activity.onayla(baslik: String, mesaj: String, evet: () -> Unit) {
    AlertDialog.Builder(this).setTitle(baslik).setMessage(mesaj).setCancelable(false)
        .setPositiveButton(metin(MR.string.evet)) { _, _ -> evet() }
        .setNegativeButton(metin(MR.string.hayir), null)
        .show()
}
