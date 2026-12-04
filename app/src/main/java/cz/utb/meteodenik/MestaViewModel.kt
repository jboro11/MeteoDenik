package cz.utb.meteodenik

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val rozepsane: String = "",
    val duplicita: Boolean = false,
    val pridava: Boolean = false,
    val nacita: Boolean = false,
    val chyba: DuvodSelhani? = null
)

private data class AkceStav(
    val rozepsane: String = "",
    val duplicita: Boolean = false,
    val pridava: Boolean = false,
    val nacita: Boolean = false,
    val chyba: DuvodSelhani? = null
)

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val saved: SavedStateHandle,
    private val repository: MestaRepository
) : ViewModel() {
    private val akce = MutableStateFlow(AkceStav(rozepsane = saved["vstup"] ?: ""))

    val stav: StateFlow<MestaUiState> = combine(repository.sleduj(), akce) { mesta, akce ->
        MestaUiState(
            mesta = mesta,
            rozepsane = akce.rozepsane,
            duplicita = akce.duplicita,
            pridava = akce.pridava,
            nacita = akce.nacita,
            chyba = akce.chyba
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MestaUiState(rozepsane = saved["vstup"] ?: "")
    )

    init {
        obnovit()
    }

    fun zmenaVstupu(text: String) {
        saved["vstup"] = text
        akce.update { it.copy(rozepsane = text, duplicita = false) }
    }

    fun pridat() {
        val aktualni = stav.value
        val nazev = aktualni.rozepsane.trim()
        if (nazev.isEmpty() || aktualni.pridava) return
        if (aktualni.mesta.any { it.nazev.equals(nazev, ignoreCase = true) }) {
            akce.update { it.copy(duplicita = true) }
            return
        }
        akce.update { it.copy(pridava = true, chyba = null) }
        viewModelScope.launch {
            try {
                repository.pridat(nazev)
                if (akce.value.rozepsane == aktualni.rozepsane) zmenaVstupu("")
            } catch (chyba: CancellationException) {
                throw chyba
            } finally {
                akce.update { it.copy(pridava = false) }
            }
        }
    }

    fun odebrat(id: Int) {
        viewModelScope.launch { repository.odebrat(id) }
    }

    fun obnovit() {
        if (akce.value.nacita) return
        akce.update { it.copy(nacita = true, chyba = null) }
        viewModelScope.launch {
            try {
                val duvod = repository.obnovit()
                akce.update { it.copy(chyba = duvod) }
            } catch (chyba: CancellationException) {
                throw chyba
            } finally {
                akce.update { it.copy(nacita = false) }
            }
        }
    }
}
