package com.example.padm.utils

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.padm.LoginActivity
import com.example.padm.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class ApiSessionManager(context: Context) {
    private var prefs: SharedPreferences =
        context.getSharedPreferences(context.getString(R.string.app_name), Context.MODE_PRIVATE)
    private var auth: FirebaseAuth = Firebase.auth

    companion object {
        const val USER_TOKEN = "user_token"
    }

    fun loggedInProtect(mContext: AppCompatActivity) {
        if (auth.currentUser == null) {
            this.clearAuthToken()
            Toast.makeText(
                mContext,
                mContext.getString(R.string.sessionExpired),
                Toast.LENGTH_SHORT
            ).show()
            val intent = Intent(mContext, LoginActivity::class.java)
            mContext.startActivity(intent)
            mContext.finish()
        }
    }

    fun saveAuthToken(token: String) {
        val editor = prefs.edit()
        editor.putString(USER_TOKEN, token)
        editor.apply()
        auth.addIdTokenListener(object : FirebaseAuth.IdTokenListener {
            override fun onIdTokenChanged(p0: FirebaseAuth) {
                editor.putString(USER_TOKEN, token)
            }
        })
    }

    fun fetchAuthToken(): String? {
        return prefs.getString(USER_TOKEN, null)
    }

    fun clearAuthToken() {
        val editor = prefs.edit()
        editor.putString(USER_TOKEN, null)
        editor.apply()
    }
}