package com.example.padm

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import com.example.padm.models.retrofit.AuthRequest
import com.example.padm.models.retrofit.AuthResetPassword
import com.example.padm.models.retrofit.AuthResponse
import com.example.padm.utils.ApiClient
import com.google.firebase.auth.FirebaseAuth
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ResetPasswordActivity : AppCompatActivity() {
    private lateinit var apiClient: ApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)
        apiClient = ApiClient()
    }

    fun doResetPassword(view: View) {
        val email = findViewById<TextView>(R.id.recover_email_et).text.toString().trim{it <= ' '}
        if(email.isEmpty()){
            Toast.makeText(this@ResetPasswordActivity, "Enter the email address.", Toast.LENGTH_SHORT).show()
        }else{
            //Reset Password
            apiClient.getApiService(baseContext).resetPassword(AuthResetPassword(email))
                .enqueue(object : Callback<String> {
                    override fun onFailure(call: Call<String>, t: Throwable) {
                        Toast.makeText(this@ResetPasswordActivity,getString(R.string.WrongPassword), Toast.LENGTH_SHORT).show()
                    }

                    override fun onResponse(call: Call<String>, response: Response<String>) {
                        val resetPasswordBody = response.body()
                        if (response.code() === 200) {
                            val intent = Intent(this@ResetPasswordActivity, LoginActivity::class.java)
                            startActivity(intent)
                            finish()
                        } else {
                            Log.d("ResetPassword", resetPasswordBody.toString())
                            Toast.makeText(this@ResetPasswordActivity, resetPasswordBody.toString(), Toast.LENGTH_SHORT).show()
                        }
                    }
                })
        }
    }

    fun goToLogin(view: View) {
        finish()
    }
}