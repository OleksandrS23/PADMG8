package com.example.padm

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.example.padm.models.retrofit.User
import com.example.padm.utils.ApiClient
import com.example.padm.utils.ApiSessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class UserActivity : AppCompatActivity() {
    private lateinit var sessionManager: ApiSessionManager
    private lateinit var apiClient: ApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user)
        sessionManager = ApiSessionManager(baseContext)
        apiClient = ApiClient()
        getUserName()
    }

    fun getUserName(){
        var username = findViewById<TextView>(R.id.user_username_tv)

        apiClient.getApiService(baseContext).login(token = "Bearer ${sessionManager.fetchAuthToken()}")
            .enqueue(object : Callback<User> {
                override fun onFailure(call: Call<User>, t: Throwable) {
                    sessionManager.clearAuthToken()
                    Toast.makeText(this@UserActivity,getString(R.string.sessionExpired), Toast.LENGTH_SHORT).show()
                    val intent = Intent(this@UserActivity, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                }

                override fun onResponse(call: Call<User>, response: Response<User>) {
                    val responseLogin = response.body()
                    if(responseLogin != null){
                        username.setText(responseLogin.name)
                    }else{
                        sessionManager.clearAuthToken()
                        Toast.makeText(this@UserActivity,getString(R.string.sessionExpired), Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@UserActivity, LoginActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                }
            })
    }

    fun doLogout(view: View) {
        sessionManager.clearAuthToken()
        val intent = Intent(this@UserActivity, LoginActivity::class.java)
        startActivity(intent)
        finish()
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
        /*val intent = Intent(this@UserActivity, WalletActivity::class.java)
        startActivity(intent)*/
    }

    fun doBack(view: View) {
        finish()
    }

}