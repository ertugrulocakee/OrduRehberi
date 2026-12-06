package com.ocak.adminapp.ui.orduspor

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import com.ocak.adminapp.databinding.ActivityOrdusporYonetimiBinding
import com.ocak.adminapp.domain.model.Mac
import com.ocak.adminapp.ui.ortak.TemelActivity
import com.ocak.adminapp.ui.ortak.kisaMesaj
import com.ocak.adminapp.ui.ortak.topla
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Orduspor bolumunun yonetimi: mac ekleme, skor girme, mac silme ve kulup tarihcesi.
 * Ziyaretci uygulamasi OrdusporMaclari koleksiyonunu ve Orduspor/kulup belgesini okur.
 */
@AndroidEntryPoint
class OrdusporYonetimiActivity : TemelActivity() {

    private lateinit var b: ActivityOrdusporYonetimiBinding
    private val vm: OrdusporYonetimiViewModel by viewModels()
    private val bicim = SimpleDateFormat("d MMMM yyyy EEEE, HH:mm", Locale("tr", "TR"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityOrdusporYonetimiBinding.inflate(layoutInflater)
        setContentView(b.root)
        supportActionBar?.title = "Orduspor Yönetimi"
        b.tarihSec.setOnClickListener { tarihSec() }
        b.macEkle.setOnClickListener {
            vm.macEkle(b.rakip.text.toString(), b.lig.text.toString(), b.stat.text.toString(), b.icSaha.isChecked)
        }
        b.tarihceDuzenle.setOnClickListener { vm.tarihceyiAc() }

        topla(vm.form) { f ->
            b.tarihSec.text = f.tarihMs?.let { bicim.format(Date(it)) } ?: "Tarih ve saat seç"
            b.macEkle.isEnabled = !f.kaydediliyor
        }
        topla(vm.maclar) { liste ->
            b.maclar.removeAllViews()
            liste.forEach { m ->
                b.maclar.addView(TextView(this).apply {
                    text = "${m.skorMetni}\n${if (m.tarihMs > 0) bicim.format(Date(m.tarihMs)) else ""} · ${m.lig}"
                    textSize = 15f
                    setPadding(0, 18, 0, 18)
                    setOnClickListener { macSecenekleri(m) }
                })
            }
        }
        topla(vm.olaylar) { o ->
            when (o) {
                is OrdusporOlayi.Mesaj -> kisaMesaj(o.metin)
                OrdusporOlayi.MacEklendi -> b.rakip.text.clear()
                is OrdusporOlayi.TarihceDuzenle -> tarihceDuzenle(o.metin)
            }
        }
    }

    private fun tarihSec() {
        val c = Calendar.getInstance().apply { vm.form.value.tarihMs?.let { timeInMillis = it } }
        DatePickerDialog(this, { _, y, m, g ->
            c.set(y, m, g)
            TimePickerDialog(this, { _, s, dk ->
                c.set(Calendar.HOUR_OF_DAY, s); c.set(Calendar.MINUTE, dk); c.set(Calendar.SECOND, 0)
                vm.tarihSec(c.timeInMillis)
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun macSecenekleri(m: Mac) {
        AlertDialog.Builder(this)
            .setTitle("Orduspor - ${m.rakip}")
            .setItems(arrayOf("Skoru gir / düzelt", "Skoru temizle", "Maçı sil")) { _, i ->
                when (i) {
                    0 -> skorGir(m)
                    1 -> vm.skoruTemizle(m)
                    2 -> AlertDialog.Builder(this)
                        .setMessage("Maç silinsin mi? (Bu maça yapılan tahminler puan tablosundan da düşer.)")
                        .setPositiveButton("Sil") { _, _ -> vm.macSil(m) }
                        .setNegativeButton("Vazgeç", null).show()
                }
            }.show()
    }

    private fun skorGir(m: Mac) {
        fun sayiKutusu(ipucu: String, deger: Long?) = EditText(this).apply {
            hint = ipucu; inputType = InputType.TYPE_CLASS_NUMBER; deger?.let { setText(it.toString()) }
        }
        val orduspor = sayiKutusu("Orduspor golü", m.ordusporGol)
        val rakip = sayiKutusu("${m.rakip} golü", m.rakipGol)
        val kap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(48, 16, 48, 0)
            addView(orduspor); addView(rakip)
        }
        AlertDialog.Builder(this)
            .setTitle("Maç sonucu")
            .setView(kap)
            .setPositiveButton("Kaydet") { _, _ -> vm.skorGir(m, orduspor.text.toString(), rakip.text.toString()) }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    private fun tarihceDuzenle(mevcut: String) {
        val kutu = EditText(this).apply {
            setText(mevcut)
            hint = "Boş bırakılırsa uygulamadaki varsayılan metin gösterilir"
            minLines = 6
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }
        AlertDialog.Builder(this)
            .setTitle("Kulüp tarihçesi")
            .setView(kutu)
            .setPositiveButton("Kaydet") { _, _ -> vm.tarihceKaydet(kutu.text.toString()) }
            .setNegativeButton("Vazgeç", null)
            .show()
    }
}
