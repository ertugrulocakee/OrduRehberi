package com.ocak.ordu.core.data.repository

import com.ocak.ordu.core.data.firebase.anlik
import com.ocak.ordu.core.domain.model.Sinav
import com.ocak.ordu.core.domain.model.Soru

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** "Ne Kadar Ordulusun?" sinavi: Test/{belge} icinde 10 soru, siklar ve dogru cevaplar. */
interface YarismaRepository {
    fun sinav(): Flow<Sinav>

    /** Sinavin 10 sorusunu, sikkini ve dogru cevabini yazar. */
    suspend fun kaydet(sinav: Sinav)
}

@Singleton
class FirebaseYarismaRepository @Inject constructor(private val db: FirebaseFirestore) : YarismaRepository {

    override fun sinav(): Flow<Sinav> = db.collection("Test").document(BELGE).anlik().map { d ->
        Sinav(SIRA.map { n ->
            Soru(
                metin = d.getString("soru$n").orEmpty(),
                siklar = listOf("A", "B", "C", "D").map { s -> d.getString("soru$n$s").orEmpty() },
                dogruCevap = d.getString("cevap$n").orEmpty().trim().uppercase(),
            )
        })
    }

    override suspend fun kaydet(sinav: Sinav) {
        require(sinav.sorular.size == SIRA.size) { "Sınavda ${SIRA.size} soru olmalı" }
        val veri = buildMap<String, Any> {
            sinav.sorular.zip(SIRA).forEach { (soru, n) ->
                put("soru$n", soru.metin)
                put("cevap$n", soru.dogruCevap)
                listOf("A", "B", "C", "D").zip(soru.siklar).forEach { (s, metin) -> put("soru$n$s", metin) }
            }
        }
        db.collection("Test").document(BELGE).set(veri, SetOptions.merge()).await()
    }

    companion object {
        private const val BELGE = "QnMBGnHiEiRpmFErYsho"
        private val SIRA = listOf("Bir", "Iki", "Uc", "Dort", "Bes", "Alti", "Yedi", "Sekiz", "Dokuz", "On")
    }
}
