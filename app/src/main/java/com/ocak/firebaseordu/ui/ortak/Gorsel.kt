package com.ocak.firebaseordu.ui.ortak

import com.ocak.firebaseordu.R
import android.widget.ImageView
import com.squareup.picasso.Picasso

/**
 * Uzak gorseli guvenle yukler: adres bos ya da null ise Picasso'ya hic gitmez
 * (Picasso bos yolda hata firlatir), yuklenirken ve hata olunca yumusak bir yer tutucu gosterir.
 */
fun ImageView.gorselYukle(adres: String?) {
    if (adres.isNullOrBlank()) {
        Picasso.get().cancelRequest(this)
        setImageResource(R.drawable.yer_tutucu_gorsel)
        return
    }
    Picasso.get().load(adres)
        .placeholder(R.drawable.yer_tutucu_gorsel)
        .error(R.drawable.yer_tutucu_gorsel)
        .into(this)
}
