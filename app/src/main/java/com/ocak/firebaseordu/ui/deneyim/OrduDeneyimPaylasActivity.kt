package com.ocak.firebaseordu.ui.deneyim

import android.os.Bundle
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.databinding.ActivitySharePostBinding
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import com.ocak.firebaseordu.ui.ortak.ortakOlay
import com.ocak.firebaseordu.ui.ortak.topla
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OrduDeneyimPaylasActivity : TemelActivity() {

    private val vm: DeneyimPaylasViewModel by viewModels()

    // Android 13+ ile uyumlu sistem fotograf secici: depolama izni gerektirmez.
    private val gorselSecici = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.gorselSec(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivitySharePostBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.imageViewLokasyon.setOnClickListener {
            gorselSecici.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        b.buttonPaylas.setOnClickListener {
            val tur = when (b.deneyimAlani.checkedRadioButtonId) {
                R.id.geziKitabiButonu -> "Gezi Kitabı"
                R.id.restorantButonu -> "Restorant"
                R.id.otelButonu -> "Otel"
                R.id.istasyonButonu -> "İstasyon"
                else -> null
            }
            vm.paylas(b.yorumText.text.toString(), b.ratingBar.rating, b.checkbox.isChecked, tur, b.mekanAdiText.text.toString())
        }
        topla(vm.gorsel) { uri -> if (uri != null) b.imageViewLokasyon.setImageURI(uri) }
        topla(vm.paylasiliyor) { p ->
            b.buttonPaylas.isEnabled = !p
            b.buttonPaylas.alpha = if (p) 0.6f else 1f
        }
        topla(vm.olaylar) { ortakOlay(it) }
    }
}
