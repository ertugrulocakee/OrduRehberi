package com.ocak.ordu.feature.hava

import com.ocak.ordu.core.domain.model.HavaDurumu
import com.ocak.ordu.core.ui.tema.OrduTema

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "tr-w411dp-h891dp-xxhdpi")
class HavaEkraniTest {

    @get:Rule val compose = createComposeRule()

    private val hava = HavaDurumu("Ordu, TR", "açık", 21, 19, 15, 24, 0L, 0L, 12, 1013, 60, 0L)

    @Test
    fun hazirDurumBilgileriGosterir() {
        compose.setContent { OrduTema { HavaEkrani(HavaDurumuEkrani.Hazir(hava), tekrarDene = {}) } }
        compose.onNodeWithText("Ordu, TR").assertIsDisplayed()
        compose.onNodeWithText("21°C").assertIsDisplayed()
        compose.onNodeWithText("açık • Hissedilen 19°C").assertIsDisplayed()
        compose.onNodeWithText("12 km/sa").assertIsDisplayed()
        compose.onNodeWithText("%60").assertIsDisplayed()
    }

    @Test
    fun yuklenirkenGostergeCikar() {
        compose.setContent { OrduTema { HavaEkrani(HavaDurumuEkrani.Yukleniyor, tekrarDene = {}) } }
        compose.onNodeWithTag("yukleniyor").assertIsDisplayed()
    }

    @Test
    fun hataMetnineDokununcaTekrarDener() {
        var deneme = 0
        compose.setContent { OrduTema { HavaEkrani(HavaDurumuEkrani.Hata("Hava alınamadı"), tekrarDene = { deneme++ }) } }
        compose.onNodeWithText("Hava alınamadı").performClick()
        assertEquals(1, deneme)
    }
}
