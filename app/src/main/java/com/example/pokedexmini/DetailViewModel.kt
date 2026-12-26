package com.example.pokedexmini

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedexmini.model.PokemonDetail
import com.example.pokedexmini.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailState(
    val detail: PokemonDetail? = null,
    val failed: Boolean = false
)

class DetailViewModel : ViewModel() {
    private val _state = MutableStateFlow(DetailState())
    val state = _state.asStateFlow()

    fun load(url: String) {
        if (_state.value.detail != null) return
        _state.value = DetailState()
        viewModelScope.launch {
            _state.value = try {
                DetailState(detail = RetrofitClient.api.getDetail(url))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DetailState(failed = true)
            }
        }
    }
}
