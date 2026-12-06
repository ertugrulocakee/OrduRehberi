package com.ocak.ordu.core.domain.model

/** Oturum acmis kullanicinin hesap bilgileri. */
data class Kullanici(
    val uid: String,
    val ad: String,
    val resim: String,
    val eposta: String,
    val epostaDogrulandi: Boolean,
)
