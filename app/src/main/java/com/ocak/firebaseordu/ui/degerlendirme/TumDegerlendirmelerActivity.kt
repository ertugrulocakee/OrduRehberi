package com.ocak.firebaseordu.ui.degerlendirme

import com.ocak.firebaseordu.data.repository.DegerlendirmeDepo
import com.ocak.firebaseordu.domain.Degerlendirme
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import com.ocak.firebaseordu.databinding.ActivityTumDegerlendirmelerBinding

class TumDegerlendirmelerActivity : TemelActivity() {

    private lateinit var b: ActivityTumDegerlendirmelerBinding
    private var dinleyici: ListenerRegistration? = null
    private lateinit var adapter: DegerlendirmeAdapter
    private var son: List<Degerlendirme> = emptyList()
    private var faydaliyaGore = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTumDegerlendirmelerBinding.inflate(layoutInflater)
        setContentView(b.root)
        intent.getStringExtra(BASLIK)?.takeIf { it.isNotBlank() }?.let { title = "Yorumlar · $it" }
        adapter = DegerlendirmeAdapter(this)
        b.siralama.setOnCheckedStateChangeListener { _, secili ->
            faydaliyaGore = secili.firstOrNull() == com.ocak.firebaseordu.R.id.siralaFaydali
            goster()
        }
        b.liste.layoutManager = LinearLayoutManager(this)
        b.liste.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
        b.liste.adapter = adapter

        val koleksiyon = intent.getStringExtra(KOLEKSIYON)
        val belgeId = intent.getStringExtra(BELGE_ID)
        if (koleksiyon.isNullOrBlank() || belgeId.isNullOrBlank()) {
            b.bosMesaj.isVisible = true
            return
        }
        dinleyici = DegerlendirmeDepo.dinle(koleksiyon, belgeId, { liste ->
            son = liste
            goster()
        }) {
            b.bosMesaj.text = "Yorumlar yüklenemedi"
            b.bosMesaj.isVisible = true
            Toast.makeText(this, "Yorumları görmek için giriş yapın", Toast.LENGTH_SHORT).show()
        }
    }

    private fun goster() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        adapter.submitList(if (faydaliyaGore) Degerlendirmeler.faydaliyaGoreSirala(son, uid) else Degerlendirmeler.sirala(son, uid))
        b.bosMesaj.isVisible = son.isEmpty()
        val ozet = Degerlendirmeler.ozetle(son)
        b.ozet.text = if (ozet.adet == 0) "" else
            "★ ${Hesaplamalar.puanMetni(ozet.ortalama)} · ${ozet.adet} değerlendirme · ${son.count { it.foto.isNotBlank() }} fotoğraf"
    }

    override fun onDestroy() {
        dinleyici?.remove()
        super.onDestroy()
    }

    companion object {
        const val KOLEKSIYON = "koleksiyon"
        const val BELGE_ID = "belgeId"
        const val BASLIK = "baslik"

        fun intent(c: Context, koleksiyon: String, belgeId: String, baslik: String) =
            Intent(c, TumDegerlendirmelerActivity::class.java)
                .putExtra(KOLEKSIYON, koleksiyon).putExtra(BELGE_ID, belgeId).putExtra(BASLIK, baslik)
    }
}
