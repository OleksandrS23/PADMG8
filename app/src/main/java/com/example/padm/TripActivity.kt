package com.example.padm

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.padm.adapters.history.LevelOneAdapter
import com.example.padm.adapters.history.LevelOneRV
import com.example.padm.adapters.history.LevelTwoRV
import com.example.padm.models.retrofit.Route
import com.example.padm.models.retrofit.Vehicle
import com.example.padm.utils.ApiClient
import com.example.padm.utils.ApiSessionManager
import com.example.padm.utils.DateFormat.Companion.getComplete
import com.example.padm.utils.TripDataFormat.Companion.getCost
import com.example.padm.utils.TripDataFormat.Companion.getDistance
import com.example.padm.utils.TripDataFormat.Companion.getDuration
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*

class TripActivity : AppCompatActivity() {
    private lateinit var apiClient: ApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trip)

        apiClient = ApiClient()

        val idRoute: String? = intent.getStringExtra("id")
        if(idRoute != null)
            getTrip(idRoute)
        else
            finish()
    }

    fun getTrip(id: String){
        apiClient.getApiService(baseContext).getRoute(id)
            .enqueue(object : Callback<Route> {
                override fun onFailure(call: Call<Route>, t: Throwable) {
                    Log.d("TRIP", call.toString() + "||" + t.toString())
                    //finish()
                }

                override fun onResponse(call: Call<Route>, response: Response<Route>) {
                    val responseTrip = response.body()
                    if(responseTrip != null){
                        bindData(responseTrip.vehicle, responseTrip.initialDateRote, responseTrip.distance, responseTrip.finalDateRote, responseTrip.cost, responseTrip.duration)
                    }else{
                        Log.d("TRIP", call.toString() + "||" + response.toString())
                        //finish()
                    }
                }
            })
    }

    fun bindData(vehicle: Vehicle, startTime: Date, distance: Int?, endTime: Date?, cost: Double?, duration: Int?){
        try {
            val frameTV = findViewById<TextView>(R.id.trip_vehicle_frame)
            val typeTV = findViewById<TextView>(R.id.trip_vehicle_type)
            val priceTV = findViewById<TextView>(R.id.trip_vehicle_price)

            val startTimeTV = findViewById<TextView>(R.id.trip_start_tv)
            val distanceTV = findViewById<TextView>(R.id.trip_distance_tv)
            val costTV = findViewById<TextView>(R.id.trip_cost_tv)
            val endTimeTV = findViewById<TextView>(R.id.trip_end_tv)
            val durationTV = findViewById<TextView>(R.id.trip_duration_tv)

            frameTV.text = vehicle.nQuadro
            typeTV.text = vehicle.type.name
            priceTV.text = vehicle.type.price.toString() + "€"

            startTimeTV.text = getComplete(startTime)
            distanceTV.text = getDistance(distance, this@TripActivity)
            endTimeTV.text = getComplete(endTime)
            costTV.text = getCost(cost, this@TripActivity)
            durationTV.text = getDuration(duration, this@TripActivity)
        }catch (e: Exception) {
            Log.d("TRIP", e.toString())
        }
    }

    fun goBack(view: View) {
        finish()
    }
}