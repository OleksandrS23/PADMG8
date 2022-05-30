package com.example.padm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.padm.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    val db = Firebase.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        auth = Firebase.auth
    }

    fun doRegister(view: View) {
        var email = findViewById<EditText>(R.id.register_email_et).text.toString()
        var name = findViewById<EditText>(R.id.register_user_et).text.toString()
        var password = findViewById<EditText>(R.id.register_password_et).text.toString()
        var passwordConfirm = findViewById<EditText>(R.id.register_passwordConfirm_et).text.toString()

        if(Validations().isValidString(email)) {
            if (password.length>=6 && Validations().isValidPassword(password) && password == passwordConfirm) {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            val uid = task.result.user?.uid

                            db.collection("users").document(uid!!)
                                .set(User(name=name))
                                .addOnSuccessListener {
                                    Log.d("MEI", "DocumentSnapshot successfully written!")
                                    val returnIntent = Intent()
                                    returnIntent.putExtra("email",email)
                                    setResult(RESULT_OK,returnIntent)
                                    Toast.makeText(this,getString(R.string.registredSucc),Toast.LENGTH_SHORT).show()
                                    finish()}
                                .addOnFailureListener { e -> Log.w("MEI", "Error writing document", e) }

                        } else {
                            Toast.makeText(baseContext, "Authentication failed.",
                                Toast.LENGTH_SHORT).show()
                        }
                    }
            }
            else{
                Toast.makeText(this,getString(R.string.passwordInvalid), Toast.LENGTH_SHORT).show()
            }
        }
        else{
            Toast.makeText(this,getString(R.string.emailWrongFormat), Toast.LENGTH_SHORT).show()
        }

    }
}