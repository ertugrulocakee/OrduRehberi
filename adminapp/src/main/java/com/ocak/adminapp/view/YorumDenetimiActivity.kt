package com.ocak.adminapp.view

import com.ocak.adminapp.util.TemelActivity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.adminapp.R
import com.ocak.adminapp.databinding.ActivityYorumDenetimiBinding
import com.ocak.adminapp.databinding.ItemDenetimBinding

/**
 * Ziyaretci uygulamasindaki yemek, turku, okul... degerlendirmelerinin denetimi.
 *  - Sikayetler: kullanicilarin bildirdigi yorumlar; yorum silinir ya da sikayet kapatilir.
 *  - Son yorumlar: tum iceriklerdeki en yeni degerlendirmeler.
 * Silme ve sikayet okuma, Firestore kurallarinda yalnizca yoneticiye aciktir.
 */
class YorumDenetimiActivity : TemelActivity() {

    private data class Kayit(
        val koleksiyon: String,
        val belgeId: String,
        val yorumUid: String,
        val ad: String,
        val metin: String,
        val icerikAdi: String,
        val puan: Int,
        val tarihMs: Long,
        /** Sikayet ise sikayet belgesinin kimligi ve sebebi. */
        val sikayetId: String? = null,
        val sebep: String = "",
    )

    private lateinit var b: ActivityYorumDenetimiBinding
    private val db get() = FirebaseFirestore.getInstance()
    private var kayitlar: List<Kayit> = emptyList()
    private var sikayetModu = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityYorumDenetimiBinding.inflate(layoutInflater)
        setContentView(b.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        b.liste.layoutManager = LinearLayoutManager(this)
        b.liste.adapter = adapter
        b.sekmeler.setOnCheckedStateChangeListener { _, secili ->
            sikayetModu = secili.firstOrNull() != R.id.sekmeTumu
            yukle()
        }
        b.yenile.setOnRefreshListener { yukle() }
        yukle()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun yukle() {
        b.yenile.isRefreshing = true
        if (sikayetModu) {
            db.collection("Sikayetler").get()
                .addOnSuccessListener { s -> goster(s.documents.map(::sikayettenKayit).sortedByDescending { it.tarihMs }) }
                .addOnFailureListener { hata(it) }
        } else {
            db.collectionGroup("Degerlendirmeler").limit(1000).get()
                .addOnSuccessListener { s -> goster(s.documents.mapNotNull(::yorumdanKayit).sortedByDescending { it.tarihMs }.take(200)) }
                .addOnFailureListener { hata(it) }
        }
    }

    private fun sikayettenKayit(d: DocumentSnapshot) = Kayit(
        koleksiyon = d.getString("koleksiyon").orEmpty(),
        belgeId = d.getString("belgeId").orEmpty(),
        yorumUid = d.getString("yorumUid").orEmpty(),
        ad = d.getString("yorumAd").orEmpty(),
        metin = d.getString("yorumMetni").orEmpty(),
        icerikAdi = d.getString("icerikAdi").orEmpty(),
        puan = 0,
        tarihMs = d.getTimestamp("tarih")?.toDate()?.time ?: 0L,
        sikayetId = d.id,
        sebep = d.getString("sebep").orEmpty(),
    )

    private fun yorumdanKayit(d: DocumentSnapshot): Kayit? {
        val icerik = d.reference.parent.parent ?: return null
        return Kayit(
            koleksiyon = icerik.parent.id,
            belgeId = icerik.id,
            yorumUid = d.id,
            ad = d.getString("ad").orEmpty(),
            metin = d.getString("metin").orEmpty(),
            icerikAdi = d.getString("icerikAdi").orEmpty(),
            puan = d.getLong("puan")?.toInt() ?: 0,
            tarihMs = d.getTimestamp("tarih")?.toDate()?.time ?: 0L,
        )
    }

    private fun goster(liste: List<Kayit>) {
        kayitlar = liste
        b.yenile.isRefreshing = false
        @Suppress("NotifyDataSetChanged")
        adapter.notifyDataSetChanged()
        b.bosMesaj.isVisible = liste.isEmpty()
        b.bosMesaj.text = if (sikayetModu) "Bekleyen şikâyet yok 🎉" else "Henüz yorum yok"
        b.sekmeSikayetler.text = if (sikayetModu) "Şikâyetler (${liste.size})" else "Şikâyetler"
    }

    private fun hata(e: Exception) {
        b.yenile.isRefreshing = false
        Toast.makeText(this, "Yüklenemedi: ${e.localizedMessage}\nYönetici hesabıyla giriş yaptığınızdan emin olun.", Toast.LENGTH_LONG).show()
    }

    private fun yorumuSil(k: Kayit) {
        AlertDialog.Builder(this)
            .setTitle("Yorum silinsin mi?")
            .setMessage("\"${k.metin.take(120)}\"\n\n${k.ad} kullanıcısının bu yorumu kalıcı olarak kaldırılacak.")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Sil") { _, _ ->
                val batch = db.batch()
                batch.delete(db.collection(k.koleksiyon).document(k.belgeId).collection("Degerlendirmeler").document(k.yorumUid))
                // Ayni yoruma ait tum acik sikayetleri de kapat
                kayitlar.filter { it.sikayetId != null && it.koleksiyon == k.koleksiyon && it.belgeId == k.belgeId && it.yorumUid == k.yorumUid }
                    .forEach { batch.delete(db.collection("Sikayetler").document(it.sikayetId!!)) }
                batch.commit()
                    .addOnSuccessListener { Toast.makeText(this, "Yorum silindi", Toast.LENGTH_SHORT).show(); yukle() }
                    .addOnFailureListener { hata(it) }
            }.show()
    }

    private fun sikayetiKapat(k: Kayit) {
        val id = k.sikayetId ?: return
        db.collection("Sikayetler").document(id).delete()
            .addOnSuccessListener { Toast.makeText(this, "Şikâyet kapatıldı, yorum yerinde kaldı", Toast.LENGTH_SHORT).show(); yukle() }
            .addOnFailureListener { hata(it) }
    }

    private val adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        override fun getItemCount() = kayitlar.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val v = ItemDenetimBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return object : RecyclerView.ViewHolder(v.root) {}.also { it.itemView.tag = v }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val v = holder.itemView.tag as ItemDenetimBinding
            val k = kayitlar[position]
            v.baslik.text = listOf(k.icerikAdi.ifBlank { k.belgeId }, k.koleksiyon).joinToString(" · ")
            val yildiz = if (k.puan in 1..5) " · " + "★".repeat(k.puan) + "☆".repeat(5 - k.puan) else ""
            v.yazar.text = "${k.ad.ifBlank { "İsimsiz" }}$yildiz · ${zaman(k.tarihMs)}"
            v.metin.text = k.metin
            v.sebep.isVisible = k.sikayetId != null
            v.sebep.text = "Şikâyet: ${k.sebep}"
            v.kapat.isVisible = k.sikayetId != null
            v.kapat.setOnClickListener { sikayetiKapat(k) }
            v.sil.setOnClickListener { yorumuSil(k) }
        }
    }

    private fun zaman(ms: Long): String {
        if (ms <= 0) return ""
        val dk = (System.currentTimeMillis() - ms) / 60_000
        return when {
            dk < 1 -> "az önce"
            dk < 60 -> "$dk dk önce"
            dk < 1440 -> "${dk / 60} sa önce"
            else -> "${dk / 1440} gün önce"
        }
    }
}
