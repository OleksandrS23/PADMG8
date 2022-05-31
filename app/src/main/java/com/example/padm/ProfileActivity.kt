package com.example.padm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.example.padm.models.retrofit.User
import com.example.padm.utils.ApiClient
import com.example.padm.utils.ApiSessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfileActivity : AppCompatActivity() {
    private lateinit var sessionManager: ApiSessionManager
    private lateinit var apiClient: ApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        sessionManager = ApiSessionManager(baseContext)
        apiClient = ApiClient()

        var email = findViewById<EditText>(R.id.profile_email_et)
        var username = findViewById<EditText>(R.id.profile_username_et)

        apiClient.getApiService(baseContext).login(token = "Bearer ${sessionManager.fetchAuthToken()}")
            .enqueue(object : Callback<User> {
                override fun onFailure(call: Call<User>, t: Throwable) {
                    Log.d("LOGIN-ERROR", call.toString())
                }

                override fun onResponse(call: Call<User>, response: Response<User>) {
                    val responseLogin = response.body()
                    if(responseLogin != null){
                        email.setText(responseLogin.email)
                        username.setText(responseLogin.name)
                    }
                }
            })
    }

    fun Float.toDips() = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, this, resources.displayMetrics);

    fun openChangePassword(view: View) {
        val passwordLayout = findViewById<LinearLayout>(R.id.profile_password_ll)
        val params = passwordLayout.layoutParams
        val button = findViewById<AppCompatButton>(R.id.profile_buttonOpenPassword_btn)
        if(params.height <= 0) {
            params.height = (50f).toDips().toInt();
            button.text = "+"
        }else{
            params.height = -2;
            button.text = "-"
        }
        passwordLayout.layoutParams = params
    }

    fun goActivityUser(view: View) {
        val intent = Intent(this@ProfileActivity, UserActivity::class.java)
        startActivity(intent)
    }
}