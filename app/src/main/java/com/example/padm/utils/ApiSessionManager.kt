package com.example.padm.utils

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.padm.LoginActivity
import com.example.padm.R
import com.example.padm.models.retrofit.User
import com.google.android.gms.tasks.Tasks.await
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import retrofit2.Call
import retrofit2.Response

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

    fun listAuthChange(){
        auth.addIdTokenListener(object : FirebaseAuth.IdTokenListener {
            override fun onIdTokenChanged(p0: FirebaseAuth) {
                if(p0.currentUser !== null) {
                    //var currentToken = (await(p0.currentUser!!.getIdToken(true)));
                   p0.currentUser!!.getIdToken(true).addOnSuccessListener {
                       Log.d("FIREBASE-TOKEN", it.token.toString())
                       val editor = prefs.edit()
                       editor.putString(
                           USER_TOKEN,
                           it.token.toString()
                       )
                       editor.apply()
                    }
                }else{
                    clearAuthToken()
                }
            }
        })
    }

    fun saveAuthToken(token: String) {
        val editor = prefs.edit()
        editor.putString(USER_TOKEN, token)
        editor.apply()
        listAuthChange()
    }

    fun fetchAuthToken(): String? {
        listAuthChange()
        return prefs.getString(USER_TOKEN, null)
    }

    fun clearAuthToken() {
        val editor = prefs.edit()
        editor.putString(USER_TOKEN, null)
        editor.apply()
    }
}