package com.ocak.adminapp.domain.model

/** Giris yapan hesap. */
data class Kullanici(
    val uid: String,
    val ad: String,
    val resim: String,
    val eposta: String,
    val epostaDogrulandi: Boolean,
)
