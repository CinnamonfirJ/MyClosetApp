package com.mycloset.app.ui.outfits

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mycloset.app.R
import com.mycloset.app.data.Outfit
import com.mycloset.app.databinding.FragmentOutfitsBinding

class SavedOutfitsFragment : Fragment() {

    private var _binding: FragmentOutfitsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SavedOutfitsViewModel by viewModels()
    private lateinit var adapter: OutfitsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOutfitsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeOutfits()
    }

    private fun setupRecyclerView() {
        adapter = OutfitsAdapter { outfit -> showDeleteConfirmation(outfit) }
        binding.rvOutfits.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvOutfits.adapter = adapter
    }

    private fun observeOutfits() {
        viewModel.outfits.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            val isEmpty = list.isEmpty()
            binding.tvEmptyOutfits.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.rvOutfits.visibility = if (isEmpty) View.GONE else View.VISIBLE
        }
    }

    private fun showDeleteConfirmation(outfit: Outfit) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Outfit")
            .setMessage("Remove this combination from your saved outfits?")
            .setPositiveButton("Delete") { _, _ -> viewModel.deleteOutfit(outfit) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
