package com.ocak.firebaseordu.ui.ortak

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.domain.model.Mekan
import com.ocak.firebaseordu.domain.model.MekanKategorisi
import com.ocak.firebaseordu.ui.gonderi.GonderiDetayActivity
import com.ocak.firebaseordu.ui.gonderi.GonderiYorumlariActivity
import com.ocak.firebaseordu.ui.kesfet.KesfetIzgarasiActivity
import com.ocak.firebaseordu.ui.profil.KullaniciYorumlariActivity
import com.ocak.firebaseordu.ui.profil.ProfilActivity
import com.ocak.ordu.core.domain.model.KatalogTuru

import android.content.Context
import android.content.Intent

/** Yeni ekranlardan mevcut ayrinti ekranlarina gecis. */
object Gezinme {

    fun mekanDetayiniAc(context: Context, mekan: Mekan) {
        val tur = when (mekan.kategori) {
            MekanKategorisi.GEZI -> KatalogTuru.MEKAN
            MekanKategorisi.RESTORAN -> KatalogTuru.RESTORAN
            MekanKategorisi.OTEL -> KatalogTuru.OTEL
            MekanKategorisi.ISTASYON -> KatalogTuru.ISTASYON
        }
        KatalogGezinme.detayiAc(context, tur, mekan.id, mekan.ad)
    }

    fun profiliAc(context: Context, uid: String) {
        if (uid.isBlank()) return
        context.startActivity(Intent(context, ProfilActivity::class.java).putExtra(ProfilActivity.UID, uid))
    }

    /** Bir kullanicinin yemek, turku, okul... icin yazdigi tum degerlendirmeler. */
    fun yorumlariniAc(context: Context, uid: String) {
        if (uid.isBlank()) return
        context.startActivity(Intent(context, KullaniciYorumlariActivity::class.java).putExtra(KullaniciYorumlariActivity.UID, uid))
    }

    /** Kesfet izgarasini bir etiketle acar ("#findik"). */
    fun etiketiAc(context: Context, etiket: String) {
        context.startActivity(Intent(context, KesfetIzgarasiActivity::class.java).putExtra(KesfetIzgarasiActivity.SORGU, "#$etiket"))
    }

    fun kesfetiAc(context: Context) {
        context.startActivity(Intent(context, KesfetIzgarasiActivity::class.java))
    }

    /** Tek gonderiyi Instagram tarzi tam kartla acar. */
    fun gonderiyiAc(context: Context, gonderiId: String) {
        context.startActivity(Intent(context, GonderiDetayActivity::class.java).putExtra(GonderiDetayActivity.GONDERI_ID, gonderiId))
    }

    fun yorumlariAc(context: Context, gonderiId: String) {
        context.startActivity(
            Intent(context, GonderiYorumlariActivity::class.java).putExtra(GonderiYorumlariActivity.GONDERI_ID, gonderiId)
        )
    }

    fun paylas(context: Context, gonderi: AkisGonderisi) {
        val nerede = gonderi.mekanAdi.ifBlank { gonderi.deneyimTuru }.let { if (it.isBlank()) "" else " ($it)" }
        val metin = buildString {
            append(metin(MR.string.ordu_deneyimini_paylasti_n_n, gonderi.kullaniciAdi, nerede))
            append("\"${gonderi.yorum}\"\n")
            if (gonderi.puan > 0) append(metin(MR.string.puan_5_n, Hesaplamalar.puanMetni(gonderi.puan)))
            if (gonderi.gorselUrl.isNotBlank()) append("\n${gonderi.gorselUrl}\n")
            append(metin(MR.string.nordu_rehberi_uygulamasiyla))
        }
        val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, metin)
        context.startActivity(Intent.createChooser(intent, metin(MR.string.deneyimi_paylas)))
    }
}
