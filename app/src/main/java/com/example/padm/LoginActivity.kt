package com.example.padm

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.padm.models.retrofit.AuthRequest
import com.example.padm.models.retrofit.AuthResponse
import com.example.padm.utils.ApiClient
import com.example.padm.utils.ApiSessionManager
import com.example.padm.utils.DataUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var sessionManager: ApiSessionManager
    private lateinit var apiClient: ApiClient
    private lateinit var forgotPassword: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = Firebase.auth
        setContentView(R.layout.activity_login)

        apiClient = ApiClient()
        sessionManager = ApiSessionManager(baseContext)

        forgotPassword = findViewById(R.id.login_resetpw_tv)
        forgotPassword.setOnClickListener {
            val intent = Intent(this@LoginActivity, ResetPasswordActivity::class.java)
            startActivity(intent)
        }
    }

    fun doLogin(view: View) {
        var email = findViewById<EditText>(R.id.login_email_et).text.toString()
        var password = findViewById<EditText>(R.id.login_password_et).text.toString()
        var builder = AlertDialog.Builder(this)
        val sharedPref = DataUtils.getSharedPreferences(this)

        if(Validations().isValidString(email)) {
            if(password.length>=6 && Validations().isValidPassword(password)){
                /*auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this@LoginActivity) { task ->
                        if (task.isSuccessful) {
                            val token = auth.currentUser?.getIdToken(true)
                            sessionManager.saveAuthToken(token.toString())
                            sharedPref.edit().putBoolean("auth",true).commit()
                            Toast.makeText(this@LoginActivity,getString(R.string.authSuccess), Toast.LENGTH_SHORT).show()
                            val intent = Intent(this@LoginActivity, RouteActivity::class.java)
                            //intent.putExtra("name",this.name)
                            startActivityForResult(intent,2)
                            finish()
                        } else {
                            findViewById<TextView>(R.id.login_wrongPw_tv).visibility = View.VISIBLE
                            Toast.makeText(this@LoginActivity,getString(R.string.WrongPassword), Toast.LENGTH_SHORT).show()
                        }
                    }*/
                //FIRST: GET TOKEN OUR API
                apiClient.getApiService(baseContext).login(AuthRequest(email, password))
                    .enqueue(object : Callback<AuthResponse> {
                        override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                            findViewById<TextView>(R.id.login_wrongPw_tv).height = resources.getDimensionPixelOffset(R.dimen.error_text_height)
                            Toast.makeText(this@LoginActivity,getString(R.string.WrongPassword), Toast.LENGTH_SHORT).show()
                        }

                        override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                            val loginResponse = response.body()

                            if (loginResponse != null) {
                                sessionManager.saveAuthToken(loginResponse.token)
                                //SECOND: AUTH TROUGH FIREBASE
                                auth.signInWithEmailAndPassword(email, password)
                                    .addOnCompleteListener(this@LoginActivity) { task ->
                                        if (task.isSuccessful) {
                                            sessionManager.saveAuthToken(loginResponse.token)
                                            sharedPref.edit().putBoolean("auth",true).commit()
                                            Toast.makeText(this@LoginActivity,getString(R.string.authSuccess), Toast.LENGTH_SHORT).show()
                                            val intent = Intent(this@LoginActivity, RouteActivity::class.java)
                                            //intent.putExtra("name",this.name)
                                            startActivityForResult(intent,2)
                                            finish()
                                        } else {
                                            findViewById<TextView>(R.id.login_wrongPw_tv).visibility = View.VISIBLE
                                            Toast.makeText(this@LoginActivity,getString(R.string.WrongPassword), Toast.LENGTH_SHORT).show()
                                        }
                                    }
                            } else {
                                findViewById<TextView>(R.id.login_wrongPw_tv).visibility = View.VISIBLE
                                Toast.makeText(this@LoginActivity,getString(R.string.WrongPassword), Toast.LENGTH_SHORT).show()
                            }
                        }
                    })
        }
        else{
                findViewById<TextView>(R.id.login_wrongPw_tv).visibility = View.VISIBLE
            }
        }
        else{
            findViewById<TextView>(R.id.login_wrongPw_tv).visibility = View.VISIBLE
        }

    }

    fun goToRegister(view:View){
        val intent = Intent(this@LoginActivity, RegisterActivity::class.java)
        startActivityForResult(intent,1)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if(requestCode==1){
            if(resultCode== Activity.RESULT_OK){
                val email = data?.getStringExtra("email")
                findViewById<EditText>(R.id.login_email_et).setText(email)
            }
        }
        if(requestCode==2){
            if(resultCode== Activity.RESULT_OK){
                val sharedPref = DataUtils.getSharedPreferences(this)
                sharedPref.edit().putBoolean("auth",false).commit()
            }
        }
    }
}