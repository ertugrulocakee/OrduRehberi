package com.ocak.adminapp.data.repository

import com.ocak.adminapp.ornek.OrnekVeri

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Tanitim / deneme icin ornek icerigin yuklenmesi ve kaldirilmasi. Donen metin sonucu ozetler. */
interface OrnekVeriRepository {
    suspend fun yukle(ilerleme: (String) -> Unit): String
    suspend fun kaldir(ilerleme: (String) -> Unit): String
}

@Singleton
class VarlikOrnekVeriRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : OrnekVeriRepository {
    override suspend fun yukle(ilerleme: (String) -> Unit) = OrnekVeri(context, ilerleme).yukle()
    override suspend fun kaldir(ilerleme: (String) -> Unit) = OrnekVeri(context, ilerleme).kaldir()
}
