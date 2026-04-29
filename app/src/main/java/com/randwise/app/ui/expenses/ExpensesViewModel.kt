package com.randwise.app.ui.expenses

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.randwise.app.data.model.Category
import com.randwise.app.data.model.Expense
import com.randwise.app.data.repository.AppRepository
import com.randwise.app.util.DateUtils
import kotlinx.coroutines.launch

/**
 * ViewModel for the Expense List and Add/Edit Expense screens.
 * Exposes the filtered expense list as LiveData and handles CRUD operations.
 * Author: RandWise
 */
class ExpensesViewModel(application: Application) : AndroidViewModel(application) {

    private val TAG = "ExpensesViewModel"
    private val repository = AppRepository(application)

    // Period filter — triggers list refresh when changed
    val periodFrom = MutableLiveData<Long>()
    val periodTo   = MutableLiveData<Long>()

    private val _userId = MutableLiveData<Long>()

    val categories: LiveData<List<Category>> = _userId.switchMap { uid ->
        repository.observeCategories(uid)
    }

    val saveResult = MutableLiveData<Boolean>()
    val deleteResult = MutableLiveData<Boolean>()

    fun init(userId: Long) {
        _userId.value = userId
        // Default period: current month
        periodFrom.value = DateUtils.startOfMonth()
        periodTo.value   = DateUtils.endOfMonth()
    }

    /**
     * Returns a LiveData list of expenses for the current user and period.
     * Called from the fragment after init().
     */
    fun observeExpenses(userId: Long): LiveData<List<Expense>> {
        val from = periodFrom.value ?: DateUtils.startOfMonth()
        val to   = periodTo.value   ?: DateUtils.endOfMonth()
        return repository.observeExpenses(userId, from, to)
    }

    fun saveExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                if (expense.id == 0L) repository.insertExpense(expense)
                else repository.updateExpense(expense)
                Log.d(TAG, "Saved expense id=${expense.id}")
                saveResult.postValue(true)
            } catch (e: Exception) {
                Log.e(TAG, "Save expense error", e)
                saveResult.postValue(false)
            }
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                repository.deleteExpense(expense)
                Log.d(TAG, "Deleted expense id=${expense.id}")
                deleteResult.postValue(true)
            } catch (e: Exception) {
                Log.e(TAG, "Delete expense error", e)
                deleteResult.postValue(false)
            }
        }
    }

    fun updatePeriod(from: Long, to: Long) {
        periodFrom.value = from
        periodTo.value   = to
    }
}
