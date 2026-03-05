package com.mycloset.app.ui.add

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.mycloset.app.data.ClothingCategory
import com.mycloset.app.data.ClothingDatabase
import com.mycloset.app.data.ClothingItem
import com.mycloset.app.data.ClothingRepository
import kotlinx.coroutines.launch

class AddClothingViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository: ClothingRepository

    // Form state keys
    private val KEY_NAME = "item_name"
    private val KEY_CATEGORY = "item_category"
    private val KEY_TYPE = "item_type"
    private val KEY_COLOR = "item_color"
    private val KEY_IMAGE_PATH = "item_image_path"
    private val KEY_IS_FAVORITE = "item_is_favorite"

    // Form state properties
    var name: String?
        get() = savedStateHandle[KEY_NAME]
        set(value) { savedStateHandle[KEY_NAME] = value }

    var category: ClothingCategory
        get() = savedStateHandle.get<ClothingCategory>(KEY_CATEGORY) ?: ClothingCategory.BASE
        set(value) { savedStateHandle[KEY_CATEGORY] = value }

    var type: String
        get() = savedStateHandle.get<String>(KEY_TYPE) ?: "Shirts"
        set(value) { savedStateHandle[KEY_TYPE] = value }

    var color: String
        get() = savedStateHandle.get<String>(KEY_COLOR) ?: "#F5F0EB"
        set(value) { savedStateHandle[KEY_COLOR] = value }

    var imagePath: String?
        get() = savedStateHandle[KEY_IMAGE_PATH]
        set(value) { savedStateHandle[KEY_IMAGE_PATH] = value }

    var isFavorite: Boolean
        get() = savedStateHandle.get<Boolean>(KEY_IS_FAVORITE) ?: false
        set(value) { savedStateHandle[KEY_IS_FAVORITE] = value }

    init {
        val dao = ClothingDatabase.getDatabase(application).clothingDao()
        repository = ClothingRepository(dao)
    }

    fun saveItem(item: ClothingItem, onSuccess: () -> Unit) = viewModelScope.launch {
        repository.insert(item)
        onSuccess()
    }
}
