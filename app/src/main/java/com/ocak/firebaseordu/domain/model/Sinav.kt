package com.ocak.firebaseordu.domain.model

data class Soru(val metin: String, val siklar: List<String>, val dogruCevap: String)

data class Sinav(val sorular: List<Soru>) {
    /** Her dogru cevap 10 puan. [cevaplar]: soru sirasi -> "A".."D" */
    fun puanla(cevaplar: Map<Int, String>): Int =
        sorular.withIndex().count { (i, s) -> cevaplar[i] != null && cevaplar[i] == s.dogruCevap } * (100 / sorular.size.coerceAtLeast(1))

    companion object {
        fun unvan(puan: Int) = when {
            puan >= 90 -> "Sen tam bir Ordulusun! 🌰"
            puan >= 70 -> "Ordu'yu çok iyi tanıyorsun"
            puan >= 40 -> "Fena değil, biraz daha gezmelisin"
            else -> "Ordu seni bekliyor, keşfe çık!"
        }
    }
}
