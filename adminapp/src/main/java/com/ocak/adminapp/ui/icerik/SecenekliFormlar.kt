package com.ocak.adminapp.ui.icerik

import com.ocak.adminapp.R
import com.ocak.adminapp.databinding.ActivityEgitimOlusturBinding
import com.ocak.adminapp.databinding.ActivityMedyaOlusturBinding
import com.ocak.adminapp.databinding.ActivityOtelOlusturBinding
import com.ocak.adminapp.databinding.ActivityRestorantOlusturBinding
import com.ocak.adminapp.databinding.ActivitySporOlusturBinding
import com.ocak.adminapp.domain.IcerikBicimleri
import com.ocak.ordu.core.domain.model.KatalogTuru

import android.os.Bundle
import android.widget.CheckBox
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

/* Secenek dugmeleri, onay kutulari ve calisma saatleri iceren formlar. */

@AndroidEntryPoint
class SporOlusturActivity : IcerikOlusturActivity(KatalogTuru.SPOR) {
    private lateinit var b: ActivitySporOlusturBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySporOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        gorselSecici("sporgorseli", b.sporResmiOlustur)
        kaydetButonu(b.sporOlusturButonu)
        durumuBagla()
    }

    override fun alanlar() = mapOf(
        "sporadi" to b.sporAdiOlustur.text.toString().trim(),
        "sporturu" to when (b.sporAlani.checkedRadioButtonId) {
            R.id.bireyselButonu -> "Bireysel"
            R.id.takimButonu -> "Takım"
            else -> ""
        },
        "sporAlani" to b.sporTuruOlustur.text.toString().trim(),
        "sporAciklama" to b.sporAciklamaOlustur.text.toString().trim(),
    )
}

@AndroidEntryPoint
class OkulOlusturActivity : IcerikOlusturActivity(KatalogTuru.OKUL) {
    private lateinit var b: ActivityEgitimOlusturBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityEgitimOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        gorselSecici("okulgorsel", b.egitimResmiOlustur)
        kaydetButonu(b.okulOlusturButonu)
        durumuBagla()
    }

    override fun alanlar() = mapOf(
        "okulad" to b.okulAdiOlustur.text.toString().trim(),
        "okulseviyesi" to when (b.okulturuAlani.checkedRadioButtonId) {
            R.id.ilkokulButonu -> "İlkokul"
            R.id.ortaokulButonu -> "Ortaokul"
            R.id.liseButonu -> "Lise"
            R.id.universiteButonu -> "Üniversite"
            else -> ""
        },
        "okulturu" to when (b.devletOzelAlani.checkedRadioButtonId) {
            R.id.devletButonu -> "Devlet Okulu"
            R.id.ozelButonu -> "Özel Okul"
            else -> ""
        },
        "okultelefon" to b.okulTelefonOlustur.text.toString().trim(),
        "okulweb" to b.okulWebOlustur.text.toString().trim(),
        "okulaciklama" to b.okulAciklamaOlustur.text.toString().trim(),
    )
}

@AndroidEntryPoint
class MedyaOlusturActivity : IcerikOlusturActivity(KatalogTuru.MEDYA) {
    private lateinit var b: ActivityMedyaOlusturBinding

    private val medyaTuru
        get() = when (b.medyaAlani.checkedRadioButtonId) {
            R.id.televizyonButonu -> "Televizyon"
            R.id.radyoButonu -> "Radyo"
            R.id.gazeteButonu -> "Gazete"
            R.id.internetButonu -> "İnternet"
            else -> ""
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMedyaOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        gorselSecici("medyagorseli", b.medyaResmiOlustur)
        kaydetButonu(b.medyaOlusturButonu)
        b.medyaAlani.setOnCheckedChangeListener { _, _ -> frekansAlanlariniGoster() }
        frekansAlanlariniGoster()
        durumuBagla()
    }

    private fun frekansAlanlariniGoster() {
        b.televizyonAlani.isVisible = medyaTuru == "Televizyon"
        b.radyofrekansOlustur.isVisible = medyaTuru == "Radyo"
    }

    /** Gazete ve internet sitelerinin frekansi yoktur. */
    override fun istegeBagli() = if (medyaTuru == "Gazete" || medyaTuru == "İnternet") setOf("medyafrekans") else emptySet()

