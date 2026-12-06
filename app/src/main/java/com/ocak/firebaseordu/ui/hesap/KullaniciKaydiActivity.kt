package com.ocak.firebaseordu.ui.hesap

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.ocak.firebaseordu.databinding.ActivityCreateBinding
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import com.ocak.firebaseordu.ui.ortak.topla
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
            b.buttonCreate.text = if (m) "Hesap oluşturuluyor…" else getString(com.ocak.firebaseordu.R.string.kayit_buton)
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
