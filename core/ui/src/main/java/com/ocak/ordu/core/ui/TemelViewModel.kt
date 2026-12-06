package com.ocak.ordu.core.ui

import com.ocak.ordu.core.ui.R as MR

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Tek seferlik olaylari (kisa mesaj, ekran degistirme...) ekrana bir kez iletir.
 * Durum (UiState) StateFlow ile, olaylar bu kanal ile akar.
 */
abstract class TemelViewModel<O : Any> : ViewModel() {

    private val olayKanali = Channel<O>(Channel.BUFFERED)
    val olaylar: Flow<O> = olayKanali.receiveAsFlow()

    protected fun olay(o: O) { olayKanali.trySend(o) }

    /** Hata mesajini olaya ceviren yardimci; [hataOlayi] verilmezse hata yutulmaz, firlatilir. */
    protected fun calistir(hataOlayi: ((Throwable) -> O)? = null, blok: suspend () -> Unit): Job =
        viewModelScope.launch {
            try { blok() } catch (e: CancellationException) { throw e } catch (e: Throwable) {
                if (hataOlayi == null) throw e else olay(hataOlayi(e))
            }
        }
}

/** Cogu ekranin ihtiyaci: kullaniciya gosterilecek kisa mesaj ya da ekranin kapanmasi. */
sealed interface EkranOlayi {
    data class Mesaj(val metin: String) : EkranOlayi
    data object Kapat : EkranOlayi
}

fun Throwable.kullaniciMesaji(): String = localizedMessage?.takeIf { it.isNotBlank() } ?: metin(MR.string.bir_hata_olustu)
