package com.ocak.ordu.feature.rehber.seyahat

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.viewModels
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.ocak.ordu.core.domain.model.Konum
import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.ortakOlay
import com.ocak.ordu.core.ui.topla
import com.ocak.ordu.feature.rehber.R
import com.ocak.ordu.feature.rehber.databinding.ActivityRotaHaritasiBinding
import dagger.hilt.android.AndroidEntryPoint

/** Kullanicinin konumundan secilen yere rota: iki isaret ve aralarindaki yol. Veri [RotaViewModel]'den. */
@AndroidEntryPoint
class RotaHaritasiActivity : TemelActivity() {

    private val vm: RotaViewModel by viewModels()
    private var harita: GoogleMap? = null
    private var cizgi: Polyline? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(ActivityRotaHaritasiBinding.inflate(layoutInflater).root)
        (supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment).getMapAsync { h ->
            harita = h
            isaretleriKoy(h, vm.durum.value)
            yoluCiz(vm.durum.value.yol)
        }
        topla(vm.durum) { d -> title = d.varisAdi.ifBlank { metin(MR.string.rota) }; yoluCiz(d.yol) }
        topla(vm.olaylar) { ortakOlay(it) }
    }

    private fun isaretleriKoy(h: GoogleMap, d: RotaDurumu) {
        val baslangic = d.baslangic?.latLng ?: return
        h.addMarker(MarkerOptions().position(baslangic).title(metin(MR.string.konumunuz))
            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)))
        d.varis?.latLng?.let {
            h.addMarker(MarkerOptions().position(it).title(d.varisAdi)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)))
        }
        h.moveCamera(CameraUpdateFactory.newLatLngZoom(baslangic, 10f))
    }

    private fun yoluCiz(yol: List<Konum>) {
        val h = harita ?: return
        if (yol.isEmpty() || cizgi != null) return
        val noktalar = yol.map { it.latLng }
        cizgi = h.addPolyline(PolylineOptions().addAll(noktalar).width(10f).color(Color.BLUE).geodesic(true))
        val sinirlar = LatLngBounds.builder().apply { noktalar.forEach(::include) }.build()
        h.animateCamera(CameraUpdateFactory.newLatLngBounds(sinirlar, 120))
    }

    private val Konum.latLng get() = LatLng(enlem, boylam)

    companion object {
        fun intent(context: Context, varisAdi: String, varis: Konum, baslangic: Konum): Intent =
            Intent(context, RotaHaritasiActivity::class.java)
                .putExtra(RotaViewModel.EK_VARIS_ADI, varisAdi)
                .putExtra(RotaViewModel.EK_VARIS_ENLEM, varis.enlem.toString())
                .putExtra(RotaViewModel.EK_VARIS_BOYLAM, varis.boylam.toString())
                .putExtra(RotaViewModel.EK_BASLANGIC_ENLEM, baslangic.enlem.toString())
                .putExtra(RotaViewModel.EK_BASLANGIC_BOYLAM, baslangic.boylam.toString())
    }
}
