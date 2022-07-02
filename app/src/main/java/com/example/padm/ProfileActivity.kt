package com.example.padm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.example.padm.models.retrofit.User
import com.example.padm.models.retrofit.UserResquest
import com.example.padm.utils.ApiClient
import com.example.padm.utils.ApiSessionManager
import com.example.padm.utils.DateFormat.Companion.getDateAPI
import com.example.padm.utils.DatePickerFragment
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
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
        if(Firebase.auth.currentUser == null){
            sessionManager.clearAuthToken()
            Toast.makeText(this,getString(R.string.sessionExpired), Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
        getProfile()
    }

    fun getProfile(){
        var email = findViewById<EditText>(R.id.profile_email_et)
        var username = findViewById<EditText>(R.id.profile_username_et)
        var birthday = findViewById<TextView>(R.id.profile_birthday_et)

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
                        birthday.setText(responseLogin.birthday.split("T")[0])
                    }
                }
            })
    }

    fun Float.toDips() = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, this, resources.displayMetrics);

    fun toggleChangePassword(view: View) {
        val passwordLayout = findViewById<LinearLayout>(R.id.profile_password_ll)
        val params = passwordLayout.layoutParams
        val button = findViewById<AppCompatButton>(R.id.profile_buttonOpenPassword_btn)
        if(params.height <= 0) {
            var password = findViewById<EditText>(R.id.profile_password_et)
            var password_rep = findViewById<EditText>(R.id.profile_passwordRep_et)
            password.text = null
            password_rep.text = null
            params.height = (50f).toDips().toInt();
            button.text = "+"
        }else{
            params.height = -2;
            button.text = "-"
        }
        passwordLayout.layoutParams = params
    }

    fun closeChangePassword(view: View) {
        val passwordLayout = findViewById<LinearLayout>(R.id.profile_password_ll)
        val params = passwordLayout.layoutParams
        val button = findViewById<AppCompatButton>(R.id.profile_buttonOpenPassword_btn)
        var password = findViewById<EditText>(R.id.profile_password_et)
        var password_rep = findViewById<EditText>(R.id.profile_passwordRep_et)
        password.text = null
        password_rep.text = null
        params.height = (50f).toDips().toInt();
        button.text = "+"
        passwordLayout.layoutParams = params
    }

    fun goActivityUser(view: View) {
        val intent = Intent(this@ProfileActivity, UserActivity::class.java)
        startActivity(intent)
    }

    fun submit(view: View) {
        var name = findViewById<EditText>(R.id.profile_username_et)
        var email = findViewById<EditText>(R.id.profile_email_et)
        var birthday = findViewById<TextView>(R.id.profile_birthday_et)
        var password = findViewById<EditText>(R.id.profile_password_et)
        var password_rep = findViewById<EditText>(R.id.profile_passwordRep_et)
        var userRequest = UserResquest(name.text.toString(), email.text.toString(), birthday.text.toString())
        if(password.text.toString() !== null){
            if(password.text.toString() === password_rep.text.toString()){
                userRequest = UserResquest(name.text.toString(), email.text.toString(), birthday.text.toString(), password.text.toString())
            }
        }
        apiClient.getApiService(baseContext).updateProfile(userRequest)
            .enqueue(object : Callback<User> {
                override fun onFailure(call: Call<User>, t: Throwable) {
                    Log.d("PROFILE", call.toString() + "||" + t.toString())
                    Toast.makeText(baseContext, R.string.editProfileError,Toast.LENGTH_SHORT).show()
                }

                override fun onResponse(call: Call<User>, response: Response<User>) {
                    val responseTrip = response.body()
                    if(responseTrip != null){
                        closeChangePassword(view)
                        getProfile()
                        Toast.makeText(baseContext, R.string.editProfileSuccess,Toast.LENGTH_SHORT).show()
                        findViewById<ScrollView>(R.id.profile_scroll_sv).fullScroll(View.FOCUS_UP)
                    }else{
                        Log.d("PROFILE", call.toString() + "||" + response.toString())
                        Toast.makeText(baseContext, R.string.editProfileError,Toast.LENGTH_SHORT).show()
                    }
                }
            })
    }

    fun showTimePickerDialog(view: View) {
        val newFragment = DatePickerFragment()
        newFragment.result = findViewById(R.id.profile_birthday_et)
        val currentDate = newFragment.result.text;
        newFragment.day = currentDate.split("-")[2].toInt()
        newFragment.month = currentDate.split("-")[1].toInt() - 1
        newFragment.year = currentDate.split("-")[0].toInt()
        newFragment.show(supportFragmentManager, "datePicker")
    }
}