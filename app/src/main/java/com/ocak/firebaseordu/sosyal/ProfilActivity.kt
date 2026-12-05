package com.ocak.firebaseordu.sosyal

import com.ocak.firebaseordu.util.TemelActivity

import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import com.ocak.firebaseordu.R

/** Baska bir gezginin profilini tam ekran gosterir. */
class ProfilActivity : TemelActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val kap = FrameLayout(this).apply { id = R.id.profilKap }
        setContentView(kap)
        supportActionBar?.title = "Gezgin Profili"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(kap.id, ProfilFragment.yeni(intent.getStringExtra(UID) ?: SosyalDepo.aktifUid.orEmpty()))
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
