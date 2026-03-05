package com.mycloset.app.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mycloset.app.data.ClothingDatabase
import com.mycloset.app.data.ClothingRepository

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ClothingRepository
    private val prefs = application.getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
    
    val totalItems: LiveData<Int>
    val outfitsCount: LiveData<Int>
    val mostWornCategory: LiveData<String?>

    private val _userName = MutableLiveData(prefs.getString("user_name", "Jesse") ?: "Jesse")
    val userName: LiveData<String> = _userName

    private val _profileImagePath = MutableLiveData(prefs.getString("profile_image", null))
    val profileImagePath: LiveData<String?> = _profileImagePath

    init {
        val dao = ClothingDatabase.getDatabase(application).clothingDao()
        repository = ClothingRepository(dao)
        
        totalItems = repository.totalItemsCount
        outfitsCount = repository.outfitCount
        mostWornCategory = repository.mostWornCategory
    }

    fun updateName(newName: String) {
        prefs.edit().putString("user_name", newName).apply()
        _userName.value = newName
    }

    fun updateProfileImage(path: String) {
        prefs.edit().putString("profile_image", path).apply()
        _profileImagePath.value = path
    }
}
