package com.example.padm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.padm.models.retrofit.AuthResponse
import com.example.padm.models.retrofit.User
import com.example.padm.models.retrofit.UserResquest
import com.example.padm.utils.ApiClient
import com.example.padm.utils.ApiSessionManager
import com.example.padm.utils.DatePickerFragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    //private lateinit var auth: FirebaseAuth
    val db = Firebase.firestore

    private lateinit var sessionManager: ApiSessionManager
    private lateinit var apiClient: ApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        //auth = Firebase.auth

        apiClient = ApiClient()
        sessionManager = ApiSessionManager(baseContext)
    }

    fun doRegister(view: View) {
        var email = findViewById<EditText>(R.id.register_email_et).text.toString()
        var name = findViewById<EditText>(R.id.register_user_et).text.toString()
        var date = findViewById<TextView>(R.id.register_date_et).text.toString()
        var password = findViewById<EditText>(R.id.register_password_et).text.toString()
        var passwordConfirm = findViewById<EditText>(R.id.register_passwordConfirm_et).text.toString()

        Log.d("MEI","${email}, ${name}, ${date}, ${password}, ${passwordConfirm}")
        if(Validations().isValidString(email)) {
            if (password.length>=6 && Validations().isValidPassword(password) && password == passwordConfirm) {
                //FIRST: GET TOKEN OUR API
                apiClient.getApiService(baseContext).register(UserResquest(name, email, date,password))
                    .enqueue(object : Callback<AuthResponse> {
                        override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                            Toast.makeText(baseContext, "Register failed.",
                                Toast.LENGTH_SHORT).show()
                        }

                        override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                            val registerResponse = response.body()
                            if (response.code() === 201) {

                                sessionManager.saveAuthToken(registerResponse!!.token)

                                Toast.makeText(baseContext, "Success.",
                                    Toast.LENGTH_SHORT).show()

                                val intent = Intent(this@RegisterActivity, RouteActivity::class.java)
                                startActivityForResult(intent,2)
                                finish()
                                /*
                                //SECOND: REGIST ON FIREBASE
                                auth.createUserWithEmailAndPassword(email, password)
                                    .addOnCompleteListener(this@RegisterActivity) { task ->
                                        if (task.isSuccessful) {
                                            val uid = task.result.user?.uid

                                            db.collection("users").document(uid!!)
                                                .set(User(registerResponse.id, registerResponse.admin, registerResponse.name, registerResponse.email, registerResponse.birthday))
                                                .addOnSuccessListener {
                                                    val returnIntent = Intent()
                                                    returnIntent.putExtra("email",email)
                                                    setResult(RESULT_OK,returnIntent)
                                                    Toast.makeText(this@RegisterActivity,getString(R.string.registredSucc),Toast.LENGTH_SHORT).show()
                                                    finish()}
                                                .addOnFailureListener { e -> Log.w("MEI", "Error writing document", e) }

                                        } else {
                                            Toast.makeText(baseContext, "Register failed.",
                                                Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                 */
                            } else {
                                Toast.makeText(baseContext, "Register failed.",
                                    Toast.LENGTH_SHORT).show()
                            }
                        }
                    })
            }
            else{
                Toast.makeText(this,getString(R.string.passwordInvalid), Toast.LENGTH_SHORT).show()
            }
        }
        else{
            Toast.makeText(this,getString(R.string.emailWrongFormat), Toast.LENGTH_SHORT).show()
        }

    }

    fun showTimePickerDialog(view: View) {
        val newFragment = DatePickerFragment()
        newFragment.result = findViewById(R.id.register_date_et)
        newFragment.show(supportFragmentManager, "datePicker")
    }

    fun doBack(view: View) {
        finish()
    }
}