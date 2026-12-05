package com.ocak.firebaseordu.domain.model

/** Bir Orduspor maci (Firestore: OrdusporMaclari). Skorlar oynanmamis macta null'dir. */
data class Mac(
    val id: String,
    val rakip: String,
    val tarihMs: Long,
    val icSaha: Boolean,
    val lig: String,
    val stat: String,
    val ordusporGol: Int?,
    val rakipGol: Int?,
) {
    val oynandi get() = ordusporGol != null && rakipGol != null
    val evSahibi get() = if (icSaha) "Orduspor" else rakip
    val deplasman get() = if (icSaha) rakip else "Orduspor"
    val evGol get() = if (icSaha) ordusporGol else rakipGol
    val deplasmanGol get() = if (icSaha) rakipGol else ordusporGol
}

enum class Sonuc(val kisa: String) { GALIBIYET("G"), BERABERLIK("B"), MAGLUBIYET("M") }

data class SezonOzeti(
    val oynanan: Int, val galibiyet: Int, val beraberlik: Int, val maglubiyet: Int,
    val atilan: Int, val yenilen: Int,
) {
    val puan get() = galibiyet * 3 + beraberlik
    val averaj get() = atilan - yenilen
}

/** Taraftarin skor tahmini (Firestore: OrdusporMaclari/{id}/Tahminler/{uid}). */
data class Tahmin(val uid: String, val ordusporGol: Int, val rakipGol: Int)

data class TahminDagilimi(val toplam: Int, val galibiyet: Int, val beraberlik: Int, val maglubiyet: Int, val enCokSkor: String?) {
    fun yuzde(adet: Int) = if (toplam == 0) 0 else Math.round(adet * 100f / toplam)
}

/** Taraftar Tribunu mesaji (Firestore: OrdusporTribun). */
data class TribunMesaji(
    val id: String, val uid: String, val ad: String, val resim: String,
    val metin: String, val tarihMs: Long, val begenenler: List<String>,
)

/** "Tahmin Krallari" siralamasindaki satir. */
data class TahminKrali(val uid: String, val ad: String, val puan: Int, val tamSkor: Int)
