package com.ocak.firebaseordu.domain

import android.content.Context
import android.net.Uri
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Date

/** 24 saat gorunen fotograf hikayesi (Firestore: Hikayeler). */
data class Hikaye(
    val id: String,
    val uid: String,
    val ad: String,
    val resim: String,
    val gorselUrl: String,
    val metin: String,
    val tarihMs: Long,
    val gorenler: List<String>,
) {
    fun gorduMu(benimUid: String?) = benimUid != null && (benimUid == uid || benimUid in gorenler)
}

/** Akistaki tek bir halka: bir kullanicinin aktif hikayeleri (eskiden yeniye). */
data class HikayeGrubu(
    val uid: String,
    val ad: String,
    val resim: String,
    val hikayeler: List<Hikaye>,
    val hepsiGoruldu: Boolean,
) {
    val sonTarihMs get() = hikayeler.maxOfOrNull { it.tarihMs } ?: 0L
    /** Izlemeye ilk gorulmemis hikayeden baslanir. */
    fun baslangicSirasi(benimUid: String?) = hikayeler.indexOfFirst { !it.gorduMu(benimUid) }.takeIf { it >= 0 } ?: 0
}

object HikayeMantigi {

    const val SURE_MS = 24 * 60 * 60 * 1000L

    fun aktifMi(h: Hikaye, simdiMs: Long) = simdiMs - h.tarihMs < SURE_MS

    /**
     * Halkalar: once kendi hikayem, sonra izlenmemisler (en yeni once), en sonda izlenmisler.
     * Suresi dolanlar ayiklanir.
     */
    fun grupla(hikayeler: List<Hikaye>, benimUid: String?, simdiMs: Long = System.currentTimeMillis()): List<HikayeGrubu> =
        hikayeler.filter { aktifMi(it, simdiMs) }
            .groupBy { it.uid }
            .map { (uid, liste) ->
                val sirali = liste.sortedBy { it.tarihMs }
                val son = sirali.last()
                HikayeGrubu(uid, son.ad, son.resim, sirali, sirali.all { it.gorduMu(benimUid) })
            }
            .sortedWith(
                compareByDescending<HikayeGrubu> { it.uid == benimUid }
                    .thenBy { it.hepsiGoruldu }
                    .thenByDescending { it.sonTarihMs }
            )
}

