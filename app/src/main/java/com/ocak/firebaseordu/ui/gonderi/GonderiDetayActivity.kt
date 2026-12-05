package com.ocak.firebaseordu.ui.gonderi

import com.ocak.firebaseordu.data.repository.SosyalDepo
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.firebaseordu.ui.akis.AkisAdapter
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.ListenerRegistration
import com.ocak.firebaseordu.databinding.ActivityGonderiDetayBinding
import kotlinx.coroutines.launch

/** Izgaradan (Kesfet, profil) acilan tek gonderi: akistaki kartin aynisi, canli. */
class GonderiDetayActivity : TemelActivity(), AkisAdapter.Olaylar {

    private lateinit var b: ActivityGonderiDetayBinding
    private val adapter = AkisAdapter(this)
    private var dinleyici: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityGonderiDetayBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.liste.layoutManager = LinearLayoutManager(this)
        b.liste.adapter = adapter
        val id = intent.getStringExtra(GONDERI_ID).orEmpty()
        if (id.isBlank()) { b.bosMesaj.isVisible = true; return }
        dinleyici = SosyalDepo.gonderiyiDinle(id) { g ->
            adapter.submitList(listOfNotNull(g))
            b.bosMesaj.isVisible = g == null
            g?.let { title = it.kullaniciAdi.ifBlank { "Deneyim" } }
        }
    }

    override fun begen(gonderi: AkisGonderisi, begen: Boolean) {
        if (SosyalDepo.aktifUid == null) return uyar("Beğenmek için giriş yapmalısınız")
        lifecycleScope.launch { runCatching { SosyalDepo.begen(gonderi.id, begen) }.onFailure { uyar(it.localizedMessage) } }
    }

    override fun yorumlar(gonderi: AkisGonderisi) = Gezinme.yorumlariAc(this, gonderi.id)
    override fun paylas(gonderi: AkisGonderisi) = Gezinme.paylas(this, gonderi)
    override fun profil(uid: String) = Gezinme.profiliAc(this, uid)

    override fun sil(gonderi: AkisGonderisi) {
        AlertDialog.Builder(this)
            .setTitle("Deneyimi sil")
            .setMessage("Bu paylaşım kalıcı olarak silinecek. Emin misiniz?")
            .setPositiveButton("Sil") { _, _ ->
                lifecycleScope.launch {
                    runCatching { SosyalDepo.gonderiSil(gonderi.id) }
                        .onSuccess { uyar("Deneyim silindi"); finish() }
                        .onFailure { uyar(it.localizedMessage) }
                }
            }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    private fun uyar(m: String?) = Toast.makeText(this, m ?: "Bir hata oluştu", Toast.LENGTH_SHORT).show()

    override fun onDestroy() {
        dinleyici?.remove()
        super.onDestroy()
    }

    companion object {
        const val GONDERI_ID = "gonderiId"
    }
}
