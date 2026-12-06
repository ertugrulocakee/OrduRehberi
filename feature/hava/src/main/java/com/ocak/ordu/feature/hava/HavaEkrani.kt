package com.ocak.ordu.feature.hava

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.domain.model.HavaDurumu
import com.ocak.ordu.core.ui.tema.OrduTema

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import com.ocak.ordu.core.ui.R as CekirdekR

private val arkaPlan = Brush.verticalGradient(listOf(Color(0xFF7A1FB0), Color(0xFF3A0058)))
private val kutuZemini = Color(0x1FFFFFFF)
private val kutuCizgisi = Color(0x33FFFFFF)
private val turkce = Locale("tr", "TR")
private val istanbulSaati: TimeZone = TimeZone.getTimeZone("Europe/Istanbul")

/** Durumu ViewModel'den toplayan giris noktasi. */
@Composable
fun HavaEkrani(vm: HavaViewModel) {
    val durum by vm.durum.collectAsStateWithLifecycle()
    HavaEkrani(durum, tekrarDene = vm::yukle)
}

/** Durumsuz ekran: onizleme ve testler dogrudan bunu kullanir. */
@Composable
fun HavaEkrani(durum: HavaDurumuEkrani, tekrarDene: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(arkaPlan).padding(25.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (durum) {
            HavaDurumuEkrani.Yukleniyor -> CircularProgressIndicator(color = Color.White, modifier = Modifier.testTag("yukleniyor"))
            is HavaDurumuEkrani.Hata -> Text(
                durum.mesaj,
                color = Color.White, fontSize = 16.sp, textAlign = TextAlign.Center,
                modifier = Modifier.clickable(onClick = tekrarDene).padding(16.dp),
            )
            is HavaDurumuEkrani.Hazir -> HavaAyrintisi(durum.hava)
        }
    }
}

@Composable
private fun HavaAyrintisi(h: HavaDurumu) {
    val tarih = SimpleDateFormat("d MMMM yyyy, HH:mm", turkce).apply { timeZone = istanbulSaati }
    val saat = SimpleDateFormat("HH:mm", turkce).apply { timeZone = istanbulSaati }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(h.yer, color = Color.White, fontSize = 24.sp)
            Text(metin(MR.string.son_guncelleme, tarih.format(Date(h.guncellemeMs))), color = Color.White, fontSize = 14.sp)
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(h.hissedilen?.let { metin(MR.string.hissedilen_c, h.aciklama, it) } ?: h.aciklama, color = Color.White, fontSize = 18.sp)
            Text(
                "${h.sicaklik}°C", color = Color.White, fontSize = 90.sp,
                fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Thin,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(50.dp)) {
                Text(metin(MR.string.en_dusuk_c, h.enDusuk), color = Color.White)
                Text(metin(MR.string.en_yuksek_c, h.enYuksek), color = Color.White)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Kutu(CekirdekR.drawable.sunrise, metin(MR.string.gun_dogumu), saat.format(Date(h.gunDogumuMs)))
                Kutu(CekirdekR.drawable.sunset, metin(MR.string.gun_batimi), saat.format(Date(h.gunBatimiMs)))
                Kutu(CekirdekR.drawable.wind, metin(MR.string.ruzgar), metin(MR.string.km_sa, h.ruzgarKmSa))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Kutu(CekirdekR.drawable.pressure, metin(MR.string.basinc), "${h.basincHpa} hPa")
                Kutu(CekirdekR.drawable.humidity, metin(MR.string.nem), "%${h.nemYuzde}")
                Kutu(CekirdekR.drawable.info, "Ordu", "Rehberi")
            }
        }
    }
}

@Composable
private fun RowScope.Kutu(@DrawableRes ikon: Int, etiket: String, deger: String) {
    val sekil = RoundedCornerShape(20.dp)
    Column(
        Modifier.weight(1f).background(kutuZemini, sekil).border(1.dp, kutuCizgisi, sekil).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(painterResource(ikon), contentDescription = null, tint = Color.White, modifier = Modifier.size(25.dp))
        Spacer(Modifier.height(5.dp))
        Text(etiket, color = Color.White, fontSize = 12.sp)
        Text(deger, color = Color.White, fontSize = 14.sp)
    }
}

@Preview(showBackground = true, heightDp = 720)
@Composable
private fun HavaEkraniOnizleme() = OrduTema {
    HavaEkrani(
        HavaDurumuEkrani.Hazir(HavaDurumu("Ordu, TR", "parçalı bulutlu", 21, 20, 15, 24, 0L, 0L, 12, 1013, 60, 0L)),
        tekrarDene = {},
    )
}
