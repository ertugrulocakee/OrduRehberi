package com.ocak.firebaseordu.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.ocak.firebaseordu.data.firebase.anlik
import com.ocak.firebaseordu.domain.model.Sinav
import com.ocak.firebaseordu.domain.model.Soru
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** "Ne Kadar Ordulusun?" sinavi: Test/{belge} icinde 10 soru, siklar ve dogru cevaplar. */
interface YarismaRepository {
    fun sinav(): Flow<Sinav>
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

    companion object {
        private const val BELGE = "QnMBGnHiEiRpmFErYsho"
        private val SIRA = listOf("Bir", "Iki", "Uc", "Dort", "Bes", "Alti", "Yedi", "Sekiz", "Dokuz", "On")
    }
}
