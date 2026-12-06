package com.ocak.adminapp.di

import android.content.Context
import android.content.Intent
import com.ocak.adminapp.ui.deneyim.OrduDeneyimleriActivity
import com.ocak.adminapp.ui.katalog.KatalogListesiActivity
import com.ocak.adminapp.ui.seyahat.UlasimOlusturGuncelleActivity
import com.ocak.adminapp.ui.yarisma.TestOlusturActivity
import com.ocak.ordu.core.domain.model.KatalogTuru
import com.ocak.ordu.core.ui.Yonlendirici
import com.ocak.ordu.feature.hesap.UygulamaGirisActivity
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

/** Ortak ekranlarin yonetici uygulamasindaki gecisleri: duzenleme menuleri burada acilir. */
class YoneticiYonlendirici @Inject constructor() : Yonlendirici {
    override fun anaSayfa(context: Context) = Intent(context, OrduDeneyimleriActivity::class.java)
    override fun giris(context: Context) = Intent(context, UygulamaGirisActivity::class.java)
    override fun katalogListesi(context: Context, tur: KatalogTuru) =
        Intent(context, KatalogListesiActivity::class.java).putExtra(KatalogListesiActivity.EK_TUR, tur.name)
    override fun ulasimDuzenle(context: Context) = Intent(context, UlasimOlusturGuncelleActivity::class.java)
    override fun testOlustur(context: Context) = Intent(context, TestOlusturActivity::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class YonlendirmeModulu {
    @Binds abstract fun yonlendirici(y: YoneticiYonlendirici): Yonlendirici
}
