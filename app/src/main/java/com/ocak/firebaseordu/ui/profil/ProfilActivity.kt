package com.ocak.firebaseordu.ui.profil

import com.ocak.firebaseordu.R
import com.ocak.firebaseordu.data.repository.OturumRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.ocak.firebaseordu.ui.ortak.TemelActivity
import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

/** Baska bir gezginin profilini tam ekran gosterir. */
@AndroidEntryPoint
class ProfilActivity : TemelActivity() {

    @Inject lateinit var oturum: OturumRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val kap = FrameLayout(this).apply { id = R.id.profilKap }
        setContentView(kap)
        supportActionBar?.title = "Gezgin Profili"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(kap.id, ProfilFragment.yeni(intent.getStringExtra(UID) ?: oturum.aktifUid.orEmpty()))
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
