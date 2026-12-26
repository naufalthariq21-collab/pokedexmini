package com.example.pokedexmini

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedexmini.model.Pokemon
import com.example.pokedexmini.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UiState(
    val items: List<PokemonCard> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val filtering: Boolean = false
)

class MainViewModel : ViewModel() {
    private val api = RetrofitClient.api

    private val _state = MutableStateFlow(UiState())
    val state = _state.asStateFlow()

    var query = ""
        private set
    var selectedType: String? = null
        private set

    private val paged = mutableListOf<Pokemon>()      // untuk infinite scroll
    private var all: List<Pokemon>? = null            // untuk pencarian
    private val primaryType = mutableMapOf<String, String>()     // nama -> tipe pertama
    private val typeMembers = mutableMapOf<String, Set<String>>() // tipe -> daftar nama

    private var hasMore = true
    private var error: String? = null
    private var pageJob: Job? = null
    private var allJob: Job? = null
    private var typeJob: Job? = null

    private val filtering get() = query.isNotBlank() || selectedType != null

    init {
        loadTypes()
        loadNextPage()
    }

    fun loadNextPage() {
        if (pageJob?.isActive == true || !hasMore || filtering || error != null) return
        pageJob = viewModelScope.launch {
            request("Gagal memuat data. Periksa internet kamu.") {
                val response = api.getPokemonList(limit = PAGE_SIZE, offset = paged.size)
                paged.addAll(response.results)
                hasMore = response.next != null
            }
        }
        publish()
        pageJob?.invokeOnCompletion { publish() }
    }

    fun search(text: String) {
        query = text.trim()
        if (filtering) loadAll()
        publish()
    }

    fun selectType(type: String?) {
        selectedType = type
        if (filtering) loadAll()
        publish()
    }

    fun retry() {
        error = null
        loadTypes()
        if (filtering) loadAll() else loadNextPage()
        publish()
    }

    private fun loadAll() {
        if (all != null || allJob?.isActive == true) return
        allJob = viewModelScope.launch {
            request("Gagal memuat data pencarian.") {
                all = api.getPokemonList(limit = 100000, offset = 0).results
            }
        }
        allJob?.invokeOnCompletion { publish() }
    }

    private fun loadTypes() {
        if (typeJob?.isActive == true) return
        typeJob = viewModelScope.launch {
            TypeColor.types.filter { it !in typeMembers }.forEach { type ->
                launch {
                    request("Gagal memuat tipe Pokémon.") {
                        val members = api.getType(type).pokemon
                        val slot1Members = members.filter { it.slot == 1 }
                        typeMembers[type] = slot1Members.map { it.pokemon.name }.toSet()
                        slot1Members.forEach { primaryType[it.pokemon.name] = type }
                        publish()
                    }
                }
            }
        }
    }

    private suspend fun request(message: String, block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = message
            publish()
        }
    }

    private fun publish() {
        val type = selectedType
        val source: List<Pokemon> = if (filtering) {
            val members = type?.let { typeMembers[it].orEmpty() }
            all.orEmpty().filter {
                it.name.contains(query, ignoreCase = true) &&
                    (members == null || it.name in members)
            }
        } else {
            paged
        }
        val waiting = if (filtering) {
            all == null || (type != null && type !in typeMembers)
        } else {
            pageJob?.isActive == true
        }
        _state.value = UiState(
            items = source.map { PokemonCard(it, primaryType[it.name]) },
            loading = waiting && error == null,
            error = error,
            filtering = filtering
        )
    }

    private companion object {
        const val PAGE_SIZE = 40
    }
}
