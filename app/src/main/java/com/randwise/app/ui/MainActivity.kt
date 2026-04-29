package com.randwise.app.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.randwise.app.R
import com.randwise.app.databinding.ActivityMainBinding
import com.randwise.app.ui.auth.LoginActivity
import com.randwise.app.util.SessionManager

/**
 * Host activity that holds the Navigation component and bottom navigation bar.
 * All main screens (Home, Expenses, Categories, Budget, Reports) are Fragments.
 * Author: RandWise
 */
class MainActivity : AppCompatActivity() {

    private val TAG = "MainActivity"
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Safety check — should not reach here without a session
        if (!SessionManager.isLoggedIn(this)) {
            Log.w(TAG, "No session found — redirecting to login")
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Wire bottom navigation to the Navigation component
        binding.bottomNav.setupWithNavController(navController)

        Log.d(TAG, "MainActivity ready userId=${SessionManager.getUserId(this)}")
    }
}
