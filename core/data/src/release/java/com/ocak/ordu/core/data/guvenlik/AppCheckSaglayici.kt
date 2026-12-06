package com.ocak.ordu.core.data.guvenlik

import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

/** Yayin surumu: Google Play Integrity. */
internal object AppCheckSaglayici {
    fun fabrika(): AppCheckProviderFactory = PlayIntegrityAppCheckProviderFactory.getInstance()
}
