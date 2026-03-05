package com.mycloset.app.ui.mixer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.mycloset.app.R
import com.mycloset.app.databinding.FragmentOutfitMixerBinding

class OutfitMixerFragment : Fragment() {

    private var _binding: FragmentOutfitMixerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: OutfitMixerViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOutfitMixerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        setupButtons()
    }

    private fun setupObservers() {
        viewModel.outfit.observe(viewLifecycleOwner) { outfit ->
            // ── Base (Bottoms) ──────────────────────────────────────────────
            if (outfit.baseItem != null) {
                binding.cardBase.visibility = View.VISIBLE
                binding.tvBaseItemName.text = outfit.baseItem.name
                binding.tvBaseItemSubtitle.text = "From your ${outfit.baseItem.category} collection"
                Glide.with(this)
                    .load(outfit.baseItem.imagePath)
                    .centerCrop()
                    .placeholder(R.drawable.ic_placeholder)
                    .into(binding.ivBaseItem)
            } else {
                binding.cardBase.visibility = View.GONE
            }

            // ── Outer (Top Layer) ───────────────────────────────────────────────────
            if (outfit.outerItem != null) {
                binding.cardOuter.visibility = View.VISIBLE
                binding.tvOuterItemName.text = outfit.outerItem.name
                binding.tvOuterItemSubtitle.text = "From your ${outfit.outerItem.category} collection"
                Glide.with(this)
                    .load(outfit.outerItem.imagePath)
                    .centerCrop()
                    .placeholder(R.drawable.ic_placeholder)
                    .into(binding.ivOuterItem)
            } else {
                binding.cardOuter.visibility = View.GONE
            }

            // ── Shoes (Footwear) ─────────────────────────────────────────────────────
            if (outfit.shoesItem != null) {
                binding.cardShoes.visibility = View.VISIBLE
                binding.tvShoesItemName.text = outfit.shoesItem.name
                binding.tvShoesItemSubtitle.text = "Classic style" // Or dynamic based on category
                Glide.with(this)
                    .load(outfit.shoesItem.imagePath)
                    .centerCrop()
                    .placeholder(R.drawable.ic_placeholder)
                    .into(binding.ivShoesItem)
            } else {
                binding.cardShoes.visibility = View.GONE
            }

            binding.tvEmptyMixer.visibility = if (outfit.isEmpty) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.btnPickForMe.isEnabled = !loading
        }
    }

    private fun setupButtons() {
        binding.btnPickForMe.setOnClickListener {
            viewModel.generateOutfit()
        }

        binding.btnLockBase.setOnClickListener {
            val locked = viewModel.toggleLockBase()
            applyLockTint(binding.btnLockBase, locked)
        }

        binding.btnLockOuter.setOnClickListener {
            val locked = viewModel.toggleLockOuter()
            applyLockTint(binding.btnLockOuter, locked)
        }

        binding.btnLockShoes.setOnClickListener {
            val locked = viewModel.toggleLockShoes()
            applyLockTint(binding.btnLockShoes, locked)
        }

        binding.btnSaveOutfit.setOnClickListener {
            if (viewModel.outfit.value?.isEmpty == true) {
                Toast.makeText(requireContext(), "Nothing to save yet!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            viewModel.saveOutfit {
                activity?.runOnUiThread {
                    Toast.makeText(requireContext(), "Outfit saved to your Closet! ✨", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnShareOutfit.setOnClickListener {
            Toast.makeText(requireContext(), "Share feature coming soon!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyLockTint(button: android.widget.ImageButton, locked: Boolean) {
        val color = if (locked)
            ContextCompat.getColor(requireContext(), R.color.primary)
        else
            ContextCompat.getColor(requireContext(), R.color.text_secondary)
        button.setColorFilter(color)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
