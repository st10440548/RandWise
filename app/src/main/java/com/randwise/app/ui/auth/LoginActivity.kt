package com.randwise.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.randwise.app.databinding.ActivityLoginBinding
import com.randwise.app.ui.MainActivity
import com.randwise.app.util.SessionManager

/**
 * Login screen — entry point of the app.
 * If a session already exists the user is sent straight to MainActivity.
 * Author: RandWise
 */
class LoginActivity : AppCompatActivity() {

    private val TAG = "LoginActivity"
    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Auto-login if session exists
        if (SessionManager.isLoggedIn(this)) {
            Log.d(TAG, "Active session found — skipping login screen")
            goToMain()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.loginResult.observe(this) { result ->
            binding.progressBar.visibility = View.GONE
            binding.btnLogin.isEnabled = true

            when (result) {
                is AuthViewModel.LoginResult.Success -> {
                    SessionManager.saveUserId(this, result.userId)
                    Log.i(TAG, "Login successful userId=${result.userId}")
                    goToMain()
                }
                is AuthViewModel.LoginResult.InvalidCredentials ->
                    Toast.makeText(this, "Invalid username or password.", Toast.LENGTH_SHORT).show()
                is AuthViewModel.LoginResult.Error ->
                    Toast.makeText(this, "An error occurred. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (username.isEmpty()) {
                binding.etUsername.error = "Please enter your username"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                binding.etPassword.error = "Please enter your password"
                return@setOnClickListener
            }

            binding.progressBar.visibility = View.VISIBLE
            binding.btnLogin.isEnabled = false
            viewModel.login(username, password)
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
