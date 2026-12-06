package com.ocak.ordu.feature.hesap

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.feature.hesap.databinding.ActivityCreateBinding

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class KullaniciKaydiActivity : TemelActivity() {

    private val vm: HesapViewModel by viewModels()
    private lateinit var b: ActivityCreateBinding
    private var secilenGorsel: Uri? = null

    // Android 13+ ile uyumlu sistem fotograf secici: depolama izni gerektirmez.
    private val gorselSecici = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) gorseliGoster(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityCreateBinding.inflate(layoutInflater)
        setContentView(b.root)
        @Suppress("DEPRECATION")
        savedInstanceState?.getParcelable<Uri>(GORSEL)?.let { gorseliGoster(it) }
        b.userimageView.setOnClickListener {
            gorselSecici.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        b.buttonCreate.setOnClickListener {
            vm.kayitOl(
                b.createuserNameText.text.toString(), b.soyadText.text.toString(), b.createEmailText.text.toString(),
                b.createPasswordText.text.toString(), b.createPasswordTwoText.text.toString(), secilenGorsel,
            )
        }
        topla(vm.mesgul) { m ->
            b.buttonCreate.isEnabled = !m
            b.buttonCreate.text = if (m) metin(MR.string.hesap_olusturuluyor) else getString(R.string.kayit_buton)
        }
        hesapOlaylariniIsle(vm)
    }

    private fun gorseliGoster(uri: Uri) {
        secilenGorsel = uri
        b.userimageView.setPadding(0, 0, 0, 0)
        b.userimageView.imageTintList = null
        b.userimageView.setImageURI(uri)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable(GORSEL, secilenGorsel)
    }

    private companion object { const val GORSEL = "gorsel" }
}
