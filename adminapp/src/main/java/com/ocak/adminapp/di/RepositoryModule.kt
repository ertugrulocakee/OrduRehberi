package com.ocak.adminapp.di

import com.ocak.adminapp.data.repository.DenetimRepository
import com.ocak.adminapp.data.repository.DeneyimRepository
import com.ocak.adminapp.data.repository.FirebaseDenetimRepository
import com.ocak.adminapp.data.repository.FirebaseDeneyimRepository
import com.ocak.adminapp.data.repository.FirebaseKatalogRepository
import com.ocak.adminapp.data.repository.FirebaseOrdusporYonetimRepository
import com.ocak.adminapp.data.repository.FirebaseOturumRepository
import com.ocak.adminapp.data.repository.FirebaseYarismaRepository
import com.ocak.adminapp.data.repository.FirebaseZiyaretciYorumRepository
import com.ocak.adminapp.data.repository.HavaRepository
import com.ocak.adminapp.data.repository.KatalogRepository
import com.ocak.adminapp.data.repository.OpenWeatherHavaRepository
import com.ocak.adminapp.data.repository.OrdusporYonetimRepository
import com.ocak.adminapp.data.repository.OrnekVeriRepository
import com.ocak.adminapp.data.repository.OturumRepository
import com.ocak.adminapp.data.repository.VarlikOrnekVeriRepository
import com.ocak.adminapp.data.repository.YarismaRepository
import com.ocak.adminapp.data.repository.ZiyaretciYorumRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Arayuz -> Firebase uygulamasi eslemeleri. Testlerde sahte uygulamalar verilebilir. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun oturum(r: FirebaseOturumRepository): OturumRepository
    @Binds abstract fun katalog(r: FirebaseKatalogRepository): KatalogRepository
    @Binds abstract fun ziyaretciYorum(r: FirebaseZiyaretciYorumRepository): ZiyaretciYorumRepository
    @Binds abstract fun deneyim(r: FirebaseDeneyimRepository): DeneyimRepository
    @Binds abstract fun denetim(r: FirebaseDenetimRepository): DenetimRepository
    @Binds abstract fun orduspor(r: FirebaseOrdusporYonetimRepository): OrdusporYonetimRepository
    @Binds abstract fun hava(r: OpenWeatherHavaRepository): HavaRepository
    @Binds abstract fun yarisma(r: FirebaseYarismaRepository): YarismaRepository
    @Binds abstract fun ornekVeri(r: VarlikOrnekVeriRepository): OrnekVeriRepository
}
