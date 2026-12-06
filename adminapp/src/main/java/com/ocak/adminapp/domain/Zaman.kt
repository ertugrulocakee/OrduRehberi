package com.ocak.adminapp.domain

/** "3 sa önce" gibi goreli zaman metinleri. */
object Zaman {
    fun once(simdiMs: Long, ms: Long): String {
        if (ms <= 0) return ""
        val dk = (simdiMs - ms) / 60_000
        return when {
            dk < 1 -> "az önce"
            dk < 60 -> "$dk dk önce"
            dk < 1440 -> "${dk / 60} sa önce"
            else -> "${dk / 1440} gün önce"
        }
    }
}
