package com.randwise.app.ui.categories

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.randwise.app.data.model.Category
import com.randwise.app.data.repository.AppRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Categories screen.
 * Author: RandWise
 */
class CategoriesViewModel(application: Application) : AndroidViewModel(application) {

    private val TAG = "CategoriesViewModel"
    private val repository = AppRepository(application)
    private val _userId = MutableLiveData<Long>()

    val categories: LiveData<List<Category>> = _userId.switchMap { uid ->
        repository.observeCategories(uid)
    }

    fun init(userId: Long) {
        _userId.value = userId
    }

    fun addCategory(userId: Long, name: String) {
        viewModelScope.launch {
            val category = Category(userId = userId, name = name)
            repository.insertCategory(category)
            Log.d(TAG, "Added category: $name")
        }
    }

    fun updateCategory(category: Category) {
        viewModelScope.launch {
            repository.updateCategory(category)
            Log.d(TAG, "Updated category id=${category.id} name=${category.name}")
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            repository.deleteCategory(category)
            Log.d(TAG, "Deleted category id=${category.id}")
        }
    }
}