    override fun alanlar() = mapOf(
        "medyaadi" to b.medyaAdiOlustur.text.toString().trim(),
        "medyaturu" to medyaTuru,
        "medyaaciklama" to b.medyaAciklamaOlustur.text.toString().trim(),
        "medyaweb" to b.internetWebSitesiOlustur.text.toString().trim(),
        "medyafrekans" to when (medyaTuru) {
            "Televizyon" -> IcerikBicimleri.tvFrekansi(
                b.tvfrekansOlustur.text.toString().trim(),
                b.tvSrOlustur.text.toString().trim(),
                when (b.fecAlani.checkedRadioButtonId) {
                    R.id.fec1 -> "FEC:2/3"; R.id.fec2 -> "FEC:3/4"; R.id.fec3 -> "FEC:5/6"; else -> ""
                },
                when (b.vhAlani.checkedRadioButtonId) { R.id.vh1 -> "V"; R.id.vh2 -> "H"; else -> "" },
            )
            "Radyo" -> IcerikBicimleri.radyoFrekansi(b.radyofrekansOlustur.text.toString().trim())
            else -> ""
        },
    )
}

@AndroidEntryPoint
class OtelOlusturActivity : IcerikOlusturActivity(KatalogTuru.OTEL) {
    private lateinit var b: ActivityOtelOlusturBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityOtelOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        gorselSecici("otelGorseli", b.otelOlusturResim)
        kaydetButonu(b.OtelOlusturButonu)
        durumuBagla()
    }

    /** Onay kutusu -> (alan, varsa cumlesi, yoksa cumlesi); ziyaretci uygulamasi cumleyi gosterir. */
    private val olanaklar: List<Triple<CheckBox, String, Pair<String, String>>>
        get() = listOf(
            Triple(b.otelOlusturHavuz, "otelhavuz", "Otelde havuz bulunmaktadır." to "Otelde havuz bulunmamaktadır."),
            Triple(b.otelOlusturSpaMasaj, "otelspamasaj", "Otelde spa ve masaj hizmeti bulunmaktadır." to "Otelde spa ve masaj hizmeti bulunmamaktadır."),
            Triple(b.otelOlusturSporSalonu, "otelsporsalonu", "Otelde spor salonu bulunmaktadır." to "Otelde spor salonu bulunmamaktadır."),
            Triple(b.otelOlusturSauna, "otelsauna", "Otelde sauna bulunmaktadır." to "Otelde sauna bulunmamaktadır."),
            Triple(b.otelOlusturWifi, "otelwifi", "Otelde Wi-Fi hizmeti bulunmaktadır." to "Otelde Wi-Fi hizmeti bulunmamaktadır."),
            Triple(b.otelOlusturCamasirhane, "otelcamasirhane", "Otelde çamaşırhane bulunmaktadır." to "Otelde çamaşırhane bulunmamaktadır."),
            Triple(b.otelOlusturRestorant, "otelrestorant", "Otelde restorant bulunmaktadır." to "Otelde restorant bulunmamaktadır."),
            Triple(b.otelOlusturBar, "otelbar", "Otelde bar bulunmaktadır." to "Otelde bar bulunmamaktadır."),
            Triple(b.otelOlusturAcikBufeKahvalti, "otelacikbufekahvalti", "Otelde açık büfe kahvaltı hizmeti bulunmaktadır." to "Otelde açık büfe kahvaltı hizmeti bulunmamaktadır."),
            Triple(b.otelOlusturParkAlani, "otelpark", "Otelde araç park alanı bulunmaktadır." to "Otelde araç park alanı bulunmamaktadır."),
            Triple(b.otelOlusturToplantiOdasi, "oteltoplantiodasi", "Otelde toplantı odaları bulunmaktadır." to "Otelde toplantı odası bulunmamaktadır."),
            Triple(b.otelOlusturEngelliUygunluk, "otelengelli", "Otel engelli bireyler için uygundur." to "Otel engelli bireyler için uygun değildir."),
            Triple(b.otelOlusturCocukUygunluk, "otelcocuk", "Otel çocuk bireyler için uygundur." to "Otel çocuk bireyler için uygun değildir."),
            Triple(b.otelOlusturEvcilHayvanUygunluk, "otelevcilhayvan", "Otel evcil hayvanlar için uygundur." to "Otel evcil hayvanlar için uygun değildir."),
        )

    override fun alanlar(): Map<String, Any> = mapOf(
        "otelAdi" to b.otelOlusturAd.text.toString().trim(),
        "otelAciklama" to b.otelOlusturAciklama.text.toString().trim(),
        "otelTelefon" to b.otelOlusturTelefon.text.toString().trim(),
        "otelWeb" to b.otelOlusturWeb.text.toString().trim(),
        "otelYildizSayisi" to b.otelOlusturYildiz.rating.toInt().takeIf { it > 0 }?.toString().orEmpty(),
    ) + olanaklar.associate { (kutu, alan, cumle) -> alan to IcerikBicimleri.olanak(kutu.isChecked, cumle.first, cumle.second) }
}

