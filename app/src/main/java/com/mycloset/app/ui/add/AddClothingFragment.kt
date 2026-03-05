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

class AddClothingFragment : Fragment() {

    private var _binding: FragmentAddClothingBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddClothingViewModel by viewModels()

    // Colour palette shown in the picker
    private val colorPalette = listOf(
        "#F5F0EB", // Cream / white
        "#B0BEC5", // Cool grey
        "#FFF176", // Soft yellow
        "#90CAF9", // Sky blue
        "#A5D6A7", // Mint green
        "#EF9A9A", // Dusty rose
        "#CE93D8", // Lavender
        "#FFCC80", // Peach
        "#1A1A1A", // Near-black
        "#E07B39"  // Terracotta
    )

    // ── Permission + gallery launchers ─────────────────────────────────────────



    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { processPickedImage(it) }
    }

    // ── Lifecycle ──────────────────────────────────────────────────────────────

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddClothingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupCategoryChips()
        setupTypeOptions()
        buildColorPicker()
        setupButtons()
        restoreState()
    }

    private fun restoreState() {
        binding.etItemName.setText(viewModel.name)
        binding.switchFavorite.isChecked = viewModel.isFavorite
        
        when (viewModel.category) {
            ClothingCategory.BASE -> binding.chipBase.isChecked = true
            ClothingCategory.OUTER -> binding.chipOuter.isChecked = true
            ClothingCategory.ACCESSORIES -> binding.chipAccessories.isChecked = true
            ClothingCategory.SHOES -> binding.chipShoes.isChecked = true
        }

        viewModel.imagePath?.let { path ->
            Glide.with(this)
                .load(path)
                .centerCrop()
                .into(binding.ivPreviewImage)
            binding.ivPreviewImage.visibility = View.VISIBLE
            binding.tvUploadHint.visibility = View.GONE
            binding.ivUploadIcon.visibility = View.GONE
        }
    }

    // ── Setup helpers ──────────────────────────────────────────────────────────

    private fun setupToolbar() {
        binding.ivBack.setOnClickListener { findNavController().navigateUp() }
    }

    private fun setupCategoryChips() {
        val chips = listOf(
            binding.chipBase to ClothingCategory.BASE,
            binding.chipOuter to ClothingCategory.OUTER,
            binding.chipAccessories to ClothingCategory.ACCESSORIES,
            binding.chipShoes to ClothingCategory.SHOES
        )
        chips.forEach { (chip, category) ->
            chip.setOnClickListener {
                viewModel.category = category
                chips.forEach { (c, _) -> c.isSelected = false }
                chip.isSelected = true
                refreshTypeOptions()
            }
        }
        binding.chipBase.isSelected = true
    }

    private fun setupTypeOptions() {
        refreshTypeOptions()
        binding.rgType.setOnCheckedChangeListener { _, checkedId ->
            viewModel.type = when (checkedId) {
                binding.rbType1.id -> binding.rbType1.text.toString()
                binding.rbType2.id -> binding.rbType2.text.toString()
                binding.rbType3.id -> binding.rbType3.text.toString()
                binding.rbType4.id -> binding.rbType4.text.toString()
                else -> binding.rbType1.text.toString()
            }
        }
    }

    private fun refreshTypeOptions() {
        val types = when (viewModel.category) {
            ClothingCategory.BASE -> listOf("Shirts", "Trousers", "Dresses", "Skirts")
            ClothingCategory.OUTER -> listOf("Sweaters", "Jackets", "Coats", "Vests")
            ClothingCategory.ACCESSORIES -> listOf("Hats", "Scarves", "Bags", "Jewellery")
            ClothingCategory.SHOES -> listOf("Sneakers", "Boots", "Sandals", "Heels")
        }
        binding.rbType1.text = types[0]
        binding.rbType2.text = types[1]
        binding.rbType3.text = types[2]
        binding.rbType4.text = types[3]
        binding.rbType1.isChecked = true
        viewModel.type = types[0]
    }

    private fun buildColorPicker() {
        val container = binding.colorPickerContainer
        container.removeAllViews()
        val size = 48.dp
        val margin = 8.dp

        colorPalette.forEach { hex ->
            val v = View(requireContext()).apply {
                val lp = LinearLayout.LayoutParams(size, size)
                lp.marginEnd = margin
                layoutParams = lp
                background = makeColorCircle(hex, isSelected = hex == viewModel.color)
                setOnClickListener { selectColor(hex, this) }
            }
            container.addView(v)
        }
    }

    private fun selectColor(hex: String, clicked: View) {
        viewModel.color = hex
        val container = binding.colorPickerContainer
        for (i in 0 until container.childCount) {
            val child = container.getChildAt(i)
            val isThis = child === clicked
            child.background = makeColorCircle(colorPalette[i], isThis)
        }
    }

    private fun makeColorCircle(hex: String, isSelected: Boolean): GradientDrawable {
        val gd = GradientDrawable()
        gd.shape = GradientDrawable.OVAL
        gd.setColor(hex.toColorInt())
        if (isSelected) {
            val strokeColor = ContextCompat.getColor(requireContext(), com.mycloset.app.R.color.primary)
            gd.setStroke(5, strokeColor)
        }
        return gd
    }

    private fun setupButtons() {
        binding.btnGallery.setOnClickListener { checkPermissionAndPickImage() }
        binding.layoutUploadArea.setOnClickListener { checkPermissionAndPickImage() }
        binding.btnSave.setOnClickListener { attemptSave() }
        binding.btnCancel.setOnClickListener { findNavController().navigateUp() }
    }

    // ── Image handling ─────────────────────────────────────────────────────────

    private fun checkPermissionAndPickImage() {
        openGallery()
    }
 
    private fun openGallery() {
        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun processPickedImage(uri: Uri) {
        val path = FileUtils.copyImageToInternalStorage(requireContext(), uri)
        if (path != null) {
            viewModel.imagePath = path
            Glide.with(this)
                .load(path)
                .centerCrop()
                .into(binding.ivPreviewImage)
            binding.ivPreviewImage.visibility = View.VISIBLE
            binding.tvUploadHint.visibility = View.GONE
            binding.ivUploadIcon.visibility = View.GONE
        } else {
            Toast.makeText(requireContext(), "Failed to load image. Try again.", Toast.LENGTH_SHORT).show()
        }
    }

    // ── Save logic ─────────────────────────────────────────────────────────────

    private fun attemptSave() {
        val name = binding.etItemName.text?.toString()?.trim().orEmpty()
        viewModel.name = name

        if (name.isBlank()) {
            binding.tilItemName.error = "Please enter a name"
            return
        }
        binding.tilItemName.error = null

        val path = viewModel.imagePath
        if (path == null) {
            Toast.makeText(requireContext(), "Please add a photo first", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.isFavorite = binding.switchFavorite.isChecked

        val item = ClothingItem(
            name = name,
            category = viewModel.category.name,
            type = viewModel.type,
            primaryColor = viewModel.color,
            imagePath = path,
            isFavorite = viewModel.isFavorite
        )

        binding.btnSave.isEnabled = false
        viewModel.saveItem(item) {
            activity?.runOnUiThread {
                Toast.makeText(requireContext(), "\"$name\" added to your closet!", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private val Int.dp: Int get() = (this * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
