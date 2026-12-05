package com.ocak.firebaseordu.domain

import java.util.Locale

/** Turkce karakterlere duyarsiz arama: "cay" yazmak "Çay"i, "ordu" yazmak "ORDU"yu bulur. */
object MetinArama {
    val turkce: Locale = Locale("tr", "TR")
    private val donusum = mapOf(
        'ç' to 'c', 'ğ' to 'g', 'ı' to 'i', 'i' to 'i', 'ö' to 'o', 'ş' to 's', 'ü' to 'u',
        'â' to 'a', 'î' to 'i', 'û' to 'u',
    )

    fun normallestir(metin: String): String = metin.lowercase(turkce).map { donusum[it] ?: it }.joinToString("")

    fun iceriyor(metin: String, sorgu: String): Boolean {
        val k = normallestir(sorgu.trim())
        return k.isEmpty() || normallestir(metin).contains(k)
    }
}
