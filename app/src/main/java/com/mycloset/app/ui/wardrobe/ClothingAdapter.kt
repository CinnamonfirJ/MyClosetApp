package com.mycloset.app.ui.wardrobe

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mycloset.app.R
import com.mycloset.app.data.ClothingItem
import com.mycloset.app.databinding.ItemCategoryHeaderBinding
import com.mycloset.app.databinding.ItemClothingCardBinding

// Sealed class for mixed list items (headers + clothing cards)
sealed class WardrobeListItem {
    data class Header(val categoryName: String, val count: Int) : WardrobeListItem()
    data class ClothingEntry(val clothing: ClothingItem) : WardrobeListItem()

    fun isSame(other: WardrobeListItem): Boolean {
        if (this::class != other::class) return false
        return when (this) {
            is Header -> this.categoryName == (other as Header).categoryName
            is ClothingEntry -> this.clothing.id == (other as ClothingEntry).clothing.id
        }
    }

    fun isContentSame(other: WardrobeListItem): Boolean {
        return this == other
    }
}

class ClothingAdapter(
    private val onDeleteClick: (ClothingItem) -> Unit
) : ListAdapter<WardrobeListItem, RecyclerView.ViewHolder>(DiffCallback) {

    companion object {
        const val VIEW_TYPE_HEADER = 0
        const val VIEW_TYPE_ITEM = 1

        private object DiffCallback : DiffUtil.ItemCallback<WardrobeListItem>() {
            override fun areItemsTheSame(oldItem: WardrobeListItem, newItem: WardrobeListItem): Boolean =
                oldItem.isSame(newItem)

            override fun areContentsTheSame(oldItem: WardrobeListItem, newItem: WardrobeListItem): Boolean =
                oldItem.isContentSame(newItem)
        }
    }

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is WardrobeListItem.Header -> VIEW_TYPE_HEADER
        is WardrobeListItem.ClothingEntry -> VIEW_TYPE_ITEM
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_HEADER -> HeaderViewHolder(
                ItemCategoryHeaderBinding.inflate(inflater, parent, false)
            )
            else -> ItemViewHolder(
                ItemClothingCardBinding.inflate(inflater, parent, false)
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is WardrobeListItem.Header -> (holder as HeaderViewHolder).bind(item)
            is WardrobeListItem.ClothingEntry -> (holder as ItemViewHolder).bind(item.clothing)
        }
    }

    override fun getItemCount(): Int = super.getItemCount()

    // ── ViewHolders ────────────────────────────────────────────────────────────

    class HeaderViewHolder(private val binding: ItemCategoryHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(header: WardrobeListItem.Header) {
            binding.tvCategoryName.text = header.categoryName
            binding.tvItemCount.text = "${header.count} items"
        }
    }

    inner class ItemViewHolder(private val binding: ItemClothingCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ClothingItem) {
            binding.tvItemName.text = item.name
            binding.tvItemType.text = item.type

            Glide.with(binding.root.context)
                .load(item.imagePath)
                .centerCrop()
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .into(binding.ivClothingImage)

            binding.root.setOnLongClickListener {
                onDeleteClick(item)
                true
            }
        }
    }
}
