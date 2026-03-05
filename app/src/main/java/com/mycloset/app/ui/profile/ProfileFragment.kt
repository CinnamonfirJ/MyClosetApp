package com.mycloset.app.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.mycloset.app.R
import com.mycloset.app.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        observeProfile()
        observeAnalytics()
    }

    private val profileGalleryLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri: android.net.Uri? ->
        uri?.let { processProfileImage(it) }
    }

    private fun setupToolbar() {
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_edit_profile -> {
                    showEditProfileDialog()
                    true
                }
                else -> false
            }
        }
        binding.ivProfilePic.setOnClickListener {
            profileGalleryLauncher.launch(androidx.activity.result.PickVisualMediaRequest(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }

    private fun observeProfile() {
        viewModel.userName.observe(viewLifecycleOwner) { name ->
            binding.tvUserName.text = name
        }

        viewModel.profileImagePath.observe(viewLifecycleOwner) { path ->
            if (path != null) {
                com.bumptech.glide.Glide.with(this)
                    .load(path)
                    .centerCrop()
                    .into(binding.ivProfilePic)
            }
        }
    }

    private fun showEditProfileDialog() {
        val editText = android.widget.EditText(requireContext()).apply {
            setText(viewModel.userName.value)
            setSelection(text.length)
        }
        
        com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Name")
            .setView(editText)
            .setPositiveButton("Save") { _, _ ->
                val newName = editText.text.toString().trim()
                if (newName.isNotEmpty()) {
                    viewModel.updateName(newName)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun processProfileImage(uri: android.net.Uri) {
        val path = com.mycloset.app.utils.FileUtils.copyImageToInternalStorage(requireContext(), uri)
        if (path != null) {
            viewModel.updateProfileImage(path)
        }
    }

    private fun observeAnalytics() {
        viewModel.totalItems.observe(viewLifecycleOwner) { count ->
            binding.tvTotalItems.text = count.toString()
        }

        viewModel.outfitsCount.observe(viewLifecycleOwner) { count ->
            binding.tvOutfitsGenerated.text = count.toString()
        }

        viewModel.mostWornCategory.observe(viewLifecycleOwner) { category ->
            binding.tvBestCategory.text = category ?: "-"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
