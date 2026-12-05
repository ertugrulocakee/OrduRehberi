package com.ocak.firebaseordu.ui.ortak

import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.style.ClickableSpan
import android.view.View
import com.ocak.firebaseordu.domain.Etiketler
import com.ocak.firebaseordu.domain.MetinArama

/** Gonderi metnindeki #etiketleri tiklanabilir yapar; tiklaninca [tikla] etiketle (# olmadan) cagrilir. */
object EtiketMetni {
    fun tiklanabilir(metin: String, renk: Int, tikla: (String) -> Unit): CharSequence {
        val eslesmeler = Etiketler.desen.findAll(metin).toList()
        if (eslesmeler.isEmpty()) return metin
        val s = SpannableString(metin)
        eslesmeler.forEach { m ->
            val etiket = m.groupValues[1].lowercase(MetinArama.turkce)
            s.setSpan(object : ClickableSpan() {
                override fun onClick(widget: View) = tikla(etiket)
                override fun updateDrawState(ds: TextPaint) {
                    ds.color = renk
                    ds.isUnderlineText = false
                    ds.isFakeBoldText = true
                }
            }, m.range.first, m.range.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return s
    }
}
