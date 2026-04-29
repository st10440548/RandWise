package com.randwise.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.randwise.app.databinding.ActivityRegisterBinding
import com.randwise.app.ui.MainActivity
import com.randwise.app.util.SessionManager

/**
 * Registration screen.
 * Validates inputs locally before delegating to AuthViewModel.
 * Author: RandWise
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Create Account"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.registerResult.observe(this) { result ->
            binding.progressBar.visibility = View.GONE
            binding.btnRegister.isEnabled = true

            when (result) {
                is AuthViewModel.RegisterResult.Success -> {
                    SessionManager.saveUserId(this, result.userId)
                    Toast.makeText(this, "Welcome to RandWise!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity()
                }
                is AuthViewModel.RegisterResult.UsernameTaken ->
                    binding.etUsername.error = "Username is already taken"
                is AuthViewModel.RegisterResult.WeakPassword ->
                    binding.etPassword.error = "Password must be at least 8 characters"
                is AuthViewModel.RegisterResult.Error ->
                    Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val username    = binding.etUsername.text.toString().trim()
            val displayName = binding.etDisplayName.text.toString().trim()
            val password    = binding.etPassword.text.toString()
            val confirm     = binding.etConfirmPassword.text.toString()

            // Local validation — prevents unnecessary DB calls
            var valid = true
            if (displayName.isEmpty()) {
                binding.etDisplayName.error = "Please enter your name"; valid = false
            }
            if (username.isEmpty()) {
                binding.etUsername.error = "Please choose a username"; valid = false
            } else if (username.length < 3) {
                binding.etUsername.error = "Username must be at least 3 characters"; valid = false
            }
            if (password.length < 8) {
                binding.etPassword.error = "Password must be at least 8 characters"; valid = false
            }
            if (password != confirm) {
                binding.etConfirmPassword.error = "Passwords do not match"; valid = false
            }
            if (!valid) return@setOnClickListener

            binding.progressBar.visibility = View.VISIBLE
            binding.btnRegister.isEnabled = false
            viewModel.register(username, password, displayName)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
