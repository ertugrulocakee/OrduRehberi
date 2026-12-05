package com.ocak.firebaseordu.domain.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

enum class BildirimTuru(val kod: String) {
    BEGENI("begeni"), YORUM("yorum"), TAKIP("takip"), FAYDALI("faydali");

    companion object {
        fun bul(kod: String?) = entries.firstOrNull { it.kod == kod }
    }
}

data class Bildirim(
    val id: String,
    val tur: BildirimTuru,
    val kimden: String,
    val ad: String,
    val resim: String,
    val metin: String,
    /** Dokununca acilacak yer: gonderi id'si, "Koleksiyon/belgeId" ya da kullanici uid'si. */
    val hedef: String,
    val tarihMs: Long,
    val okundu: Boolean,
) {
    /** Listede gosterilecek cumle. */
    val cumle: String
        get() = when (tur) {
            BildirimTuru.BEGENI -> "$ad paylaşımını beğendi"
            BildirimTuru.YORUM -> "$ad paylaşımına yorum yaptı" + if (metin.isBlank()) "" else ": \"$metin\""
            BildirimTuru.TAKIP -> "$ad seni takip etmeye başladı"
            BildirimTuru.FAYDALI -> "$ad yorumunu faydalı buldu" + if (metin.isBlank()) "" else " ($metin)"
        }
}

/**
 * Uygulama ici bildirimler: Kullanicilar/{alici}/Bildirimler/{id}
 * Islemi yapan kisi alicinin kutusuna yazar; alici okur, okundu isaretler, siler.
 */
