package com.ocak.firebaseordu.ui.gonderi

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.data.repository.SosyalDepo
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.model.GonderiYorumu
import com.ocak.firebaseordu.ui.ortak.Gezinme
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.ListenerRegistration
import com.ocak.firebaseordu.databinding.ActivityGonderiYorumlariBinding
import com.ocak.firebaseordu.databinding.ItemGonderiYorumuBinding
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch

/** Bir deneyim paylasimina yazilan yorumlar; anlik guncellenir. */
class GonderiYorumlariActivity : TemelActivity() {

    private lateinit var binding: ActivityGonderiYorumlariBinding
    private lateinit var gonderiId: String
    private var dinleyici: ListenerRegistration? = null
    private val adapter = YorumAdapter { yorum -> silmeyiSor(yorum) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGonderiYorumlariBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "Yorumlar"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        gonderiId = intent.getStringExtra(GONDERI_ID).orEmpty()
        if (gonderiId.isBlank()) { finish(); return }

        binding.liste.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        binding.liste.adapter = adapter
        binding.gonder.setOnClickListener { gonder() }

        dinleyici = SosyalDepo.yorumlariDinle(gonderiId) { yorumlar ->
            adapter.submitList(yorumlar) {
                if (yorumlar.isNotEmpty()) binding.liste.scrollToPosition(yorumlar.size - 1)
            }
            binding.bosMesaj.isVisible = yorumlar.isEmpty()
        }
    }

    private fun gonder() {
        val metin = binding.yorumKutusu.text.toString().trim()
        if (metin.isEmpty()) return
        binding.gonder.isEnabled = false
        lifecycleScope.launch {
            runCatching { SosyalDepo.yorumEkle(gonderiId, metin) }
                .onSuccess { binding.yorumKutusu.text.clear() }
                .onFailure { Toast.makeText(this@GonderiYorumlariActivity, it.localizedMessage, Toast.LENGTH_LONG).show() }
            binding.gonder.isEnabled = true
        }
    }

    private fun silmeyiSor(yorum: GonderiYorumu) {
        if (yorum.uid != SosyalDepo.aktifUid) return
        AlertDialog.Builder(this)
            .setMessage("Yorumunuz silinsin mi?")
            .setPositiveButton("Sil") { _, _ ->
                lifecycleScope.launch { runCatching { SosyalDepo.yorumSil(gonderiId, yorum.id) } }
            }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish(); return true
    }

    override fun onDestroy() {
        dinleyici?.remove()
        super.onDestroy()
    }

    private class YorumAdapter(private val uzunBasma: (GonderiYorumu) -> Unit) :
        ListAdapter<GonderiYorumu, YorumAdapter.T>(object : DiffUtil.ItemCallback<GonderiYorumu>() {
            override fun areItemsTheSame(a: GonderiYorumu, b: GonderiYorumu) = a.id == b.id
            override fun areContentsTheSame(a: GonderiYorumu, b: GonderiYorumu) = a == b
        }) {
        class T(val b: ItemGonderiYorumuBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            T(ItemGonderiYorumuBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: T, position: Int) {
            val y = getItem(position)
            holder.b.baslik.text = y.kullaniciAdi
            holder.b.metin.text = y.metin
            holder.b.zaman.text = Hesaplamalar.zamanOnce(System.currentTimeMillis(), y.tarihMs) +
                    if (y.uid == SosyalDepo.aktifUid) " · silmek için basılı tut" else ""
            if (y.kullaniciResmi.startsWith("http")) {
                Picasso.get().load(y.kullaniciResmi).placeholder(R.drawable.ic_nav_profil).into(holder.b.avatar)
            } else holder.b.avatar.setImageResource(R.drawable.ic_nav_profil)
            holder.b.avatar.setOnClickListener { Gezinme.profiliAc(it.context, y.uid) }
            holder.b.root.setOnLongClickListener { uzunBasma(y); true }
        }
    }

    companion object {
        const val GONDERI_ID = "gonderiId"
    }
}
