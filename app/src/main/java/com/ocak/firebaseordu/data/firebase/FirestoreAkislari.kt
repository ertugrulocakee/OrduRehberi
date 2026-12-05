package com.ocak.firebaseordu.data.firebase

import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** Sorguyu canli dinleyen soguk akis: toplayan kalmayinca dinleyici kapanir. */
fun Query.anlik(): Flow<QuerySnapshot> = callbackFlow {
    val kayit = addSnapshotListener { snap, hata ->
        when {
            hata != null -> close(hata)
            snap != null -> trySend(snap)
        }
    }
    awaitClose { kayit.remove() }
}

fun DocumentReference.anlik(): Flow<DocumentSnapshot> = callbackFlow {
    val kayit = addSnapshotListener { snap, hata ->
        when {
            hata != null -> close(hata)
            snap != null -> trySend(snap)
        }
    }
    awaitClose { kayit.remove() }
}

@Suppress("UNCHECKED_CAST")
fun DocumentSnapshot.metinListesi(alan: String): List<String> =
    (get(alan) as? List<*>)?.filterIsInstance<String>().orEmpty()

fun DocumentSnapshot.tarihMs(alan: String = "tarih"): Long? = getTimestamp(alan)?.toDate()?.time
