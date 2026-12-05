package com.ocak.firebaseordu.ui.katalog

import com.ocak.firebaseordu.ui.degerlendirme.YorumBolumuFragment
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.ocak.firebaseordu.databinding.ActivityMuzikDetayiBinding

/**
 * Yoresel muzik calar. Ses dosyasi arka planda hazirlanir (prepareAsync);
 * dosya henuz gelmemisse ya da acilamiyorsa uygulama cokmez, kullaniciya bilgi verilir.
 */
class MuzikDetayiActivity : TemelActivity() {

    private lateinit var binding: ActivityMuzikDetayiBinding

    private var oynatici: MediaPlayer? = null
    private var hazir = false
    private var hazirlanincaCal = false
    private var muzikDosyasi = ""
    private var dinleyici: ListenerRegistration? = null
    private val zamanlayici = Handler(Looper.getMainLooper())

    private val ilerlemeGuncelle = object : Runnable {
        override fun run() {
            val o = oynatici ?: return
            if (hazir) {
                binding.muzikIlerleme.progress = o.currentPosition
                binding.sureGecen.text = sure(o.currentPosition)
            }
            zamanlayici.postDelayed(this, 500)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMuzikDetayiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val ad = intent.getStringExtra("ad").orEmpty()
        val id = intent.getStringExtra("id").orEmpty()
        YorumBolumuFragment.ekle(this, savedInstanceState, "Muzik", "muzikadi", ad, id.takeUnless { it.isBlank() || it == "null" })
        title = ad.ifBlank { "Müzik" }
        binding.muzikDetayiAd.text = ad

        verileriAl(id, ad)
        kontrolleriBagla()
    }

    private fun verileriAl(id: String, ad: String) {
        val db = FirebaseFirestore.getInstance()
        val sorgu = if (id.isNotBlank()) db.collection("Muzik").whereEqualTo(com.google.firebase.firestore.FieldPath.documentId(), id)
        else db.collection("Muzik").whereEqualTo("muzikadi", ad)
        dinleyici = sorgu.addSnapshotListener { snapshot, hata ->
            if (hata != null) {
                uyar(hata.localizedMessage)
                return@addSnapshotListener
            }
            val d = snapshot?.documents?.firstOrNull() ?: return@addSnapshotListener
            binding.muzikDetayiAd.text = d.getString("muzikadi").orEmpty().ifBlank { ad }
            val tur = d.getString("muzikturu").orEmpty()
            binding.muzikDetayiTur.text = tur
            binding.muzikDetayiTur.isVisible = tur.isNotBlank()
            binding.muzikDetayiSeslendiren.text = d.getString("muzikseslendiren").orEmpty()
            muzikDosyasi = d.getString("muzikdosyasi").orEmpty()
        }
    }

    private fun kontrolleriBagla() {
        binding.idBtnPlay.setOnClickListener { cal() }
        binding.idBtnPause.setOnClickListener {
            if (hazir && oynatici?.isPlaying == true) oynatici?.pause()
            hazirlanincaCal = false
        }
        binding.idBtnStop.setOnClickListener { durdur() }

        binding.muzikIlerleme.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser && hazir) {
                    oynatici?.seekTo(progress)
                    binding.sureGecen.text = sure(progress)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun cal() {
        if (muzikDosyasi.isBlank()) {
            uyar("Parça henüz yükleniyor, birazdan tekrar deneyin")
            return
        }
        val mevcut = oynatici
        if (mevcut != null) {
            if (hazir) mevcut.start() else hazirlanincaCal = true
            return
        }
        hazir = false
        hazirlanincaCal = true
        binding.muzikYukleniyor.isVisible = true
        val yeni = MediaPlayer()
        oynatici = yeni
        try {
            yeni.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            yeni.setDataSource(muzikDosyasi)
            yeni.setOnPreparedListener { o ->
                hazir = true
                binding.muzikYukleniyor.isVisible = false
                binding.muzikIlerleme.isEnabled = true
                binding.muzikIlerleme.max = o.duration.coerceAtLeast(0)
                binding.sureToplam.text = sure(o.duration)
                if (hazirlanincaCal) o.start()
                zamanlayici.removeCallbacks(ilerlemeGuncelle)
                zamanlayici.post(ilerlemeGuncelle)
            }
            yeni.setOnCompletionListener {
                binding.muzikIlerleme.progress = 0
                binding.sureGecen.text = sure(0)
                it.seekTo(0)
            }
            yeni.setOnErrorListener { _, _, _ ->
                uyar("Parça çalınamadı. İnternet bağlantınızı kontrol edin.")
                durdur()
                true
            }
            yeni.prepareAsync()
        } catch (e: Exception) {
            uyar("Parça çalınamadı. İnternet bağlantınızı kontrol edin.")
            durdur()
        }
    }

    private fun durdur() {
        zamanlayici.removeCallbacks(ilerlemeGuncelle)
        oynatici?.let { runCatching { it.reset() }; it.release() }
        oynatici = null
        hazir = false
        hazirlanincaCal = false
        if (::binding.isInitialized) {
            binding.muzikYukleniyor.isVisible = false
            binding.muzikIlerleme.progress = 0
            binding.muzikIlerleme.isEnabled = false
            binding.sureGecen.text = sure(0)
        }
    }

    private fun sure(ms: Int): String {
        val sn = (ms.coerceAtLeast(0) / 1000)
        return "%d:%02d".format(sn / 60, sn % 60)
    }

    private fun uyar(mesaj: String?) =
        Toast.makeText(this, mesaj ?: "Bir hata oluştu", Toast.LENGTH_SHORT).show()

    override fun onPause() {
        super.onPause()
        if (hazir && oynatici?.isPlaying == true) oynatici?.pause()
    }

    override fun onDestroy() {
        dinleyici?.remove()
        durdur()
        super.onDestroy()
    }
}
