package com.ocak.ordu.core.data.medya

import com.ocak.ordu.core.data.R
import com.ocak.ordu.core.data.metin.metin

import com.ocak.ordu.core.data.di.IoDispatcher

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/** Secilen fotograflari kucultup Firebase Storage'a yukler. */
@Singleton
class GorselDeposu @Inject constructor(
    @ApplicationContext private val context: Context,
    private val storage: FirebaseStorage,
    @IoDispatcher private val io: CoroutineDispatcher,
) {
    /** Fotografi en uzun kenari [enFazla] px olacak sekilde kucultup [yol]'a yukler, indirme adresini dondurur. */
    suspend fun yukle(uri: Uri, yol: String, enFazla: Int = 1280): String {
        val bayt = withContext(io) { kucult(context, uri, enFazla) }
        val ref = storage.reference.child(yol)
        ref.putBytes(bayt, StorageMetadata.Builder().setContentType("image/jpeg").build()).await()
        return ref.downloadUrl.await().toString()
    }

    /** Ses gibi kucultulmeyen dosyalari oldugu gibi yukler. */
    suspend fun dosyaYukle(uri: Uri, yol: String): String {
        val ref = storage.reference.child(yol)
        ref.putFile(uri).await()
        return ref.downloadUrl.await().toString()
    }

    companion object {
        /** Kullanicinin yukledigi gorsellerin klasoru; storage.rules yalnizca sahibine yazma izni verir. */
        fun kullaniciYolu(uid: String, dosya: String) = "images/kullanicilar/$uid/$dosya"

        fun kucult(context: Context, uri: Uri, enFazla: Int = 1280): ByteArray {
            val sinir = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, sinir) }
            var oran = 1
            while (maxOf(sinir.outWidth, sinir.outHeight) / (oran * 2) >= enFazla) oran *= 2
            val bmp = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = oran })
            } ?: throw IllegalArgumentException(metin(R.string.veri_fotograf_acilamadi))
            val olcek = enFazla.toFloat() / maxOf(bmp.width, bmp.height)
            val son = if (olcek < 1f) Bitmap.createScaledBitmap(bmp, (bmp.width * olcek).toInt(), (bmp.height * olcek).toInt(), true) else bmp
            return ByteArrayOutputStream().use { son.compress(Bitmap.CompressFormat.JPEG, 80, it); it.toByteArray() }
        }
    }
}
