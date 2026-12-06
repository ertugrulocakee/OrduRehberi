package com.ocak.ordu.core.data.repository

import com.ocak.ordu.core.data.R
import com.ocak.ordu.core.data.metin.metin

import com.ocak.ordu.core.data.sunucu.Sunucu
import com.ocak.ordu.core.data.sunucu.SunucuHatasi
import com.ocak.ordu.core.domain.Polyline
import com.ocak.ordu.core.domain.model.Konum
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

class RotaBulunamadi(mesaj: String) : IllegalStateException(mesaj)

/** Iki nokta arasindaki surus rotasi. */
interface RotaRepository {
    /** Rotanin noktalari (baslangictan varisa); bulunamazsa [RotaBulunamadi] firlatir. */
    suspend fun rota(baslangic: Konum, varis: Konum): List<Konum>
}

/** Google Directions verisi sunucudaki `rota` fonksiyonundan gelir; API anahtari uygulamada bulunmaz. */
@Singleton
class GoogleRotaRepository @Inject constructor(private val sunucu: Sunucu) : RotaRepository {

    override suspend fun rota(baslangic: Konum, varis: Konum): List<Konum> {
        val json = try {
            sunucu.cagir("rota", mapOf(
                "baslangic" to mapOf("enlem" to baslangic.enlem, "boylam" to baslangic.boylam),
                "varis" to mapOf("enlem" to varis.enlem, "boylam" to varis.boylam),
            ))
        } catch (e: SunucuHatasi) {
            throw RotaBulunamadi(
                if (e.kod == "NOT_FOUND" || e.kod == "FAILED_PRECONDITION") metin(R.string.veri_harita_servisi_yok) else metin(R.string.veri_rota_alinamadi)
            )
        }
        return coz(json)
    }

    companion object {
        /** Directions yanitindaki ilk rotanin adimlarini tek cizgiye cevirir. */
        fun coz(json: JSONObject): List<Konum> {
            val durum = json.optString("status")
            if (durum != "OK") throw RotaBulunamadi(if (durum == "ZERO_RESULTS") metin(R.string.veri_rota_bulunamadi) else metin(R.string.veri_rota_alinamadi_durum, durum))
            val adimlar = json.getJSONArray("routes").getJSONObject(0)
                .getJSONArray("legs").getJSONObject(0).getJSONArray("steps")
            return buildList {
                for (i in 0 until adimlar.length()) {
                    val adim = adimlar.getJSONObject(i)
                    addAll(Polyline.coz(adim.getJSONObject("polyline").getString("points")))
                }
            }
        }
    }
}
