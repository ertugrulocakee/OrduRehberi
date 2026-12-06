package com.ocak.ordu.feature.hava

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.ui.TemelActivity
import com.ocak.ordu.core.ui.tema.OrduTema

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint

/** Ordu'nun anlik hava durumu; arayuz Compose ile cizilir ([HavaEkrani]). */
@AndroidEntryPoint
class HavaActivity : TemelActivity() {

    private val vm: HavaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.title = metin(MR.string.ordu_hava_durumu)
        setContent { OrduTema { HavaEkrani(vm) } }
    }
}
