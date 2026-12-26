package com.example.pokedexmini.network

import com.example.pokedexmini.model.PokemonDetail
import com.example.pokedexmini.model.PokemonResponse
import com.example.pokedexmini.model.TypeResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface ApiService {
    @GET("pokemon/")
    suspend fun getPokemonList(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): PokemonResponse

    @GET("type/{name}")
    suspend fun getType(@Path("name") name: String): TypeResponse

    @GET
    suspend fun getDetail(@Url url: String): PokemonDetail
}
