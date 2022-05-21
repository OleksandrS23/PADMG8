package com.example.padm

import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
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
}