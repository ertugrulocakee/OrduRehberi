package com.ocak.ordu.feature.rehber.katalog

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.domain.model.Muzik
import com.ocak.ordu.feature.rehber.databinding.ActivityMuzikDetayiBinding

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import android.widget.Toast
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint

/** Turku calar: parca bilgisi ViewModel'den gelir, MediaPlayer ekranin yasam dongusune bagli kalir. */
@AndroidEntryPoint
class MuzikDetayiActivity : KatalogDetayActivity<Muzik>(KatalogTuru.MUZIK) {

    private lateinit var binding: ActivityMuzikDetayiBinding
    private var oynatici: MediaPlayer? = null
    private var hazir = false
    private var hazirlanincaCal = false
    private var muzikDosyasi = ""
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
        binding.muzikDetayiAd.text = intent.getStringExtra("ad").orEmpty()
        kontrolleriBagla()
        durumuBagla()
    }

    override fun goster(icerik: Muzik) {
        binding.muzikDetayiAd.text = icerik.ad
        binding.muzikDetayiTur.text = icerik.muzikTuru
        binding.muzikDetayiTur.isVisible = icerik.muzikTuru.isNotBlank()
        binding.muzikDetayiSeslendiren.text = icerik.seslendiren
        muzikDosyasi = icerik.dosya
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
            uyar(metin(MR.string.parca_henuz_yukleniyor_birazdan))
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
                uyar(metin(MR.string.parca_calinamadi_internet))
                durdur()
                true
            }
            yeni.prepareAsync()
        } catch (e: Exception) {
            uyar(metin(MR.string.parca_calinamadi_internet))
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
        Toast.makeText(this, mesaj ?: metin(MR.string.bir_hata_olustu), Toast.LENGTH_SHORT).show()

    override fun onPause() {
        super.onPause()
        if (hazir && oynatici?.isPlaying == true) oynatici?.pause()
    }

    override fun onDestroy() {
        durdur()
        super.onDestroy()
    }
}
