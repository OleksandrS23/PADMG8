package com.example.padm

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity


class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val logo = findViewById<ImageView>(R.id.loginLogo)
        val markText = findViewById<TextView>(R.id.markText)
        val animationMotion = AnimationUtils.loadAnimation(this@MainActivity, R.anim.anim_logo)
        val animationFade = AnimationUtils.loadAnimation(this@MainActivity, R.anim.anim_text_logo)

        logo.startAnimation(animationMotion)
        markText.startAnimation(animationFade)


    }




}