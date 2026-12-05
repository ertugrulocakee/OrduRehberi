package com.ocak.adminapp.view

import com.ocak.adminapp.util.TemelActivity

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.ocak.adminapp.databinding.ActivityOrdusporYonetimiBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Orduspor bolumunun yonetimi: mac ekleme, skor girme, mac silme ve kulup tarihcesi.
 * Ziyaretci uygulamasi OrdusporMaclari koleksiyonunu ve Orduspor/kulup belgesini okur.
 */
class OrdusporYonetimiActivity : TemelActivity() {

    private lateinit var binding: ActivityOrdusporYonetimiBinding
    private val db = FirebaseFirestore.getInstance()
    private var dinleyici: ListenerRegistration? = null
    private val secilenTarih: Calendar = Calendar.getInstance()
    private var tarihSecildi = false
    private val bicim = SimpleDateFormat("d MMMM yyyy EEEE, HH:mm", Locale("tr", "TR"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrdusporYonetimiBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "Orduspor Yönetimi"

        binding.tarihSec.setOnClickListener { tarihSec() }
        binding.macEkle.setOnClickListener { macEkle() }
        binding.tarihceDuzenle.setOnClickListener { tarihceDuzenle() }

        dinleyici = db.collection("OrdusporMaclari").orderBy("tarih", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, e ->
                if (e != null) { uyar(e.localizedMessage); return@addSnapshotListener }
                binding.maclar.removeAllViews()
                snap?.documents.orEmpty().forEach { d ->
                    val rakip = d.getString("rakip").orEmpty()
                    val tarih = d.getTimestamp("tarih")?.toDate()
                    val ic = d.getBoolean("icSaha") ?: true
                    val o = d.getLong("ordusporGol")
                    val r = d.getLong("rakipGol")
                    val skor = if (o != null && r != null) {
                        if (ic) "Orduspor $o - $r $rakip" else "$rakip $r - $o Orduspor"
                    } else {
                        if (ic) "Orduspor - $rakip" else "$rakip - Orduspor"
                    }
                    binding.maclar.addView(TextView(this).apply {
                        text = "$skor\n${tarih?.let { bicim.format(it) }.orEmpty()} · ${d.getString("lig").orEmpty()}"
                        textSize = 15f
                        setPadding(0, 18, 0, 18)
                        setOnClickListener { macSecenekleri(d.id, rakip) }
                    })
                }
            }
    }

    private fun tarihSec() {
        val c = secilenTarih
        DatePickerDialog(this, { _, y, m, g ->
            c.set(y, m, g)
            TimePickerDialog(this, { _, s, dk ->
                c.set(Calendar.HOUR_OF_DAY, s); c.set(Calendar.MINUTE, dk); c.set(Calendar.SECOND, 0)
                tarihSecildi = true
                binding.tarihSec.text = bicim.format(c.time)
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun macEkle() {
        val rakip = binding.rakip.text.toString().trim()
        if (rakip.isEmpty() || !tarihSecildi) {
            uyar("Rakip ve maç tarihi zorunludur"); return
        }
        val veri = hashMapOf<String, Any>(
            "rakip" to rakip,
            "lig" to binding.lig.text.toString().trim(),
            "stat" to binding.stat.text.toString().trim(),
            "icSaha" to binding.icSaha.isChecked,
            "tarih" to Timestamp(secilenTarih.time),
        )
        db.collection("OrdusporMaclari").add(veri)
            .addOnSuccessListener {
                uyar("Maç eklendi")
                binding.rakip.text.clear()
                tarihSecildi = false
                binding.tarihSec.text = "Tarih ve saat seç"
            }
            .addOnFailureListener { uyar(it.localizedMessage) }
    }

    private fun macSecenekleri(macId: String, rakip: String) {
        AlertDialog.Builder(this)
            .setTitle("Orduspor - $rakip")
            .setItems(arrayOf("Skoru gir / düzelt", "Skoru temizle", "Maçı sil")) { _, i ->
                when (i) {
                    0 -> skorGir(macId, rakip)
                    1 -> db.collection("OrdusporMaclari").document(macId)
                        .update(mapOf("ordusporGol" to FieldValue.delete(), "rakipGol" to FieldValue.delete()))
                    2 -> AlertDialog.Builder(this).setMessage("Maç silinsin mi? (Bu maça yapılan tahminler puan tablosundan da düşer.)")
                        .setPositiveButton("Sil") { _, _ -> db.collection("OrdusporMaclari").document(macId).delete() }
                        .setNegativeButton("Vazgeç", null).show()
                }
            }
            .show()
    }

    private fun skorGir(macId: String, rakip: String) {
        fun sayiKutusu(ipucu: String) = EditText(this).apply {
            hint = ipucu; inputType = InputType.TYPE_CLASS_NUMBER
        }
        val orduspor = sayiKutusu("Orduspor golü")
        val rakipKutusu = sayiKutusu("$rakip golü")
        val kap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(48, 16, 48, 0)
            addView(orduspor); addView(rakipKutusu)
        }
        AlertDialog.Builder(this)
            .setTitle("Maç sonucu")
            .setView(kap)
            .setPositiveButton("Kaydet") { _, _ ->
                val o = orduspor.text.toString().toLongOrNull()
                val r = rakipKutusu.text.toString().toLongOrNull()
                if (o == null || r == null) { uyar("İki skoru da girin"); return@setPositiveButton }
                db.collection("OrdusporMaclari").document(macId)
                    .update(mapOf("ordusporGol" to o, "rakipGol" to r))
                    .addOnSuccessListener { uyar("Skor kaydedildi; tahmin puanları otomatik hesaplanır") }
                    .addOnFailureListener { uyar(it.localizedMessage) }
            }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    private fun tarihceDuzenle() {
        val belge = db.collection("Orduspor").document("kulup")
        belge.get().addOnSuccessListener { d ->
            val kutu = EditText(this).apply {
                setText(d.getString("tarihce").orEmpty())
                hint = "Boş bırakılırsa uygulamadaki varsayılan metin gösterilir"
                minLines = 6
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                        InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            }
            AlertDialog.Builder(this)
                .setTitle("Kulüp tarihçesi")
                .setView(kutu)
                .setPositiveButton("Kaydet") { _, _ ->
                    belge.set(mapOf("tarihce" to kutu.text.toString().trim()), SetOptions.merge())
                        .addOnSuccessListener { uyar("Tarihçe güncellendi") }
                        .addOnFailureListener { uyar(it.localizedMessage) }
                }
                .setNegativeButton("Vazgeç", null)
                .show()
        }.addOnFailureListener { uyar(it.localizedMessage) }
    }

    private fun uyar(mesaj: String?) = Toast.makeText(this, mesaj ?: "Bir hata oluştu", Toast.LENGTH_LONG).show()

    override fun onDestroy() {
        dinleyici?.remove()
        super.onDestroy()
    }
}
