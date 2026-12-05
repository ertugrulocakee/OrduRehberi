package com.ocak.firebaseordu.ui.hikaye

import com.ocak.firebaseordu.ui.ortak.gorselYukle

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.data.repository.HikayeDepo
import com.ocak.firebaseordu.data.repository.SosyalDepo
import com.ocak.firebaseordu.domain.Hesaplamalar
import com.ocak.firebaseordu.domain.HikayeGrubu
import com.ocak.firebaseordu.domain.HikayeMantigi
import com.ocak.firebaseordu.ui.ortak.Gezinme
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.MotionEvent
import android.view.animation.LinearInterpolator
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.ocak.firebaseordu.databinding.ActivityHikayeIzleyiciBinding
import com.squareup.picasso.Callback
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch

/**
 * Tam ekran hikaye izleyici. Her hikaye 5 sn gosterilir; sag tarafa dokunmak ileri,
 * sol tarafa geri, basili tutmak duraklatir. Bir kisinin hikayeleri bitince siradakine gecer.
 */
class HikayeIzleyiciActivity : AppCompatActivity() {

    private lateinit var b: ActivityHikayeIzleyiciBinding
    private var gruplar: List<HikayeGrubu> = emptyList()
    private var grupSirasi = 0
    private var hikayeSirasi = 0
    private var zamanlayici: ValueAnimator? = null
    private var basmaZamani = 0L
    private val benimUid get() = SosyalDepo.aktifUid

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityHikayeIzleyiciBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.kapat.setOnClickListener { finish() }
        b.sil.setOnClickListener { silmeyiSor() }
        dokunmalariBagla()
        val baslangic = intent.getStringExtra(UID).orEmpty()
        lifecycleScope.launch {
            val liste = runCatching { HikayeDepo.aktifler() }.getOrDefault(emptyList())
            gruplar = HikayeMantigi.grupla(liste, benimUid)
            grupSirasi = gruplar.indexOfFirst { it.uid == baslangic }.coerceAtLeast(0)
            if (gruplar.isEmpty()) {
                Toast.makeText(this@HikayeIzleyiciActivity, "Hikâyenin süresi dolmuş", Toast.LENGTH_SHORT).show()
                finish()
            } else grubuAc(gruplar[grupSirasi].baslangicSirasi(benimUid))
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun dokunmalariBagla() {
        b.gorsel.setOnTouchListener { v, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> { basmaZamani = SystemClock.uptimeMillis(); zamanlayici?.pause() }
                MotionEvent.ACTION_UP -> {
                    val kisa = SystemClock.uptimeMillis() - basmaZamani < 250
                    if (kisa) { if (e.x < v.width / 3f) onceki() else sonraki() } else zamanlayici?.resume()
                }
                MotionEvent.ACTION_CANCEL -> zamanlayici?.resume()
            }
            true
        }
    }

    private val grup get() = gruplar[grupSirasi]

