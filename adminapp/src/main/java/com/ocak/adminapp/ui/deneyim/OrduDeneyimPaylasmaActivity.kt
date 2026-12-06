package com.ocak.adminapp.ui.deneyim

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.SavedStateHandle
import com.ocak.adminapp.R
import com.ocak.adminapp.data.repository.DeneyimRepository
import com.ocak.adminapp.databinding.ActivitySharePostBinding
import com.ocak.adminapp.ui.ortak.EkranOlayi
import com.ocak.adminapp.ui.ortak.TemelActivity
import com.ocak.adminapp.ui.ortak.TemelViewModel
import com.ocak.adminapp.ui.ortak.kullaniciMesaji
import com.ocak.adminapp.ui.ortak.ortakOlay
import com.ocak.adminapp.ui.ortak.topla
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class PaylasimDurumu(val gorsel: String? = null, val gonderiliyor: Boolean = false)

@HiltViewModel
class DeneyimPaylasViewModel @Inject constructor(
    private val kayitli: SavedStateHandle,
    private val repo: DeneyimRepository,
) : TemelViewModel<EkranOlayi>() {

    private val _durum = MutableStateFlow(PaylasimDurumu(gorsel = kayitli[GORSEL]))
    val durum: StateFlow<PaylasimDurumu> = _durum.asStateFlow()

    fun gorselSec(uri: Uri) {
        kayitli[GORSEL] = uri.toString()
        _durum.update { it.copy(gorsel = uri.toString()) }
    }

    fun paylas(deneyimTuru: String?, puan: Float, yorum: String, tekrarYasar: Boolean) {
        val d = _durum.value
        if (d.gonderiliyor) return
        val gorsel = d.gorsel
        if (deneyimTuru == null || yorum.isBlank() || puan <= 0f || gorsel == null) return olay(EkranOlayi.Mesaj(EKSIK))
        _durum.update { it.copy(gonderiliyor = true) }
        calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
            try {
                repo.paylas(deneyimTuru, puan, yorum, tekrarYasar, Uri.parse(gorsel))
                olay(EkranOlayi.Mesaj("Paylaşım başarılı"))
                olay(EkranOlayi.Kapat)
            } finally {
                _durum.update { it.copy(gonderiliyor = false) }
            }
        }
    }

    companion object {
        private const val GORSEL = "gorsel"
        const val EKSIK = "Deneyim türü, görsel, puan ve yorum gerekli"
    }
}

/** Yonetici adina deneyim paylasimi. */
@AndroidEntryPoint
class OrduDeneyimPaylasmaActivity : TemelActivity() {

    private val vm: DeneyimPaylasViewModel by viewModels()
    private val gorselSecici = registerForActivityResult(ActivityResultContracts.GetContent()) { it?.let(vm::gorselSec) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivitySharePostBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.imageViewLokasyon.setOnClickListener { gorselSecici.launch("image/*") }
        b.buttonPaylas.setOnClickListener {
            val tur = when (b.deneyimAlani.checkedRadioButtonId) {
                R.id.geziKitabiButonu -> "Gezi Kitabı"
                R.id.restorantButonu -> "Restorant"
                R.id.otelButonu -> "Otel"
                R.id.istasyonButonu -> "İstasyon"
                else -> null
            }
            vm.paylas(tur, b.ratingBar.rating, b.yorumText.text.toString(), b.checkbox.isChecked)
        }
        topla(vm.durum) { d ->
            d.gorsel?.let { b.imageViewLokasyon.setImageURI(Uri.parse(it)) }
            b.buttonPaylas.isEnabled = !d.gonderiliyor
        }
        topla(vm.olaylar) { ortakOlay(it) }
    }
}
