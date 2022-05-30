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
import com.example.padm.utils.DataUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = Firebase.auth
        setContentView(R.layout.activity_login)

        val sharedPref = DataUtils.getSharedPreferences(this)

        val login = sharedPref.getBoolean("auth",false);
        if(login){
            val intent = Intent(this@LoginActivity, MainActivity::class.java)
            startActivityForResult(intent,2)
        }
    }

    fun doLogin(view: View) {
        var email = findViewById<EditText>(R.id.login_email_et).text.toString()
        var password = findViewById<EditText>(R.id.login_password_et).text.toString()
        var builder = AlertDialog.Builder(this)
        val sharedPref = DataUtils.getSharedPreferences(this)

        if(Validations().isValidString(email)) {
            if(password.length>=6 && Validations().isValidPassword(password)){
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            sharedPref.edit().putBoolean("auth",true).commit()
                            Toast.makeText(this,getString(R.string.authSuccess), Toast.LENGTH_SHORT).show()
                            val intent = Intent(this@LoginActivity, MainActivity::class.java)
                            //intent.putExtra("name",this.name)
                            startActivityForResult(intent,2)
                        } else {
                            findViewById<TextView>(R.id.login_wrongPw_tv).visibility = View.VISIBLE
                            Toast.makeText(this,getString(R.string.WrongPassword), Toast.LENGTH_SHORT).show()
                        }
                    }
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