    private fun grubuAc(sira: Int) {
        val g = grup
        b.ilerlemeler.removeAllViews()
        val bosluk = (3 * resources.displayMetrics.density).toInt()
        g.hikayeler.forEach { _ ->
            b.ilerlemeler.addView(LinearProgressIndicator(this).apply {
                max = 1000
                trackThickness = (2.5f * resources.displayMetrics.density).toInt()
                trackCornerRadius = trackThickness
                setIndicatorColor(0xFFFFFFFF.toInt())
                trackColor = 0x55FFFFFF
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = bosluk / 2; marginEnd = bosluk / 2
                }
            })
        }
        b.ad.text = g.ad
        if (g.resim.isNotBlank()) b.avatar.gorselYukle(g.resim) else b.avatar.setImageResource(R.drawable.ic_nav_profil)
        b.avatar.setOnClickListener { Gezinme.profiliAc(this, g.uid) }
        b.ad.setOnClickListener { Gezinme.profiliAc(this, g.uid) }
        hikayeyiGoster(sira)
    }

    private fun cubuk(i: Int) = b.ilerlemeler.getChildAt(i) as? LinearProgressIndicator

    private fun hikayeyiGoster(sira: Int) {
        zamanlayici?.cancel()
        hikayeSirasi = sira
        val h = grup.hikayeler[sira]
        for (i in grup.hikayeler.indices) cubuk(i)?.progress = if (i < sira) 1000 else 0
        b.zaman.text = Hesaplamalar.zamanOnce(System.currentTimeMillis(), h.tarihMs).removeSuffix(" önce")
        b.metin.text = h.metin
        b.metin.isVisible = h.metin.isNotBlank()
        val benim = h.uid == benimUid
        b.sil.isVisible = benim
        b.goruntulenme.isVisible = benim
        b.goruntulenme.text = "${h.gorenler.size} görüntüleme"
        b.yukleniyor.isVisible = true
        Picasso.get().load(h.gorselUrl).fit().centerInside().into(b.gorsel, object : Callback {
            override fun onSuccess() = baslat()
            override fun onError(e: Exception?) {
                Toast.makeText(this@HikayeIzleyiciActivity, "Hikâye yüklenemedi", Toast.LENGTH_SHORT).show()
                baslat()
            }
        })
        if (!benim) lifecycleScope.launch { HikayeDepo.gordum(h) }
    }

    private fun baslat() {
        if (isFinishing) return
        b.yukleniyor.isVisible = false
        zamanlayici?.cancel()
        val sira = hikayeSirasi
        zamanlayici = ValueAnimator.ofInt(0, 1000).apply {
            duration = SURE_MS
            interpolator = LinearInterpolator()
            addUpdateListener { cubuk(sira)?.progress = it.animatedValue as Int }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                private var iptal = false
                override fun onAnimationCancel(animation: android.animation.Animator) { iptal = true }
                override fun onAnimationEnd(animation: android.animation.Animator) { if (!iptal) sonraki() }
            })
            start()
        }
    }

    private fun sonraki() {
        when {
            hikayeSirasi < grup.hikayeler.lastIndex -> hikayeyiGoster(hikayeSirasi + 1)
            grupSirasi < gruplar.lastIndex -> { grupSirasi++; grubuAc(0) }
            else -> finish()
        }
    }

    private fun onceki() {
        when {
            hikayeSirasi > 0 -> hikayeyiGoster(hikayeSirasi - 1)
            grupSirasi > 0 -> { grupSirasi--; grubuAc(0) }
            else -> hikayeyiGoster(0)
        }
    }

    private fun silmeyiSor() {
        val h = grup.hikayeler[hikayeSirasi]
        zamanlayici?.pause()
        AlertDialog.Builder(this)
            .setTitle("Hikâye silinsin mi?")
            .setNegativeButton("Vazgeç") { _, _ -> zamanlayici?.resume() }
            .setOnCancelListener { zamanlayici?.resume() }
            .setPositiveButton("Sil") { _, _ ->
                lifecycleScope.launch {
                    runCatching { HikayeDepo.sil(h) }
                        .onSuccess { Toast.makeText(this@HikayeIzleyiciActivity, "Hikâye silindi", Toast.LENGTH_SHORT).show(); finish() }
                        .onFailure { Toast.makeText(this@HikayeIzleyiciActivity, "Silinemedi", Toast.LENGTH_SHORT).show() }
                }
            }.show()
    }

    override fun onPause() {
        zamanlayici?.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        zamanlayici?.resume()
    }

    override fun onDestroy() {
        zamanlayici?.cancel()
        super.onDestroy()
    }

    companion object {
        const val UID = "uid"
        const val SURE_MS = 5000L

        fun intent(c: Context, uid: String) = Intent(c, HikayeIzleyiciActivity::class.java).putExtra(UID, uid)
    }
}
