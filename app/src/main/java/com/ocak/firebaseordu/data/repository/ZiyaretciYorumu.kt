package com.ocak.firebaseordu.data.repository

import com.ocak.firebaseordu.ui.hesap.UygulamaGirisActivity
import android.app.Activity
import android.content.Intent
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.Toast
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Otel / restoran / mekan / istasyon detaylarindaki "yorum yap" islemi.
 * Oturum dusmusse giris ekranina yonlendirir, bos yorum ve 0 yildizi kabul etmez,
 * gonderim surerken butonu kilitler ve basarida formu temizler.
 */
object ZiyaretciYorumu {

    const val EN_FAZLA_KARAKTER = 120

    fun gonder(
        etkinlik: Activity,
        metinKutusu: EditText,
        puanCubugu: RatingBar,
        buton: Button,
        koleksiyon: String,
        belgeId: String,
        yorumKoleksiyonu: String,
        alanOneki: String,
        basariMesaji: String,
    ) {
        val kullanici = FirebaseAuth.getInstance().currentUser
        if (kullanici == null) {
            Toast.makeText(etkinlik, "Yorum yapmak için giriş yapmalısınız", Toast.LENGTH_LONG).show()
            etkinlik.startActivity(Intent(etkinlik, UygulamaGirisActivity::class.java))
            return
        }
        val metin = metinKutusu.text?.toString().orEmpty().trim()
        val puan = puanCubugu.rating
        when {
            belgeId.isBlank() -> { Toast.makeText(etkinlik, "Bu kayıt bulunamadı", Toast.LENGTH_SHORT).show(); return }
            metin.isEmpty() -> { metinKutusu.error = "Lütfen yorumunuzu yazın"; metinKutusu.requestFocus(); return }
            puan <= 0f -> { Toast.makeText(etkinlik, "Lütfen yıldızlarla bir puan verin", Toast.LENGTH_SHORT).show(); return }
        }

        val veri = hashMapOf<String, Any>(
            "${alanOneki}Yorumu" to metin.take(EN_FAZLA_KARAKTER),
            "yorumuYapanKullanici" to (kullanici.displayName?.takeIf { it.isNotBlank() } ?: "Ordu Gezgini"),
            "tarih" to Timestamp.now(),
            "${alanOneki}Puan" to puan.toString(),
            "kullaniciUid" to kullanici.uid,
        )
        buton.isEnabled = false
        FirebaseFirestore.getInstance().collection(koleksiyon).document(belgeId)
            .collection(yorumKoleksiyonu).add(veri)
            .addOnSuccessListener {
                if (etkinlik.isFinishing) return@addOnSuccessListener
                Toast.makeText(etkinlik, basariMesaji, Toast.LENGTH_SHORT).show()
                metinKutusu.text = null
                puanCubugu.rating = 0f
            }
            .addOnFailureListener {
                if (!etkinlik.isFinishing) Toast.makeText(etkinlik, it.localizedMessage, Toast.LENGTH_SHORT).show()
            }
            .addOnCompleteListener { buton.isEnabled = true }
    }
}
