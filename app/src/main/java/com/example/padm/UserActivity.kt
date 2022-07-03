package com.example.padm

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.padm.utils.ApiClient
import com.example.padm.utils.ApiSessionManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class UserActivity : AppCompatActivity() {
    private lateinit var sessionManager: ApiSessionManager
    private lateinit var apiClient: ApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user)
        sessionManager = ApiSessionManager(baseContext)
        sessionManager.loggedInProtect(this)
        apiClient = ApiClient()
    }

    fun doLogout(view: View) {
        sessionManager.clearAuthToken()
        Firebase.auth.signOut()
        FirebaseAuth.getInstance().signOut()
        val intent = Intent(this@UserActivity, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finishAffinity()
    }

    fun goToProfile(view: View) {
        val intent = Intent(this@UserActivity, ProfileActivity::class.java)
        startActivity(intent)
    }

    fun goToHistory(view: View) {
        val intent = Intent(this@UserActivity, HistoryActivity::class.java)
        startActivity(intent)
    }

    fun goToWallet(view: View) {
        val intent = Intent(this@UserActivity, WalletActivity::class.java)
        startActivity(intent)
    }

    fun doBack(view: View) {
        finish()
    }

}