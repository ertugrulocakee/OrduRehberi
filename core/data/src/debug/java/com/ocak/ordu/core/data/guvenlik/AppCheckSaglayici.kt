package com.ocak.ordu.core.data.guvenlik

import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

/** Hata ayiklama surumu: emulatorde ve gelistirici telefonunda calisan debug saglayici. */
internal object AppCheckSaglayici {
    fun fabrika(): AppCheckProviderFactory = DebugAppCheckProviderFactory.getInstance()
}
