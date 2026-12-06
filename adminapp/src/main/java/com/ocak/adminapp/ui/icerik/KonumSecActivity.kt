package com.ocak.adminapp.ui.icerik

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContract
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.ocak.adminapp.R
import com.ocak.adminapp.domain.model.Konum
import com.ocak.adminapp.ui.ortak.TemelActivity
import com.ocak.adminapp.ui.ortak.kisaMesaj

/**
 * Yeni icerigin haritadaki yeri: uzun basilan nokta isaretlenir, "Kaydet" ile forma doner.
 * Eskiden her tur icin ayri bir harita ekrani vardi; hepsi bu ekranla birlesti.
 */
class KonumSecActivity : TemelActivity() {

    private var secilen: LatLng? = null
    private lateinit var harita: GoogleMap

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_maps)
        title = "Konumu işaretleyin"
        secilen = savedInstanceState?.getDoubleArray(SECILEN)?.let { LatLng(it[0], it[1]) }
        (supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment).getMapAsync { m ->
            harita = m
            m.setOnMapLongClickListener { isaretle(it); kisaMesaj("Konum seçildi; kaydetmek için Kaydet'e dokunun") }
            secilen?.let(::isaretle) ?: m.moveCamera(CameraUpdateFactory.newLatLngZoom(ORDU, 13f))
        }
        if (savedInstanceState == null) kisaMesaj("Haritada yerin üstüne uzun basın")
    }

    private fun isaretle(nokta: LatLng) {
        secilen = nokta
        harita.clear()
        harita.addMarker(MarkerOptions().position(nokta).title(intent.getStringExtra(EK_AD)))
        harita.animateCamera(CameraUpdateFactory.newLatLngZoom(nokta, 16f))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        secilen?.let { outState.putDoubleArray(SECILEN, doubleArrayOf(it.latitude, it.longitude)) }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menu.add(0, KAYDET, 0, "Kaydet").setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId != KAYDET) return super.onOptionsItemSelected(item)
        val n = secilen ?: run { kisaMesaj("Önce haritada uzun basarak konumu işaretleyin"); return true }
        setResult(Activity.RESULT_OK, Intent().putExtra(EK_ENLEM, n.latitude).putExtra(EK_BOYLAM, n.longitude))
        finish()
        return true
    }

    /** Girdi: isaretin basligi (icerik adi); cikti: secilen konum ya da vazgecildiyse null. */
    class Sozlesme : ActivityResultContract<String, Konum?>() {
        override fun createIntent(context: Context, input: String) =
            Intent(context, KonumSecActivity::class.java).putExtra(EK_AD, input)

        override fun parseResult(resultCode: Int, intent: Intent?): Konum? =
            if (resultCode != Activity.RESULT_OK || intent == null) null
            else Konum(intent.getDoubleExtra(EK_ENLEM, 0.0), intent.getDoubleExtra(EK_BOYLAM, 0.0))
    }

    private companion object {
        val ORDU = LatLng(40.9862, 37.8797)
        const val KAYDET = 1
        const val SECILEN = "secilen"
        const val EK_AD = "ad"
        const val EK_ENLEM = "enlem"
        const val EK_BOYLAM = "boylam"
    }
}
