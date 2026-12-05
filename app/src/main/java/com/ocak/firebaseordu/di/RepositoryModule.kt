package com.ocak.firebaseordu.di

import com.ocak.firebaseordu.data.repository.BildirimRepository
import com.ocak.firebaseordu.data.repository.DegerlendirmeRepository
import com.ocak.firebaseordu.data.repository.FirebaseBildirimRepository
import com.ocak.firebaseordu.data.repository.FirebaseDegerlendirmeRepository
import com.ocak.firebaseordu.data.repository.FirebaseHikayeRepository
import com.ocak.firebaseordu.data.repository.FirebaseKatalogRepository
import com.ocak.firebaseordu.data.repository.FirebaseOrdusporRepository
import com.ocak.firebaseordu.data.repository.FirebaseOturumRepository
import com.ocak.firebaseordu.data.repository.FirebaseSosyalRepository
import com.ocak.firebaseordu.data.repository.FirebaseYarismaRepository
import com.ocak.firebaseordu.data.repository.FirebaseZiyaretciYorumRepository
import com.ocak.firebaseordu.data.repository.HavaRepository
import com.ocak.firebaseordu.data.repository.HikayeRepository
import com.ocak.firebaseordu.data.repository.KatalogRepository
import com.ocak.firebaseordu.data.repository.OpenWeatherHavaRepository
import com.ocak.firebaseordu.data.repository.OrdusporRepository
import com.ocak.firebaseordu.data.repository.OturumRepository
import com.ocak.firebaseordu.data.repository.SosyalRepository
import com.ocak.firebaseordu.data.repository.YarismaRepository
import com.ocak.firebaseordu.data.repository.ZiyaretciYorumRepository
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
    @Binds abstract fun degerlendirme(r: FirebaseDegerlendirmeRepository): DegerlendirmeRepository
    @Binds abstract fun ziyaretciYorum(r: FirebaseZiyaretciYorumRepository): ZiyaretciYorumRepository
    @Binds abstract fun sosyal(r: FirebaseSosyalRepository): SosyalRepository
    @Binds abstract fun bildirim(r: FirebaseBildirimRepository): BildirimRepository
    @Binds abstract fun hikaye(r: FirebaseHikayeRepository): HikayeRepository
    @Binds abstract fun orduspor(r: FirebaseOrdusporRepository): OrdusporRepository
    @Binds abstract fun hava(r: OpenWeatherHavaRepository): HavaRepository
    @Binds abstract fun yarisma(r: FirebaseYarismaRepository): YarismaRepository
}
