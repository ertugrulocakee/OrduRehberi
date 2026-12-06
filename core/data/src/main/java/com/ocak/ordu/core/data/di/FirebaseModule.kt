package com.ocak.ordu.core.data.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Qualifier
import javax.inject.Singleton

/** Uygulama boyunca yasayan kapsam (ViewModel'den bagimsiz, ornegin oturum durumu icin). */
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class UygulamaKapsami

/** Disk / ag / gorsel isleme gibi engelleyici isler icin. */
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class IoDispatcher


@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {
    @Provides @Singleton fun auth(): FirebaseAuth = FirebaseAuth.getInstance()
    @Provides @Singleton fun firestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
    @Provides @Singleton fun storage(): FirebaseStorage = FirebaseStorage.getInstance()
    /** Cloud Functions functions/index.js'te europe-west1 bolgesinde calisir. */
    @Provides @Singleton fun functions(): FirebaseFunctions = FirebaseFunctions.getInstance("europe-west1")

    @Provides @IoDispatcher fun io(): CoroutineDispatcher = Dispatchers.IO

    @Provides @Singleton @UygulamaKapsami
    fun kapsam(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
}
