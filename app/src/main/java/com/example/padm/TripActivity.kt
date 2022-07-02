package com.example.padm

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkInfo
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.room.Room
import com.example.padm.models.retrofit.Locations
import com.example.padm.models.retrofit.Route
import com.example.padm.models.retrofit.Vehicle
import com.example.padm.room.database.RouteDatabase
import com.example.padm.utils.ApiClient
import com.example.padm.utils.DateFormat.Companion.getComplete
import com.example.padm.utils.DateFormat.Companion.toDate
import com.example.padm.utils.TripDataFormat.Companion.getCost
import com.example.padm.utils.TripDataFormat.Companion.getDistance
import com.example.padm.utils.TripDataFormat.Companion.getDuration
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


class TripActivity : AppCompatActivity(), OnMapReadyCallback {
    private lateinit var apiClient: ApiClient
    private lateinit var mMap: GoogleMap
    private lateinit var db: RouteDatabase

    private var idRoute: String? = null

    @SuppressLint("MissingPermission")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trip)

        db = Room.databaseBuilder(
            applicationContext,
            RouteDatabase::class.java, "route.db"
        ).build()

        apiClient = ApiClient()

        idRoute = intent.getStringExtra("id")
        if (idRoute != null) {

            if (isOnline())
                getTrip()
            else {
                if (Firebase.auth.currentUser == null) {
                    Toast.makeText(this, getString(R.string.sessionExpired), Toast.LENGTH_SHORT)
                        .show()
                    val intent = Intent(this, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                } else
                    responseTrip(null)
            }
        } else {
            finish()
        }

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    @SuppressLint("MissingPermission")
    fun isOnline(): Boolean {
        val connectivityManager = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        return (connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE)!!.state == NetworkInfo.State.CONNECTED ||
                connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI)!!.state == NetworkInfo.State.CONNECTED
                )
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        var fragment = findViewById<View>(R.id.map)

        if (!isOnline())
            fragment.visibility = View.INVISIBLE
        else {
            fragment.visibility = View.VISIBLE
            apiClient.getApiService(baseContext).getRoutePositions(idRoute!!)
                .enqueue(object : Callback<Locations> {
                    override fun onFailure(call: Call<Locations>, t: Throwable) {
                        Log.d("TRIP", call.toString() + "||" + t.toString())
                        //finish()
                    }

                    override fun onResponse(call: Call<Locations>, response: Response<Locations>) {
                        val responseTripPositions = response.body()
                        if (responseTripPositions != null) {
                            if(responseTripPositions.locations.size > 0) {
                                var points: ArrayList<LatLng> = ArrayList()
                                val b = LatLngBounds.Builder()
                                var point: LatLng = LatLng(0.0, 0.0)
                                responseTripPositions.locations.forEach {
                                    point = LatLng(it.point[1], it.point[0])
                                    points.add(point)
                                    b.include(point)
                                }
                                //CREATE POLYLINE
                                val polylineOptions = PolylineOptions();
                                polylineOptions.addAll(points)
                                polylineOptions
                                    .width(5.0F)
                                    .color(Color.RED)
                                    .clickable(false)
                                //ADD POLYLINE
                                mMap.addPolyline(polylineOptions)

                                //FIRST POINT
                                mMap.addMarker(
                                    MarkerOptions()
                                        .position(
                                            LatLng(
                                                responseTripPositions.locations[0].point[1],
                                                responseTripPositions.locations[0].point[0]
                                            )
                                        )
                                        .icon(
                                            bitmapDescriptorFromVector(
                                                this@TripActivity,
                                                R.drawable.ic_baseline_adjust_24
                                            )
                                        )
                                        .title("Start")
                                )
                                //LAST POINT
                                mMap.addMarker(
                                    MarkerOptions()
                                        .position(point)
                                        .icon(
                                            bitmapDescriptorFromVector(
                                                this@TripActivity,
                                                R.drawable.ic_baseline_emoji_flags_24
                                            )
                                        )
                                        .title("End")
                                )

                                val bounds = b.build()
                                mMap.animateCamera(
                                    CameraUpdateFactory.newLatLngBounds(
                                        bounds,
                                        fragment.measuredWidth,
                                        fragment.measuredHeight,
                                        50
                                    )
                                )
                            }
                        } else {
                            Log.d("TRIP", call.toString() + "||" + response.toString())
                            //finish()
                        }
                    }
                })
        }
    }

    private fun bitmapDescriptorFromVector(context: Context, vectorResId: Int): BitmapDescriptor? {
        return ContextCompat.getDrawable(context, vectorResId)?.run {
            setBounds(0, 0, intrinsicWidth, intrinsicHeight)
            val bitmap =
                Bitmap.createBitmap(intrinsicWidth, intrinsicHeight, Bitmap.Config.ARGB_8888)
            draw(Canvas(bitmap))
            BitmapDescriptorFactory.fromBitmap(bitmap)
        }
    }

    fun getTrip() {
        apiClient.getApiService(baseContext).getRoute(idRoute!!)
            .enqueue(object : Callback<Route> {
                override fun onFailure(call: Call<Route>, t: Throwable) {
                    Log.d("TRIP", call.toString() + "||" + t.toString())
                    //finish()
                }

                override fun onResponse(call: Call<Route>, response: Response<Route>) {
                    val responseTrip = response.body()
                    if (responseTrip != null) {
                        responseTrip(responseTrip)
                    } else {
                        Log.d("TRIP", call.toString() + "||" + response.toString())
                        //finish()
                    }
                }
            })
    }


    private fun responseTrip(trip: Route?) {
        if (trip != null)
            bindData(
                trip.vehicle,
                trip.initialDateRote,
                trip.distance,
                trip.finalDateRote,
                trip.cost,
                trip.duration
            )
        else {
            CoroutineScope(Dispatchers.IO).launch {
                var data = db.routeDao().findById(idRoute!!)
                bindData(
                    null,
                    toDate(data.initialDateRote)!!,
                    data.distance,
                    toDate(data.finalDateRote),
                    data.cost,
                    data.duration
                )
            }
        }
    }

    fun bindData(
        vehicle: Vehicle?,
        startTime: Date,
        distance: Int?,
        endTime: Date?,
        cost: Double?,
        duration: Int?
    ) {
        try {
            val frameTV = findViewById<TextView>(R.id.trip_vehicle_frame)
            val typeTV = findViewById<TextView>(R.id.trip_vehicle_type)
            val priceTV = findViewById<TextView>(R.id.trip_vehicle_price)

            val startTimeTV = findViewById<TextView>(R.id.trip_start_tv)
            val distanceTV = findViewById<TextView>(R.id.trip_distance_tv)
            val costTV = findViewById<TextView>(R.id.trip_cost_tv)
            val endTimeTV = findViewById<TextView>(R.id.trip_end_tv)
            val durationTV = findViewById<TextView>(R.id.trip_duration_tv)

            if (vehicle != null) {
                frameTV.text = vehicle.nQuadro
                typeTV.text = vehicle.type.name
                priceTV.text = vehicle.type.price.toString() + "€"
            }

            startTimeTV.text = getComplete(startTime)
            distanceTV.text = getDistance(distance, this@TripActivity)
            endTimeTV.text = getComplete(endTime)
            costTV.text = getCost(cost, this@TripActivity)
            durationTV.text = getDuration(duration, this@TripActivity)
        } catch (e: Exception) {
            Log.d("TRIP", e.toString())
        }
    }

    fun goBack(view: View) {
        finish()
    }
}