package com.ocak.firebaseordu.ui.profil

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.R
import com.ocak.ordu.core.ui.TemelActivity

import dagger.hilt.android.AndroidEntryPoint
import android.os.Bundle
import android.widget.FrameLayout

/** Baska bir gezginin profilini tam ekran gosterir. */
@AndroidEntryPoint
class ProfilActivity : TemelActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val kap = FrameLayout(this).apply { id = R.id.profilKap }
        setContentView(kap)
        supportActionBar?.title = metin(MR.string.gezgin_profili)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(kap.id, ProfilFragment.yeni(intent.getStringExtra(UID).orEmpty()))
                .commit()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish(); return true
    }

    companion object {
        const val UID = "uid"
    }
}