@AndroidEntryPoint
class RestorantOlusturActivity : IcerikOlusturActivity(KatalogTuru.RESTORAN) {
    private lateinit var b: ActivityRestorantOlusturBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityRestorantOlusturBinding.inflate(layoutInflater)
        setContentView(b.root)
        gorselSecici("restorantGorseli", b.restorantGorseli)
        gorselSecici("menuGorseli", b.restorantMenu)
        gunler.forEach { (gun, d) ->
            val (giris, cikis, kapali) = d
            saatSecici("$gun.giris", giris) { "Açılış: $it" }
            saatSecici("$gun.cikis", cikis) { "Kapanış: $it" }
            kapali.setOnClickListener {
                vm.secim("$gun.giris", IcerikBicimleri.KAPALI)
                vm.secim("$gun.cikis", IcerikBicimleri.KAPALI)
            }
        }
        kaydetButonu(b.restorantOlusturButonu)
        durumuBagla()
    }

    /** gun -> (acilis, kapanis, kapali) dugmeleri. */
    private val gunler
        get() = mapOf(
            "pazartesi" to Triple(b.restorantPazartesiGiris, b.restorantPazartesiCikis, b.restorantPazartesiKapali),
            "sali" to Triple(b.restorantSaliGiris, b.restorantSaliCikis, b.restorantSaliKapali),
            "carsamba" to Triple(b.restorantCarsambaGiris, b.restorantCarsambaCikis, b.restorantCarsambaKapali),
            "persembe" to Triple(b.restorantPersembeGiris, b.restorantPersembeCikis, b.restorantPersembeKapali),
            "cuma" to Triple(b.restorantCumaGiris, b.restorantCumaCikis, b.restorantCumaKapali),
            "cumartesi" to Triple(b.restorantCumartesiGiris, b.restorantCumartesiCikis, b.restorantCumartesiKapali),
            "pazar" to Triple(b.restorantPazarGiris, b.restorantPazarCikis, b.restorantPazarKapali),
        )

    private fun olanak(kutu: CheckBox, varsa: String, yoksa: String) = IcerikBicimleri.olanak(kutu.isChecked, varsa, yoksa)

    override fun alanlar(): Map<String, Any> = mapOf(
        "restorantAdi" to b.restorantAdiOlustur.text.toString().trim(),
        "restorantTipi" to b.restorantTipiOlustur.text.toString().trim(),
        "restorantTelefonu" to b.restorantTelefonuOlustur.text.toString().trim(),
        "ortalamaTutar" to b.restorantTutariOlustur.text.toString().trim(),
        "wifi" to olanak(b.wifi, "Restorantımızda Wİ-Fİ hizmeti mevcuttur.", "Restorantımızda Wİ-Fİ hizmeti mevcut değildir."),
        "icmekan" to olanak(b.icMekan, "Restorantımızda iç mekan bulunmaktadır.", "Restorantımızda iç mekan bulunmamaktadır."),
        "dismekan" to olanak(b.disMekan, "Restorantımızda dış mekan bulunmaktadır.", "Restorantımızda dış mekan bulunmamaktadır."),
        "sigaraalani" to olanak(b.sigaraAlani, "Restorantımızda sigara içme alanı bulunmaktadır.", "Restorantımızda sigara içme alanı bulunmamaktadır."),
        "cocukalani" to olanak(b.cocukAlani, "Restorantımızda çocuk alanı bulunmaktadır.", "Restorantımızda çocuk alanı bulunmamaktadır."),
        "paketservis" to olanak(b.paketServis, "Restorantımızda paket servis hizmeti bulunmaktadır.", "Restorantımızda paket servis hizmeti bulunmamaktadır."),
        "yerindeservis" to olanak(b.yerindeServis, "Restorantımızda yerinde servis hizmeti bulunmaktadır.", "Restorantımızda yerinde servis hizmeti bulunmamaktadır."),
        "gelal" to olanak(b.gelAl, "Restorantımızda gel-al hizmeti bulunmaktadır.", "Restorantımızda gel-al hizmeti bulunmamaktadır."),
    ) + gunler.keys.associateWith { gun ->
        val giris = secim("$gun.giris")
        val cikis = secim("$gun.cikis")
        // Her gun icin acilis ve kapanis (ya da "kapali") secilmeli; eksikse bos kalir ve form uyarir.
        if (giris.isBlank() || cikis.isBlank()) "" else IcerikBicimleri.calismaSaati(giris, cikis)
    }
}
