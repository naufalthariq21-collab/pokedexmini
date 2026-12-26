package com.example.pokedexmini

import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil.load
import com.example.pokedexmini.databinding.ActivityDetailBinding
import com.example.pokedexmini.model.Pokemon
import com.example.pokedexmini.model.PokemonDetail
import kotlinx.coroutines.launch
import java.util.Locale

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private val viewModel: DetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsets(binding.root)

        val pokemon = Pokemon(
            name = intent.getStringExtra(EXTRA_NAME).orEmpty(),
            url = intent.getStringExtra(EXTRA_URL).orEmpty()
        )
        binding.nameText.text = pokemon.name.titleCase()
        binding.urlText.text = "Detail URL: ${pokemon.url}"
        binding.pokemonImage.load(pokemon.imageUrl)
        applyColor(intent.getStringExtra(EXTRA_TYPE))

        binding.backButton.setOnClickListener { finish() }
        binding.retryButton.setOnClickListener { viewModel.load(pokemon.url) }
        viewModel.load(pokemon.url)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    binding.progressBar.isVisible = state.detail == null && !state.failed
                    binding.errorText.isVisible = state.failed
                    binding.retryButton.isVisible = state.failed
                    state.detail?.let(::showDetail)
                }
            }
        }
    }

    private fun showDetail(detail: PokemonDetail) {
        val types = detail.types.joinToString(" · ") { it.type.name.titleCase() }
        binding.infoText.text = "#${detail.id.toString().padStart(3, '0')}  $types"
        // tinggi dalam desimeter, berat dalam hektogram
        binding.sizeText.text = String.format(
            Locale.US, "Tinggi: %.1f m\nBerat: %.1f kg", detail.height / 10.0, detail.weight / 10.0
        )
        val type = detail.types.firstOrNull()?.type?.name
        applyColor(type)

        binding.statsLayout.removeAllViews()
        detail.stats.forEach { slot ->
            val label = TextView(this).apply {
                text = "${slot.stat.name.titleCase()}: ${slot.baseStat}"
                setTextColor(getColor(R.color.poke_text))
            }
            val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 255
                progress = slot.baseStat
                progressTintList = ColorStateList.valueOf(TypeColor.background(type))
            }
            binding.statsLayout.addView(label)
            binding.statsLayout.addView(bar)
        }
    }

    private fun applyColor(type: String?) {
        val textColor = TypeColor.text(type)
        binding.root.setBackgroundColor(TypeColor.background(type))
        binding.nameText.setTextColor(textColor)
        binding.infoText.setTextColor(textColor)
        binding.backButton.setTextColor(textColor)
        WindowCompat.getInsetsController(window, binding.root).isAppearanceLightStatusBars =
            textColor != android.graphics.Color.WHITE
    }

    companion object {
        const val EXTRA_NAME = "name"
        const val EXTRA_URL = "url"
        const val EXTRA_TYPE = "type"
    }
}
