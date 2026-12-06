package com.ocak.ordu.core.data.konum

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.ocak.ordu.core.domain.model.Konum
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Cihazin konumu ve adresi. Ekranlar konum servislerini dogrudan cagirmaz; ViewModel bu
 * arayuzu kullanir, testlerde sahtesi verilir. Izin istemek ekranin isidir.
 */
interface KonumSaglayici {
    /** Su anki konum; alinamazsa (izin yok, servis kapali) null. */
    suspend fun simdikiKonum(yuksekHassasiyet: Boolean = false): Konum?

    /** Konumun okunabilir adresi; bulunamazsa null. */
    suspend fun adres(konum: Konum): String?
}

@Singleton
class FusedKonumSaglayici @Inject constructor(
    @ApplicationContext private val context: Context,
) : KonumSaglayici {

    @SuppressLint("MissingPermission")
    override suspend fun simdikiKonum(yuksekHassasiyet: Boolean): Konum? = runCatching {
        val istemci = LocationServices.getFusedLocationProviderClient(context)
        val oncelik = if (yuksekHassasiyet) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY
        (istemci.getCurrentLocation(oncelik, null).await() ?: istemci.lastLocation.await())
            ?.let { Konum(it.latitude, it.longitude) }
    }.getOrNull()

    override suspend fun adres(konum: Konum): String? = withContext(Dispatchers.IO) {
        runCatching {
            @Suppress("DEPRECATION")
            Geocoder(context, Locale.getDefault()).getFromLocation(konum.enlem, konum.boylam, 1)
                ?.firstOrNull()?.getAddressLine(0)
        }.getOrNull()
    }
}
