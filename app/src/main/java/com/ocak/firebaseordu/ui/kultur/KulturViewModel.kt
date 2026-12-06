package com.ocak.firebaseordu.ui.kultur

import com.ocak.firebaseordu.data.repository.DegerlendirmeRepository
import com.ocak.firebaseordu.domain.Degerlendirmeler
import com.ocak.firebaseordu.domain.SevilenIcerik

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** "Toplulugun Favorileri" vitrini: en yuksek puanli icerikler. */
@HiltViewModel
class KulturViewModel @Inject constructor(private val degerlendirmeler: DegerlendirmeRepository) : ViewModel() {

    private val _favoriler = MutableStateFlow<List<SevilenIcerik>>(emptyList())
    val favoriler: StateFlow<List<SevilenIcerik>> = _favoriler.asStateFlow()

    fun yenile() {
        viewModelScope.launch {
            runCatching { Degerlendirmeler.enSevilenler(degerlendirmeler.tumu()) }.onSuccess { _favoriler.value = it }
        }
    }
}
