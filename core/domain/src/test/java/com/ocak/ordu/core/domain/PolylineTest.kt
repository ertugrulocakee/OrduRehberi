package com.ocak.ordu.core.domain

import com.ocak.ordu.core.domain.model.Konum
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PolylineTest {

    @Test
    fun googleOrnegiCozulur() {
        // Google'in belgelerindeki ornek: (38.5,-120.2), (40.7,-120.95), (43.252,-126.453)
        val n = Polyline.coz("_p~iF~ps|U_ulLnnqC_mqNvxq`@")
        assertEquals(listOf(Konum(38.5, -120.2), Konum(40.7, -120.95), Konum(43.252, -126.453)), n)
    }

    @Test
    fun bosMetinBosListe() = assertTrue(Polyline.coz("").isEmpty())
}
