package com.example.padm

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log

class TripActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trip)

        val idRoute: String? = intent.getStringExtra("id")
        if(idRoute != null)
            getTrip(idRoute)
        else
            finish()
    }

    fun getTrip(id: String){
        Log.d("ROUTE", id)
    }
}