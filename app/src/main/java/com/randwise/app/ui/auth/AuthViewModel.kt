package com.randwise.app.ui.auth

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.randwise.app.data.repository.AppRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for login and registration screens.
 * Keeps all database calls off the main thread via coroutines.
 * Author: RandWise
 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val TAG = "AuthViewModel"
    private val repository = AppRepository(application)

    // Observed by LoginActivity
    val loginResult  = MutableLiveData<LoginResult>()
    val registerResult = MutableLiveData<RegisterResult>()

    sealed class LoginResult {
        data class Success(val userId: Long) : LoginResult()
        object InvalidCredentials : LoginResult()
        object Error : LoginResult()
    }

    sealed class RegisterResult {
        data class Success(val userId: Long) : RegisterResult()
        object UsernameTaken : RegisterResult()
        object WeakPassword : RegisterResult()
        object Error : RegisterResult()
    }

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            loginResult.value = LoginResult.InvalidCredentials
            return
        }
        viewModelScope.launch {
            try {
                val user = repository.login(username, password)
                loginResult.postValue(
                    if (user != null) LoginResult.Success(user.id)
                    else LoginResult.InvalidCredentials
                )
            } catch (e: Exception) {
                Log.e(TAG, "Login error", e)
                loginResult.postValue(LoginResult.Error)
            }
        }
    }

    fun register(username: String, password: String, displayName: String) {
        if (username.isBlank() || password.isBlank() || displayName.isBlank()) {
            registerResult.value = RegisterResult.Error
            return
        }
        if (password.length < 8) {
            registerResult.value = RegisterResult.WeakPassword
            return
        }
        viewModelScope.launch {
            try {
                val id = repository.registerUser(username, password, displayName)
                registerResult.postValue(
                    if (id > 0) RegisterResult.Success(id)
                    else RegisterResult.UsernameTaken
                )
            } catch (e: Exception) {
                Log.e(TAG, "Register error", e)
                registerResult.postValue(RegisterResult.Error)
            }
        }
    }
}
