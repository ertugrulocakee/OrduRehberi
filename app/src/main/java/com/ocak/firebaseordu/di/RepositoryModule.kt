package com.ocak.firebaseordu.di

import com.ocak.firebaseordu.data.repository.BildirimRepository
import com.ocak.firebaseordu.data.repository.DegerlendirmeRepository
import com.ocak.firebaseordu.data.repository.FirebaseBildirimRepository
import com.ocak.firebaseordu.data.repository.FirebaseDegerlendirmeRepository
import com.ocak.firebaseordu.data.repository.FirebaseHikayeRepository
import com.ocak.firebaseordu.data.repository.FirebaseOrdusporRepository
import com.ocak.firebaseordu.data.repository.FirebaseSosyalRepository
import com.ocak.firebaseordu.data.repository.HikayeRepository
import com.ocak.firebaseordu.data.repository.OrdusporRepository
import com.ocak.firebaseordu.data.repository.SosyalRepository

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Bu uygulamaya ozel arayuz -> Firebase uygulamasi eslemeleri (ortak olanlar core:data'da). Testlerde sahte uygulamalar verilebilir. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun degerlendirme(r: FirebaseDegerlendirmeRepository): DegerlendirmeRepository
    @Binds abstract fun sosyal(r: FirebaseSosyalRepository): SosyalRepository
    @Binds abstract fun bildirim(r: FirebaseBildirimRepository): BildirimRepository
    @Binds abstract fun hikaye(r: FirebaseHikayeRepository): HikayeRepository
    @Binds abstract fun orduspor(r: FirebaseOrdusporRepository): OrdusporRepository
}
