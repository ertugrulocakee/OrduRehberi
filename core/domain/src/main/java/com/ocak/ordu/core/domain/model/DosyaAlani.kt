package com.ocak.ordu.core.domain.model

/** Bir icerikle birlikte yuklenen dosya: Firestore alani ve Storage klasoru. */
data class DosyaAlani(val alan: String, val klasor: String, val gorsel: Boolean = true)
