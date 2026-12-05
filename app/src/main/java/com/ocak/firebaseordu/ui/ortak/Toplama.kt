package com.ocak.firebaseordu.ui.ortak

import android.app.Activity
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/** Akisi yalnizca ekran gorunurken (STARTED) toplar; arka planda kaynak harcamaz. */
fun <T> LifecycleOwner.topla(akis: Flow<T>, blok: suspend (T) -> Unit) {
    lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { akis.collect { blok(it) } } }
}

/** Fragment'larda gorunum yasam dongusune bagli toplama. */
fun <T> Fragment.toplaGorunum(akis: Flow<T>, blok: suspend (T) -> Unit) = viewLifecycleOwner.topla(akis, blok)

fun Activity.kisaMesaj(metin: String) = Toast.makeText(this, metin, Toast.LENGTH_LONG).show()
fun Fragment.kisaMesaj(metin: String) = Toast.makeText(requireContext(), metin, Toast.LENGTH_LONG).show()

/** Ortak olaylari isler: mesaj gosterir, kapat olayinda etkinligi bitirir. */
fun Activity.ortakOlay(o: EkranOlayi) = when (o) {
    is EkranOlayi.Mesaj -> kisaMesaj(o.metin)
    EkranOlayi.Kapat -> finish()
}
