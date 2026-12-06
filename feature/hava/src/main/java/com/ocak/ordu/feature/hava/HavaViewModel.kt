package com.ocak.ordu.feature.hava

import com.ocak.ordu.core.ui.metin
import com.ocak.ordu.core.ui.R as MR

import com.ocak.ordu.core.data.repository.HavaRepository
import com.ocak.ordu.core.data.repository.HavaServisiYapilandirilmadi
import com.ocak.ordu.core.domain.model.HavaDurumu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONException
import javax.inject.Inject

sealed interface HavaDurumuEkrani {
    data object Yukleniyor : HavaDurumuEkrani
    data class Hazir(val hava: HavaDurumu) : HavaDurumuEkrani
    data class Hata(val mesaj: String) : HavaDurumuEkrani
}

@HiltViewModel
class HavaViewModel @Inject constructor(private val repo: HavaRepository) : ViewModel() {

    private val _durum = MutableStateFlow<HavaDurumuEkrani>(HavaDurumuEkrani.Yukleniyor)
    val durum: StateFlow<HavaDurumuEkrani> = _durum.asStateFlow()

    init { yukle() }

    fun yukle() {
        _durum.value = HavaDurumuEkrani.Yukleniyor
        viewModelScope.launch {
            _durum.value = try {
                HavaDurumuEkrani.Hazir(repo.orduHavasi())
            } catch (e: HavaServisiYapilandirilmadi) {
                HavaDurumuEkrani.Hata(e.message.orEmpty())
            } catch (e: JSONException) {
                HavaDurumuEkrani.Hata(metin(MR.string.hava_bilgisi_okunamadi_ntekrar))
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                HavaDurumuEkrani.Hata(metin(MR.string.hava_bilgisi_alinamadi_ninternet))
            }
        }
    }
}
