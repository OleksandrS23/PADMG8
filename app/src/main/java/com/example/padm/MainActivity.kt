package com.example.padm

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        val intent = Intent(this@MainActivity, RouteActivity::class.java)
        startActivity(intent)



        /*
        val intent = Intent(this@MainActivity, MapsActivity::class.java)
        startActivity(intent)
        */

    }
}