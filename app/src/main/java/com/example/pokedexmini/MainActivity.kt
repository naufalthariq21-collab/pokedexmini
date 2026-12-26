package com.example.pokedexmini

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pokedexmini.databinding.ActivityMainBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsets(binding.root)
        WindowCompat.getInsetsController(window, binding.root).isAppearanceLightStatusBars = false

        val adapter = PokemonAdapter { item ->
            startActivity(
                Intent(this, DetailActivity::class.java)
                    .putExtra(DetailActivity.EXTRA_NAME, item.pokemon.name)
                    .putExtra(DetailActivity.EXTRA_URL, item.pokemon.url)
                    .putExtra(DetailActivity.EXTRA_TYPE, item.type)
            )
        }
        val layoutManager = GridLayoutManager(this, 2)
        binding.recyclerView.layoutManager = layoutManager
        binding.recyclerView.adapter = adapter
        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0 && layoutManager.findLastVisibleItemPosition() >= adapter.itemCount - 8) {
                    viewModel.loadNextPage()
                }
            }
        })

        setupChips()
        binding.searchInput.doAfterTextChanged {
            val text = it.toString()
            if (text.trim() != viewModel.query) {
                viewModel.search(text)
                binding.recyclerView.scrollToPosition(0)
            }
        }
        binding.retryButton.setOnClickListener { viewModel.retry() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    adapter.submitList(state.items)
                    binding.progressBar.isVisible = state.loading
                    binding.errorLayout.isVisible = state.error != null
                    binding.errorText.text = state.error
                    binding.emptyText.isVisible = state.filtering && !state.loading &&
                        state.error == null && state.items.isEmpty()
                }
            }
        }
    }

    private fun setupChips() {
        // diatur sebelum chip ditambahkan, supaya pilihan awal tidak terhapus
        binding.typeChips.isSingleSelection = true
        val states = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
        val background = ColorStateList(states, intArrayOf(getColor(R.color.poke_red), Color.WHITE))
        val textColors = ColorStateList(states, intArrayOf(Color.WHITE, getColor(R.color.poke_text)))

        (listOf<String?>(null) + TypeColor.types).forEach { type ->
            val chip = Chip(this).apply {
                id = View.generateViewId()
                text = type?.titleCase() ?: "Semua"
                isCheckable = true
                isCheckedIconVisible = false
                chipBackgroundColor = background
                setTextColor(textColors)
                isChecked = type == viewModel.selectedType
                setOnClickListener {
                    isChecked = true
                    if (type != viewModel.selectedType) {
                        viewModel.selectType(type)
                        binding.recyclerView.scrollToPosition(0)
                    }
                }
            }
            binding.typeChips.addView(chip)
        }
    }
}

fun applyInsets(view: View) {
    ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
        )
        v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
        insets
    }
}
