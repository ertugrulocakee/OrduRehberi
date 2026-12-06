package com.ocak.ordu.core.data.di

import com.ocak.ordu.core.data.konum.FusedKonumSaglayici
import com.ocak.ordu.core.data.konum.KonumSaglayici
import com.ocak.ordu.core.data.repository.FirebaseKatalogRepository
import com.ocak.ordu.core.data.repository.FirebaseOturumRepository
import com.ocak.ordu.core.data.repository.FirebaseYarismaRepository
import com.ocak.ordu.core.data.repository.FirebaseZiyaretciYorumRepository
import com.ocak.ordu.core.data.repository.GoogleRotaRepository
import com.ocak.ordu.core.data.repository.RotaRepository
import com.ocak.ordu.core.data.repository.HavaRepository
import com.ocak.ordu.core.data.repository.KatalogRepository
import com.ocak.ordu.core.data.repository.OpenWeatherHavaRepository
import com.ocak.ordu.core.data.repository.OturumRepository
import com.ocak.ordu.core.data.repository.YarismaRepository
import com.ocak.ordu.core.data.repository.ZiyaretciYorumRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Iki uygulamanin da kullandigi repository'lerin arayuz -> uygulama eslemeleri. */
@Module
@InstallIn(SingletonComponent::class)
abstract class CekirdekVeriModulu {
    @Binds abstract fun oturum(r: FirebaseOturumRepository): OturumRepository
    @Binds abstract fun katalog(r: FirebaseKatalogRepository): KatalogRepository
    @Binds abstract fun ziyaretciYorum(r: FirebaseZiyaretciYorumRepository): ZiyaretciYorumRepository
    @Binds abstract fun hava(r: OpenWeatherHavaRepository): HavaRepository
    @Binds abstract fun yarisma(r: FirebaseYarismaRepository): YarismaRepository
    @Binds abstract fun konum(r: FusedKonumSaglayici): KonumSaglayici
    @Binds abstract fun rota(r: GoogleRotaRepository): RotaRepository
    @Binds abstract fun sunucu(s: com.ocak.ordu.core.data.sunucu.FirebaseSunucu): com.ocak.ordu.core.data.sunucu.Sunucu
}
