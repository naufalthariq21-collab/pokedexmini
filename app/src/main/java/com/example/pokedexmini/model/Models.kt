package com.example.pokedexmini.model

import com.google.gson.annotations.SerializedName

// Respons GET /pokemon/
data class PokemonResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<Pokemon>
)

data class Pokemon(
    val name: String,
    val url: String
) {
    // ".../pokemon/25/" -> 25
    val id: Int get() = url.trimEnd('/').substringAfterLast('/').toInt()

    val imageUrl: String get() = imageUrlOf(id)
}

fun imageUrlOf(id: Int) =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"

// Respons GET /type/{nama}
data class TypeResponse(val pokemon: List<TypeMember>)
data class TypeMember(val slot: Int, val pokemon: Pokemon)

// Respons GET /pokemon/{id}
data class PokemonDetail(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val types: List<TypeSlot>,
    val stats: List<StatSlot>
)

data class TypeSlot(val type: NamedItem)
data class StatSlot(@SerializedName("base_stat") val baseStat: Int, val stat: NamedItem)
data class NamedItem(val name: String)
