package com.ocak.firebaseordu.di

import android.content.Context
import android.content.Intent
import androidx.fragment.app.Fragment
import com.ocak.firebaseordu.ui.anasayfa.AnaSayfaActivity
import com.ocak.firebaseordu.ui.degerlendirme.YorumBolumuFragment
import com.ocak.firebaseordu.ui.katalog.KatalogListesiActivity
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.Yonlendirici
import com.ocak.ordu.feature.hesap.UygulamaGirisActivity
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

/** Ortak ekranlarin ziyaretci uygulamasindaki gecisleri. */
class UygulamaYonlendirici @Inject constructor() : Yonlendirici {
    override fun anaSayfa(context: Context) = Intent(context, AnaSayfaActivity::class.java)
    override fun giris(context: Context) = Intent(context, UygulamaGirisActivity::class.java)
    override fun katalogListesi(context: Context, tur: KatalogTuru) =
        Intent(context, KatalogListesiActivity::class.java).putExtra(KatalogListesiActivity.EK_TUR, tur.name)
    override fun yorumBolumu(tur: KatalogTuru, id: String, ad: String): Fragment = YorumBolumuFragment.yeni(tur, id, ad)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class YonlendirmeModulu {
    @Binds abstract fun yonlendirici(y: UygulamaYonlendirici): Yonlendirici
}
