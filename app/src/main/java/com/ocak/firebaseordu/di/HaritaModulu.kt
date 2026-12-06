package com.ocak.firebaseordu.di

import android.content.Context
import com.ocak.firebaseordu.R
import com.ocak.ordu.core.data.di.HaritaAnahtari
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

/** Harita ve rota servisleri icin anahtar: debug/release kaynaklarindaki google_maps_key. */
@Module
@InstallIn(SingletonComponent::class)
object HaritaModulu {
    @Provides @HaritaAnahtari
    fun anahtar(@ApplicationContext context: Context): String = context.getString(R.string.google_maps_key)
}
