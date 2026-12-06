package com.ocak.adminapp.ui.seyahat

import com.ocak.adminapp.databinding.ActivityUlasimOlusturGuncelleBinding
import com.ocak.ordu.core.data.repository.KatalogRepository
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.TemelViewModel
import com.ocak.ordu.core.ui.gorselYukle
import com.ocak.ordu.core.ui.kullaniciMesaji
import com.ocak.ordu.core.ui.ortakOlay
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.feature.rehber.seyahat.UlasimViewModel

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UlasimDuzenleDurumu(
    val mevcutYazi: String? = null,
    val mevcutGorsel: String = "",
    val yeniGorsel: String? = null,
    val kaydediliyor: Boolean = false,
)

/** "Ordu'ya nasil gidilir" kartinin duzenlenmesi; yeni gorsel secilmezse eskisi kalir. */
@HiltViewModel
class UlasimDuzenleViewModel @Inject constructor(
    private val kayitli: SavedStateHandle,
    private val katalog: KatalogRepository,
) : TemelViewModel<EkranOlayi>() {

    private val _durum = MutableStateFlow(UlasimDuzenleDurumu(yeniGorsel = kayitli[YENI_GORSEL]))
    val durum: StateFlow<UlasimDuzenleDurumu> = _durum.asStateFlow()

    init {
        viewModelScope.launch {
            val bilgi = runCatching { katalog.ulasimBilgileri().firstOrNull() }.getOrNull()
                ?.let { l -> l.firstOrNull { it.id == UlasimViewModel.ANA_BELGE } ?: l.firstOrNull() }
            _durum.update { it.copy(mevcutYazi = bilgi?.yazi.orEmpty(), mevcutGorsel = bilgi?.gorsel.orEmpty()) }
        }
    }

    fun gorselSec(uri: Uri) {
        kayitli[YENI_GORSEL] = uri.toString()
        _durum.update { it.copy(yeniGorsel = uri.toString()) }
    }

    fun kaydet(yazi: String) {
        val d = _durum.value
        if (d.kaydediliyor) return
        if (yazi.isBlank()) return olay(EkranOlayi.Mesaj("Ulaşım bilgisini yazın"))
        if (d.yeniGorsel == null && d.mevcutGorsel.isBlank()) return olay(EkranOlayi.Mesaj("Lütfen görsel seçin"))
        _durum.update { it.copy(kaydediliyor = true) }
        calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
            try {
                katalog.ulasimKaydet(UlasimViewModel.ANA_BELGE, yazi.trim(), d.yeniGorsel?.let(Uri::parse))
                olay(EkranOlayi.Mesaj("Ulaşım bilgisi güncellendi"))
                olay(EkranOlayi.Kapat)
            } finally {
                _durum.update { it.copy(kaydediliyor = false) }
            }
        }
    }

    private companion object { const val YENI_GORSEL = "yeniGorsel" }
}

@AndroidEntryPoint
class UlasimOlusturGuncelleActivity : TemelActivity() {

    private val vm: UlasimDuzenleViewModel by viewModels()
    private val gorselSecici = registerForActivityResult(ActivityResultContracts.GetContent()) { it?.let(vm::gorselSec) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityUlasimOlusturGuncelleBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.orduNasilGidilirResimOlustur.setOnClickListener { gorselSecici.launch("image/*") }
        b.nasilGidilirButon.setOnClickListener { vm.kaydet(b.orduNasilGidilirTextDuzenle.text.toString()) }
        var yaziDolduruldu = savedInstanceState != null
        topla(vm.durum) { d ->
            if (!yaziDolduruldu && d.mevcutYazi != null) {
                b.orduNasilGidilirTextDuzenle.setText(d.mevcutYazi)
                yaziDolduruldu = true
            }
            if (d.yeniGorsel != null) b.orduNasilGidilirResimOlustur.setImageURI(Uri.parse(d.yeniGorsel))
            else if (d.mevcutGorsel.isNotBlank()) b.orduNasilGidilirResimOlustur.gorselYukle(d.mevcutGorsel)
            b.nasilGidilirButon.isEnabled = !d.kaydediliyor
        }
        topla(vm.olaylar) { ortakOlay(it) }
    }
}
