package com.ocak.firebaseordu.sosyal

import android.view.View
import android.widget.TextView
import androidx.core.view.isVisible
import com.ocak.firebaseordu.R

/**
 * Liste satirlarindaki "★ 4,3 (12)" rozeti. Ozetler [ListeAramasi.puanlariBagla] ile yuklenir;
 * satirlar yalnizca son yuklenen haritadan okur, boylece adapter'lar Firestore'a dokunmaz.
 */
object PuanRozeti {

    @Volatile
    var ozetler: Map<String, DegerlendirmeOzeti> = emptyMap()

    fun ozet(koleksiyon: String, belgeId: String): DegerlendirmeOzeti? =
        ozetler[Degerlendirmeler.anahtar(koleksiyon, belgeId)]

    fun goster(satir: View, koleksiyon: String, belgeId: String) {
        val rozet = satir.findViewById<TextView>(R.id.satirPuan) ?: return
        val metin = Degerlendirmeler.rozetMetni(ozet(koleksiyon, belgeId))
        rozet.isVisible = metin != null
        rozet.text = metin
    }
}
