package com.example.pokedexmini

import android.graphics.Color

object TypeColor {
    private val colors = linkedMapOf(
        "grass" to "#2E7D5B", "fire" to "#C0432F", "water" to "#2F6DB5",
        "electric" to "#F2C037", "normal" to "#6E6E5E", "bug" to "#5F7319",
        "poison" to "#7B4397", "ground" to "#8D6230", "fairy" to "#A93F72",
        "fighting" to "#993326", "psychic" to "#B23562", "rock" to "#75653A",
        "ghost" to "#554A8A", "ice" to "#A8DDE0", "dragon" to "#4B3FB0",
        "dark" to "#4A3F38", "steel" to "#566B77", "flying" to "#53659F"
    )

    val types: List<String> = colors.keys.toList()

    // Abu-abu dipakai selama tipe belum selesai dimuat
    fun background(type: String?): Int = Color.parseColor(colors[type] ?: "#6B6B6B")

    fun text(type: String?): Int =
        if (type == "electric" || type == "ice") Color.parseColor("#1F1F1F") else Color.WHITE
}

fun String.titleCase(): String = replaceFirstChar { it.uppercase() }
