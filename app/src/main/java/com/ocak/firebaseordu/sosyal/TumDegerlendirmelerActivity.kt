package com.ocak.firebaseordu.sosyal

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

class TumDegerlendirmelerActivity : AppCompatActivity() {

    private lateinit var b: ActivityTumDegerlendirmelerBinding
    private var dinleyici: ListenerRegistration? = null
    private val adapter = DegerlendirmeAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTumDegerlendirmelerBinding.inflate(layoutInflater)
        setContentView(b.root)
        intent.getStringExtra(BASLIK)?.takeIf { it.isNotBlank() }?.let { title = "Yorumlar · $it" }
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
            adapter.submitList(Degerlendirmeler.sirala(liste, FirebaseAuth.getInstance().currentUser?.uid))
            b.bosMesaj.isVisible = liste.isEmpty()
        }) {
            b.bosMesaj.text = "Yorumlar yüklenemedi"
            b.bosMesaj.isVisible = true
            Toast.makeText(this, "Yorumları görmek için giriş yapın", Toast.LENGTH_SHORT).show()
        }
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
