package com.mycloset.app.ui.outfits

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mycloset.app.R
import com.mycloset.app.data.Outfit
import com.mycloset.app.databinding.ItemOutfitCardBinding
import java.text.SimpleDateFormat
import java.util.*

import com.mycloset.app.data.OutfitWithItems

class OutfitsAdapter(
    private val onDeleteClick: (com.mycloset.app.data.Outfit) -> Unit
) : ListAdapter<OutfitWithItems, OutfitsAdapter.OutfitViewHolder>(DiffCallback) {

    companion object {
        private object DiffCallback : DiffUtil.ItemCallback<OutfitWithItems>() {
            override fun areItemsTheSame(oldItem: OutfitWithItems, newItem: OutfitWithItems): Boolean =
                oldItem.outfit.id == newItem.outfit.id

            override fun areContentsTheSame(oldItem: OutfitWithItems, newItem: OutfitWithItems): Boolean =
                oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OutfitViewHolder {
        val binding = ItemOutfitCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return OutfitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OutfitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class OutfitViewHolder(private val binding: ItemOutfitCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: OutfitWithItems) {
            val outfit = item.outfit
            binding.tvOutfitName.text = outfit.name
            
            val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            binding.tvOutfitDate.text = "Created ${sdf.format(Date(outfit.createdAt))}"

            // Load real images into new asymmetrical grid
            loadItemImage(item.outerItem, binding.ivItemOuter)
            loadItemImage(item.baseItem, binding.ivItemBase)
            loadItemImage(item.shoesItem, binding.ivItemShoes)
            
            binding.root.setOnLongClickListener {
                onDeleteClick(outfit)
                true
            }
        }

        private fun loadItemImage(clothing: com.mycloset.app.data.ClothingItem?, imageView: android.widget.ImageView) {
            if (clothing != null) {
                Glide.with(imageView.context)
                    .load(clothing.imagePath)
                    .centerCrop()
                    .placeholder(R.color.surface_variant)
                    .into(imageView)
            } else {
                imageView.setImageResource(R.color.surface_variant)
            }
        }
    }
}
