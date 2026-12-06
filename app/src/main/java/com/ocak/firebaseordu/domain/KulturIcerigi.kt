package com.ocak.firebaseordu.domain

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import java.util.Calendar

/** Kultur sekmesinde her gun degisen kisa Ordu bilgileri. */
object KulturIcerigi {

    data class Bilgi(val baslik: String, val metin: String)

    val bilgiler = listOf(
        Bilgi(metin(MR.string.findigin_baskenti), metin(MR.string.ordu_turkiye_de_en_cok_findik)),
        Bilgi("Boztepe", metin(MR.string.sehrin_hemen_ustundeki_boztepe_ye)),
        Bilgi(metin(MR.string.yason_burnu), metin(MR.string.persembe_ilcesindeki_yason_burnu)),
        Bilgi(metin(MR.string.persembe_yaylasi), metin(MR.string.aybasti_daki_persembe_yaylasi_yaz)),
        Bilgi(metin(MR.string.cambasi_yaylasi), metin(MR.string.kabaduz_deki_cambasi_yaylasi_yazin)),
        Bilgi(metin(MR.string.ulugol), metin(MR.string.golkoy_ilcesindeki_ulugol_ormanlarla)),
        Bilgi(metin(MR.string.unye_kalesi), metin(MR.string.unye_nin_guneyinde_sarp_bir_kayalik)),
        Bilgi(metin(MR.string.pasaoglu_konagi), metin(MR.string.sehir_merkezindeki_pasaoglu_konagi)),
        Bilgi(metin(MR.string.tasbasi), metin(MR.string.tasbasi_semtindeki_tarihi_kilise)),
        Bilgi(metin(MR.string.karadeniz_sofrasi), metin(MR.string.pancar_karalahana_corbasi_misir)),
        Bilgi(metin(MR.string.kemence_ve_horon), metin(MR.string.kemence_ezgileri_esliginde_oynanan)),
        Bilgi(metin(MR.string.kiyi_boyu), metin(MR.string.ordu_nun_sahil_seridi_boyunca_uzanan)),
    )

    fun gununBilgisi(takvim: Calendar = Calendar.getInstance()): Bilgi =
        bilgiler[takvim.get(Calendar.DAY_OF_YEAR) % bilgiler.size]
}
