package com.example.pokedexmini

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.pokedexmini.databinding.ItemPokemonBinding
import com.example.pokedexmini.model.Pokemon

data class PokemonCard(val pokemon: Pokemon, val type: String?)

class PokemonAdapter(
    private val onClick: (PokemonCard) -> Unit
) : ListAdapter<PokemonCard, PokemonAdapter.ViewHolder>(Diff) {

    class ViewHolder(val binding: ItemPokemonBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemPokemonBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        val textColor = TypeColor.text(item.type)
        with(holder.binding) {
            card.setCardBackgroundColor(TypeColor.background(item.type))
            nameText.text = "Name: ${item.pokemon.name.titleCase()}"
            urlText.text = "Detail URL: ${item.pokemon.url}"
            typeText.text = item.type?.titleCase() ?: ""
            listOf(nameText, urlText, typeText).forEach { it.setTextColor(textColor) }
            pokemonImage.load(item.pokemon.imageUrl)
            card.setOnClickListener { onClick(item) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<PokemonCard>() {
        override fun areItemsTheSame(old: PokemonCard, new: PokemonCard) =
            old.pokemon.url == new.pokemon.url

        override fun areContentsTheSame(old: PokemonCard, new: PokemonCard) = old == new
    }
}
