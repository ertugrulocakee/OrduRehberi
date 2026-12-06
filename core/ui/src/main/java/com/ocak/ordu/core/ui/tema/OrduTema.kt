package com.ocak.ordu.core.ui.tema

import com.ocak.ordu.core.ui.R

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource

/**
 * Compose ekranlarinin ortak temasi. Renkler View ekranlariyla ayni kaynaklardan
 * (colors_tema.xml) gelir; boylece iki dunya yan yana durdugunda gorunum tutarli kalir.
 */
@Composable
fun OrduTema(icerik: @Composable () -> Unit) {
    val renkler = lightColorScheme(
        primary = colorResource(R.color.tema_birincil),
        onPrimary = Color.White,
        primaryContainer = colorResource(R.color.tema_birincil_kap),
        onPrimaryContainer = colorResource(R.color.tema_birincil),
        surface = colorResource(R.color.tema_yuzey),
        surfaceContainerHigh = colorResource(R.color.tema_yuzey_kap_yuksek),
        outlineVariant = colorResource(R.color.tema_cizgi_acik),
    )
    MaterialTheme(colorScheme = renkler, content = icerik)
}
