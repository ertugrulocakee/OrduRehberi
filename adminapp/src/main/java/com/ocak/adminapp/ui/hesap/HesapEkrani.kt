package com.ocak.adminapp.ui.hesap

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.LifecycleOwner
import com.ocak.adminapp.ui.deneyim.OrduDeneyimleriActivity
import com.ocak.adminapp.ui.ortak.kisaMesaj
import com.ocak.adminapp.ui.ortak.topla

/** Hesap ekranlarinin ortak olay isleyicisi. */
internal fun <A> A.hesapOlaylariniIsle(vm: HesapViewModel) where A : Activity, A : LifecycleOwner {
    topla(vm.olaylar) { o ->
        when (o) {
            is HesapOlayi.Mesaj -> kisaMesaj(o.metin)
            HesapOlayi.AnaSayfayaGec -> { startActivity(Intent(this, OrduDeneyimleriActivity::class.java)); finish() }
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
        .setPositiveButton("Evet") { _, _ -> evet() }
        .setNegativeButton("Hayır", null)
        .show()
}
