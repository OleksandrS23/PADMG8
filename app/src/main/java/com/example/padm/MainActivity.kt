package com.example.padm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.padm.utils.ApiClient
import com.example.padm.utils.ApiSessionManager
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {
    private lateinit var sessionManager: ApiSessionManager
    private lateinit var apiClient: ApiClient


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        apiClient = ApiClient()
        sessionManager = ApiSessionManager(baseContext)
        val logo = findViewById<ImageView>(R.id.loginLogo)
        val markText = findViewById<TextView>(R.id.markText)
        val animationMotion = AnimationUtils.loadAnimation(this@MainActivity, R.anim.anim_logo)
        val animationFade = AnimationUtils.loadAnimation(this@MainActivity, R.anim.anim_text_logo)

        var intent = Intent(this, LoginActivity::class.java)

        animationFade.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {}
            override fun onAnimationEnd(animation: Animation?) {

                if(sessionManager.fetchAuthToken() !== null && Firebase.auth.currentUser !== null){
                    intent = Intent(this@MainActivity, RouteActivity::class.java)
                }else{
                    sessionManager.clearAuthToken()
                }

                startActivity(intent)
                this@MainActivity.finish()
            }
            override fun onAnimationRepeat(animation: Animation?) {}
        })

        logo.startAnimation(animationMotion)
        markText.startAnimation(animationFade)
    }
}
