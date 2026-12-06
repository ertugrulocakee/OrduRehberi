package com.ocak.firebaseordu.ui.ortak

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.firebaseordu.data.repository.SosyalRepository
import com.ocak.firebaseordu.domain.model.AkisGonderisi
import com.ocak.ordu.core.data.repository.OturumRepository
import com.ocak.ordu.core.ui.EkranOlayi
import com.ocak.ordu.core.ui.TemelViewModel
import com.ocak.ordu.core.ui.kullaniciMesaji


/** Gonderi kartlarinin ortak eylemleri (begeni, silme); akis, kesfet, profil ve gonderi detayi kullanir. */
abstract class SosyalEylemViewModel(
    protected val sosyal: SosyalRepository,
    protected val oturum: OturumRepository,
) : TemelViewModel<EkranOlayi>() {

    val benimUid: String? get() = oturum.aktifUid

    fun begen(g: AkisGonderisi, begen: Boolean) {
        if (benimUid == null) return olay(EkranOlayi.Mesaj(metin(MR.string.begenmek_icin_giris_yapmalisiniz)))
        calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) { sosyal.begen(g.id, begen) }
    }

    open fun gonderiSil(g: AkisGonderisi) = calistir({ EkranOlayi.Mesaj(it.kullaniciMesaji()) }) {
        sosyal.gonderiSil(g.id)
        olay(EkranOlayi.Mesaj(metin(MR.string.deneyim_silindi)))
        gonderiSilindi(g)
    }

    protected open fun gonderiSilindi(g: AkisGonderisi) {}
}
