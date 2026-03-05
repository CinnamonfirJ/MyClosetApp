package com.mycloset.app.ui.wardrobe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mycloset.app.R
import com.mycloset.app.data.ClothingCategory
import com.mycloset.app.data.ClothingItem
import com.mycloset.app.databinding.FragmentWardrobeBinding

class WardrobeFragment : Fragment() {

    private var _binding: FragmentWardrobeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WardrobeViewModel by viewModels()
    private lateinit var adapter: ClothingAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWardrobeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeItems()

        binding.fabAddItem.setOnClickListener {
            findNavController().navigate(R.id.action_wardrobeFragment_to_addClothingFragment)
        }
    }

    private fun setupRecyclerView() {
        adapter = ClothingAdapter { item -> showDeleteConfirmation(item) }

        val gridLayoutManager = GridLayoutManager(requireContext(), 2)
        gridLayoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int =
                if (adapter.getItemViewType(position) == ClothingAdapter.VIEW_TYPE_HEADER) 2 else 1
        }

        binding.rvWardrobe.layoutManager = gridLayoutManager
        binding.rvWardrobe.adapter = adapter
        binding.rvWardrobe.setHasFixedSize(false)

        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_search -> {
                    // TODO: Implement search
                    true
                }
                R.id.action_profile_circle -> {
                    findNavController().navigate(R.id.profileFragment)
                    true
                }
                else -> false
            }
        }
    }

    private fun observeItems() {
        viewModel.wardrobeList.observe(viewLifecycleOwner) { listItems ->
            adapter.submitList(listItems)

            val isEmpty = listItems.isEmpty()
            binding.tvEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.rvWardrobe.visibility = if (isEmpty) View.GONE else View.VISIBLE
        }
    }

    private fun showDeleteConfirmation(item: ClothingItem) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Remove Item")
            .setMessage("Remove \"${item.name}\" from your closet?")
            .setPositiveButton("Remove") { _, _ -> viewModel.delete(item) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
