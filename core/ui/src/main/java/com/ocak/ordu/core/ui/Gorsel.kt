package com.ocak.ordu.core.ui

import android.widget.ImageView
import com.squareup.picasso.Picasso

/**
 * Uzak gorseli guvenle yukler: adres bos ya da null ise Picasso'ya hic gitmez
 * (Picasso bos yolda hata firlatir), yuklenirken ve hata olunca yumusak bir yer tutucu gosterir.
 */
fun ImageView.gorselYukle(adres: String?, kirp: Boolean = false) =
    yukle(adres, R.drawable.yer_tutucu_gorsel, kirp)

/** Profil resmi: adres yoksa ya da yuklenemezse varsayilan kisi simgesi gosterilir. */
fun ImageView.profilResmiYukle(adres: String?) =
    yukle(adres?.takeIf { it.startsWith("http") }, R.drawable.ic_nav_profil, kirp = false)

/**
 * Bos adreste onceki istegi iptal eder ve yer tutucuyu koyar; bu, geri donusturulen liste
 * satirlarinda eski gorselin kalmasini da onler.
 */
private fun ImageView.yukle(adres: String?, yerTutucu: Int, kirp: Boolean) {
    if (adres.isNullOrBlank()) {
        Picasso.get().cancelRequest(this)
        setImageResource(yerTutucu)
        return
    }
    Picasso.get().load(adres)
        .placeholder(yerTutucu)
        .error(yerTutucu)
        .apply { if (kirp) fit().centerCrop() }
        .into(this)
}
