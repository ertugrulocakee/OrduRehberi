package com.ocak.firebaseordu.domain.model

/** Anlik hava durumu; sicakliklar °C, ruzgar km/sa, zamanlar epoch ms. */
data class HavaDurumu(
    val yer: String,
    val aciklama: String,
    val sicaklik: Int,
    val hissedilen: Int?,
    val enDusuk: Int,
    val enYuksek: Int,
    val gunDogumuMs: Long,
    val gunBatimiMs: Long,
    val ruzgarKmSa: Int,
    val basincHpa: Int,
    val nemYuzde: Int,
    val guncellemeMs: Long,
)
