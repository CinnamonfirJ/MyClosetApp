package com.mycloset.app.ui.add


import android.graphics.drawable.GradientDrawable
import androidx.core.graphics.toColorInt
import android.net.Uri

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.mycloset.app.data.ClothingCategory
import com.mycloset.app.data.ClothingItem
import com.mycloset.app.databinding.FragmentAddClothingBinding
import com.mycloset.app.utils.FileUtils
import java.io.File

class AddClothingFragment : Fragment() {

    private var _binding: FragmentAddClothingBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddClothingViewModel by viewModels()

    private var cameraImageUri: Uri? = null

    // ── Launchers ─────────────────────────────────────────────────────────────

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraImageUri?.let { processImage(it) }
        }
    }

    private val requestCameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            launchCameraIntent()
        } else {
            Toast.makeText(requireContext(), "Camera permission is required to take photos", Toast.LENGTH_SHORT).show()
        }
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { processImage(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddClothingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        restoreState()
    }

    private fun setupUI() {
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        binding.cgCategory.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            viewModel.category = when (checkedId) {
                binding.chipBase.id -> ClothingCategory.BASE
                binding.chipOuter.id -> ClothingCategory.OUTER
                binding.chipShoes.id -> ClothingCategory.SHOES
                else -> ClothingCategory.BASE
            }
        }

        binding.btnCamera.setOnClickListener { openCamera() }
        binding.btnGallery.setOnClickListener { openGallery() }
        binding.btnSave.setOnClickListener { attemptSave() }
    }

    private fun restoreState() {
        binding.etItemName.setText(viewModel.name)
        binding.switchFavorite.isChecked = viewModel.isFavorite
        
        when (viewModel.category) {
            ClothingCategory.BASE -> binding.chipBase.isChecked = true
            ClothingCategory.OUTER -> binding.chipOuter.isChecked = true
            ClothingCategory.SHOES -> binding.chipShoes.isChecked = true
            else -> binding.chipBase.isChecked = true
        }

        viewModel.imagePath?.let { path ->
            showPreview(path)
        }
    }

    private fun openCamera() {
        if (ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            launchCameraIntent()
        } else {
            requestCameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    private fun launchCameraIntent() {
        val photoFile = FileUtils.createImageFile(requireContext())
        cameraImageUri = androidx.core.content.FileProvider.getUriForFile(
            requireContext(),
            "com.mycloset.app.fileprovider",
            photoFile
        )
        cameraLauncher.launch(cameraImageUri)
    }

    private fun openGallery() {
        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun processImage(uri: Uri) {
        val path = FileUtils.copyImageToInternalStorage(requireContext(), uri)
        if (path != null) {
            viewModel.imagePath = path
            showPreview(path)
        } else {
            Toast.makeText(requireContext(), "Failed to save image", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showPreview(path: String) {
        Glide.with(this)
            .load(path)
            .centerCrop()
            .into(binding.ivPreviewImage)
        binding.ivPreviewImage.visibility = View.VISIBLE
        binding.layoutUploadPrompt.visibility = View.GONE
    }

    private fun attemptSave() {
        val name = binding.etItemName.text?.toString()?.trim().orEmpty()
        if (name.isBlank()) {
            binding.tilItemName.error = "Name is required"
            return
        }
        
        val imagePath = viewModel.imagePath
        if (imagePath == null) {
            Toast.makeText(requireContext(), "Photo is required", Toast.LENGTH_SHORT).show()
            return
        }

        val item = ClothingItem(
            name = name,
            category = viewModel.category.name,
            type = "Standard", // Default type as it's removed from UI
            primaryColor = "#FB8C00", // Default orange
            imagePath = imagePath,
            isFavorite = binding.switchFavorite.isChecked
        )

        binding.btnSave.isEnabled = false
        viewModel.saveItem(item) {
            activity?.runOnUiThread {
                Toast.makeText(requireContext(), "Saved to closet!", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
