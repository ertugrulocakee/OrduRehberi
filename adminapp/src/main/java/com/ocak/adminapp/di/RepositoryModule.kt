package com.ocak.adminapp.di

import com.ocak.adminapp.data.repository.DenetimRepository
import com.ocak.adminapp.data.repository.DeneyimRepository
import com.ocak.adminapp.data.repository.FirebaseDenetimRepository
import com.ocak.adminapp.data.repository.FirebaseDeneyimRepository
import com.ocak.adminapp.data.repository.FirebaseOrdusporYonetimRepository
import com.ocak.adminapp.data.repository.OrdusporYonetimRepository
import com.ocak.adminapp.data.repository.OrnekVeriRepository
import com.ocak.adminapp.data.repository.VarlikOrnekVeriRepository

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Bu uygulamaya ozel arayuz -> Firebase uygulamasi eslemeleri (ortak olanlar core:data'da). Testlerde sahte uygulamalar verilebilir. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun deneyim(r: FirebaseDeneyimRepository): DeneyimRepository
    @Binds abstract fun denetim(r: FirebaseDenetimRepository): DenetimRepository
    @Binds abstract fun yetki(r: com.ocak.adminapp.data.repository.FirebaseYoneticiYetkisi): com.ocak.adminapp.data.repository.YoneticiYetkisi
    @Binds abstract fun orduspor(r: FirebaseOrdusporYonetimRepository): OrdusporYonetimRepository
    @Binds abstract fun ornekVeri(r: VarlikOrnekVeriRepository): OrnekVeriRepository
}
